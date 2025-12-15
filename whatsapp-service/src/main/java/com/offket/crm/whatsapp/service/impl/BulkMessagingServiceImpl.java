package com.offket.crm.whatsapp.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.offket.crm.whatsapp.dto.BulkMessageRequestDto;
import com.offket.crm.whatsapp.dto.BulkMessageResponseDto;
import com.offket.crm.whatsapp.model.WhatsappBulkMessage;
import com.offket.crm.whatsapp.repository.WhatsappBulkMessageRepository;
import com.offket.crm.whatsapp.service.BulkMessagingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
public class BulkMessagingServiceImpl implements BulkMessagingService {

    private static final Logger logger = LoggerFactory.getLogger(BulkMessagingServiceImpl.class);
    private static final String BULK_MESSAGE_TOPIC = "whatsapp.bulk.messages";

    private final WhatsappBulkMessageRepository bulkMessageRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public BulkMessagingServiceImpl(
            WhatsappBulkMessageRepository bulkMessageRepository,
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper) {
        this.bulkMessageRepository = bulkMessageRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public BulkMessageResponseDto createBulkMessage(BulkMessageRequestDto request) {
        logger.info("Creating bulk message campaign: {}", request.getCampaignName());

        WhatsappBulkMessage bulkMessage = new WhatsappBulkMessage();
        bulkMessage.setCampaignId(UUID.randomUUID().toString());
        bulkMessage.setCampaignName(request.getCampaignName());
        bulkMessage.setTemplateName(request.getTemplateName());
        bulkMessage.setTemplateLanguage(request.getTemplateLanguage());
        bulkMessage.setTotalRecipients(request.getRecipients().size());
        bulkMessage.setBatchSize(request.getBatchSize());
        bulkMessage.setDelayBetweenBatchesMs(request.getDelayBetweenBatchesMs());
        bulkMessage.setScheduledAt(request.getScheduledAt());
        bulkMessage.setCreatedBy(request.getCreatedBy());
        bulkMessage.setOrganizationId(request.getOrganizationId());
        bulkMessage.setStatus(WhatsappBulkMessage.BulkMessageStatus.PENDING);

        try {
            bulkMessage.setRecipients(objectMapper.writeValueAsString(request.getRecipients()));
            bulkMessage.setTemplateParams(objectMapper.writeValueAsString(request.getTemplateParams()));
        } catch (JsonProcessingException e) {
            logger.error("Error serializing bulk message data: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to serialize bulk message data", e);
        }

        bulkMessage = bulkMessageRepository.save(bulkMessage);

        // If scheduled for future, don't process immediately
        if (request.getScheduledAt() == null || request.getScheduledAt().isBefore(LocalDateTime.now())) {
            processBulkMessage(bulkMessage.getId());
        }

        return mapToResponse(bulkMessage);
    }

    @Override
    public BulkMessageResponseDto getBulkMessageStatus(Long bulkMessageId) {
        WhatsappBulkMessage bulkMessage = bulkMessageRepository.findById(bulkMessageId)
                .orElseThrow(() -> new RuntimeException("Bulk message not found: " + bulkMessageId));
        return mapToResponse(bulkMessage);
    }

    @Override
    @Async
    public void processBulkMessage(Long bulkMessageId) {
        logger.info("Processing bulk message: {}", bulkMessageId);

        WhatsappBulkMessage bulkMessage = bulkMessageRepository.findById(bulkMessageId)
                .orElseThrow(() -> new RuntimeException("Bulk message not found: " + bulkMessageId));

        if (bulkMessage.getStatus() != WhatsappBulkMessage.BulkMessageStatus.PENDING) {
            logger.warn("Bulk message {} is not in PENDING status: {}", bulkMessageId, bulkMessage.getStatus());
            return;
        }

        bulkMessage.setStatus(WhatsappBulkMessage.BulkMessageStatus.PROCESSING);
        bulkMessage.setStartedAt(LocalDateTime.now());
        bulkMessage = bulkMessageRepository.save(bulkMessage);

        try {
            List<String> recipients = parseRecipients(bulkMessage.getRecipients());
            List<Object> templateParams = parseTemplateParams(bulkMessage.getTemplateParams());
            int batchSize = bulkMessage.getBatchSize();
            long delay = bulkMessage.getDelayBetweenBatchesMs();

            // Process in batches
            for (int i = 0; i < recipients.size(); i += batchSize) {
                int endIndex = Math.min(i + batchSize, recipients.size());
                List<String> batchRecipients = recipients.subList(i, endIndex);
                List<Object> batchParams = templateParams.subList(i, endIndex);

                // Send batch to Kafka
                sendBatchToKafka(bulkMessage, batchRecipients, batchParams, i / batchSize);

                // Delay between batches (except for last batch)
                if (endIndex < recipients.size() && delay > 0) {
                    Thread.sleep(delay);
                }
            }

            bulkMessage.setStatus(WhatsappBulkMessage.BulkMessageStatus.COMPLETED);
            bulkMessage.setCompletedAt(LocalDateTime.now());
        } catch (Exception e) {
            logger.error("Error processing bulk message {}: {}", bulkMessageId, e.getMessage(), e);
            bulkMessage.setStatus(WhatsappBulkMessage.BulkMessageStatus.FAILED);
            bulkMessage.setErrorMessage(e.getMessage());
        } finally {
            bulkMessageRepository.save(bulkMessage);
        }
    }

    @Override
    @Transactional
    public void cancelBulkMessage(Long bulkMessageId) {
        WhatsappBulkMessage bulkMessage = bulkMessageRepository.findById(bulkMessageId)
                .orElseThrow(() -> new RuntimeException("Bulk message not found: " + bulkMessageId));

        if (bulkMessage.getStatus() == WhatsappBulkMessage.BulkMessageStatus.COMPLETED) {
            throw new RuntimeException("Cannot cancel completed bulk message");
        }

        bulkMessage.setStatus(WhatsappBulkMessage.BulkMessageStatus.CANCELLED);
        bulkMessageRepository.save(bulkMessage);
        logger.info("Cancelled bulk message: {}", bulkMessageId);
    }

    private void sendBatchToKafka(WhatsappBulkMessage bulkMessage, List<String> recipients, 
                                   List<Object> templateParams, int batchNumber) {
        try {
            BulkMessageBatch batch = new BulkMessageBatch();
            batch.setBulkMessageId(bulkMessage.getId());
            batch.setCampaignId(bulkMessage.getCampaignId());
            batch.setTemplateName(bulkMessage.getTemplateName());
            batch.setTemplateLanguage(bulkMessage.getTemplateLanguage());
            batch.setRecipients(recipients);
            batch.setTemplateParams(templateParams);
            batch.setBatchNumber(batchNumber);
            batch.setTotalBatches((int) Math.ceil((double) bulkMessage.getTotalRecipients() / bulkMessage.getBatchSize()));

            String batchJson = objectMapper.writeValueAsString(batch);
            kafkaTemplate.send(BULK_MESSAGE_TOPIC, bulkMessage.getCampaignId() + "-" + batchNumber, batchJson);
            logger.info("Sent batch {} to Kafka for bulk message {}", batchNumber, bulkMessage.getId());
        } catch (JsonProcessingException e) {
            logger.error("Error sending batch to Kafka: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to send batch to Kafka", e);
        }
    }

    private List<String> parseRecipients(String recipientsJson) {
        try {
            return objectMapper.readValue(recipientsJson, 
                    objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
        } catch (JsonProcessingException e) {
            logger.error("Error parsing recipients: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to parse recipients", e);
        }
    }

    private List<Object> parseTemplateParams(String templateParamsJson) {
        try {
            return objectMapper.readValue(templateParamsJson, 
                    objectMapper.getTypeFactory().constructCollectionType(List.class, Object.class));
        } catch (JsonProcessingException e) {
            logger.error("Error parsing template params: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to parse template params", e);
        }
    }

    private BulkMessageResponseDto mapToResponse(WhatsappBulkMessage bulkMessage) {
        BulkMessageResponseDto response = new BulkMessageResponseDto();
        response.setId(bulkMessage.getId());
        response.setCampaignId(bulkMessage.getCampaignId());
        response.setCampaignName(bulkMessage.getCampaignName());
        response.setTemplateName(bulkMessage.getTemplateName());
        response.setTemplateLanguage(bulkMessage.getTemplateLanguage());
        response.setTotalRecipients(bulkMessage.getTotalRecipients());
        response.setSentCount(bulkMessage.getSentCount());
        response.setDeliveredCount(bulkMessage.getDeliveredCount());
        response.setReadCount(bulkMessage.getReadCount());
        response.setFailedCount(bulkMessage.getFailedCount());
        response.setStatus(bulkMessage.getStatus());
        response.setScheduledAt(bulkMessage.getScheduledAt());
        response.setStartedAt(bulkMessage.getStartedAt());
        response.setCompletedAt(bulkMessage.getCompletedAt());
        response.setErrorMessage(bulkMessage.getErrorMessage());
        response.setCreatedAt(bulkMessage.getCreatedAt());
        response.setUpdatedAt(bulkMessage.getUpdatedAt());
        return response;
    }

    // Inner class for batch structure
    private static class BulkMessageBatch {
        private Long bulkMessageId;
        private String campaignId;
        private String templateName;
        private String templateLanguage;
        private List<String> recipients;
        private List<Object> templateParams;
        private int batchNumber;
        private int totalBatches;

        // Getters and setters
        public Long getBulkMessageId() { return bulkMessageId; }
        public void setBulkMessageId(Long bulkMessageId) { this.bulkMessageId = bulkMessageId; }
        public String getCampaignId() { return campaignId; }
        public void setCampaignId(String campaignId) { this.campaignId = campaignId; }
        public String getTemplateName() { return templateName; }
        public void setTemplateName(String templateName) { this.templateName = templateName; }
        public String getTemplateLanguage() { return templateLanguage; }
        public void setTemplateLanguage(String templateLanguage) { this.templateLanguage = templateLanguage; }
        public List<String> getRecipients() { return recipients; }
        public void setRecipients(List<String> recipients) { this.recipients = recipients; }
        public List<Object> getTemplateParams() { return templateParams; }
        public void setTemplateParams(List<Object> templateParams) { this.templateParams = templateParams; }
        public int getBatchNumber() { return batchNumber; }
        public void setBatchNumber(int batchNumber) { this.batchNumber = batchNumber; }
        public int getTotalBatches() { return totalBatches; }
        public void setTotalBatches(int totalBatches) { this.totalBatches = totalBatches; }
    }
}

