package com.offket.crm.whatsapp.kafka.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.offket.crm.whatsapp.model.WhatsappBulkMessage;
import com.offket.crm.whatsapp.repository.WhatsappBulkMessageRepository;
import com.offket.crm.whatsapp.service.WhatsappMessageService;
import com.offket.crm.whatsapp.dto.WhatsappTemplateMessageRequestDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Component
public class BulkMessageConsumer {

    private static final Logger logger = LoggerFactory.getLogger(BulkMessageConsumer.class);

    private final ObjectMapper objectMapper;
    private final WhatsappMessageService whatsappMessageService;
    private final WhatsappBulkMessageRepository bulkMessageRepository;

    public BulkMessageConsumer(
            ObjectMapper objectMapper,
            WhatsappMessageService whatsappMessageService,
            WhatsappBulkMessageRepository bulkMessageRepository) {
        this.objectMapper = objectMapper;
        this.whatsappMessageService = whatsappMessageService;
        this.bulkMessageRepository = bulkMessageRepository;
    }

    @KafkaListener(topics = "whatsapp.bulk.messages", groupId = "whatsapp-service-group")
    @Transactional
    public void processBulkMessageBatch(String batchJson) {
        try {
            logger.info("Processing bulk message batch: {}", batchJson);
            
            BulkMessageBatch batch = objectMapper.readValue(batchJson, BulkMessageBatch.class);
            WhatsappBulkMessage bulkMessage = bulkMessageRepository.findById(batch.getBulkMessageId())
                    .orElseThrow(() -> new RuntimeException("Bulk message not found: " + batch.getBulkMessageId()));

            if (bulkMessage.getStatus() == WhatsappBulkMessage.BulkMessageStatus.CANCELLED) {
                logger.info("Bulk message {} is cancelled, skipping batch", batch.getBulkMessageId());
                return;
            }

            int successCount = 0;
            int failureCount = 0;

            // Process each recipient in the batch
            for (int i = 0; i < batch.getRecipients().size(); i++) {
                try {
                    String recipient = batch.getRecipients().get(i);
                    Map<String, String> params = (Map<String, String>) batch.getTemplateParams().get(i);

                    WhatsappTemplateMessageRequestDto request = new WhatsappTemplateMessageRequestDto();
                    request.setTo(recipient);
                    request.setTemplateName(batch.getTemplateName());
                    request.setTemplateLanguage(batch.getTemplateLanguage());
                    request.setTemplateParams(params);

                    whatsappMessageService.sendTemplateMessage(request);
                    successCount++;
                } catch (Exception e) {
                    logger.error("Error sending message to {}: {}", batch.getRecipients().get(i), e.getMessage(), e);
                    failureCount++;
                }
            }

            // Update bulk message statistics
            bulkMessage.setSentCount(bulkMessage.getSentCount() + successCount);
            bulkMessage.setFailedCount(bulkMessage.getFailedCount() + failureCount);
            bulkMessageRepository.save(bulkMessage);

            logger.info("Processed batch {}/{} for bulk message {}: {} success, {} failed", 
                    batch.getBatchNumber() + 1, batch.getTotalBatches(), 
                    batch.getBulkMessageId(), successCount, failureCount);

        } catch (Exception e) {
            logger.error("Error processing bulk message batch: {}", e.getMessage(), e);
        }
    }

    // Inner class matching BulkMessageBatch from BulkMessagingServiceImpl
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

