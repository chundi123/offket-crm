package com.offket.crm.serviceimpl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.offket.crm.dto.messaging.BulkMessageRequest;
import com.offket.crm.dto.messaging.BulkMessageResponse;
import com.offket.crm.model.BulkMessageCampaign;
import com.offket.crm.model.MessageChannel;
import com.offket.crm.model.MessageDelivery;
import com.offket.crm.model.MessageStatus;
import com.offket.crm.repository.BulkMessageCampaignRepository;
import com.offket.crm.repository.MessageDeliveryRepository;
import com.offket.crm.service.BulkMessagingService;
import com.offket.crm.service.EmailMessagingService;
import com.offket.crm.service.MessagingService;
import com.offket.crm.service.SMSMessagingService;
import com.offket.crm.service.WhatsAppMessagingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Enterprise-grade Bulk Messaging Service
 * Handles campaigns for 100K+ recipients with queue-based processing
 */
@Service
public class BulkMessagingServiceImpl implements BulkMessagingService {

    private static final Logger log = LoggerFactory.getLogger(BulkMessagingServiceImpl.class);
    
    private final BulkMessageCampaignRepository campaignRepository;
    private final MessageDeliveryRepository deliveryRepository;
    private final EmailMessagingService emailMessagingService;
    private final SMSMessagingService smsMessagingService;
    private final WhatsAppMessagingService whatsAppMessagingService;
    private final ObjectMapper objectMapper;
    
    @Autowired
    public BulkMessagingServiceImpl(
            BulkMessageCampaignRepository campaignRepository,
            MessageDeliveryRepository deliveryRepository,
            EmailMessagingService emailMessagingService,
            SMSMessagingService smsMessagingService,
            WhatsAppMessagingService whatsAppMessagingService,
            ObjectMapper objectMapper) {
        this.campaignRepository = campaignRepository;
        this.deliveryRepository = deliveryRepository;
        this.emailMessagingService = emailMessagingService;
        this.smsMessagingService = smsMessagingService;
        this.whatsAppMessagingService = whatsAppMessagingService;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public BulkMessageResponse createCampaign(BulkMessageRequest request) {
        log.info("Creating bulk message campaign: {} | Channel: {} | Recipients: {}", 
                request.getName(), request.getChannel(), 
                request.getRecipients() != null ? request.getRecipients().size() : "filtered");
        
        BulkMessageCampaign campaign = new BulkMessageCampaign();
        campaign.setName(request.getName());
        campaign.setDescription(request.getDescription());
        campaign.setChannel(request.getChannel());
        campaign.setMessageContent(request.getMessageContent());
        campaign.setSubject(request.getSubject());
        campaign.setTemplateId(request.getTemplateId());
        campaign.setScheduledAt(request.getScheduledAt());
        campaign.setBatchSize(request.getBatchSize() != null ? request.getBatchSize() : 100);
        campaign.setDelayBetweenBatches(request.getDelayBetweenBatches() != null ? request.getDelayBetweenBatches() : 1000);
        campaign.setRateLimitPerMinute(request.getRateLimitPerMinute());
        campaign.setStatus(BulkMessageCampaign.CampaignStatus.PENDING);
        campaign.setCreatedBy(getCurrentUserId()); // TODO: Get from security context
        
        // Process recipients
        List<BulkMessageRequest.RecipientInfo> recipients = request.getRecipients();
        if (recipients == null || recipients.isEmpty()) {
            // Apply filters to get recipients from CRM
            recipients = getRecipientsFromFilters(request.getRecipientFilters(), request.getChannel());
        }
        
        campaign.setTotalRecipients(recipients.size());
        
        // Estimate cost
        MessagingService messagingService = getMessagingService(request.getChannel());
        if (messagingService != null) {
            campaign.setEstimatedCost(messagingService.estimateCost(request.getChannel(), recipients.size()));
        }
        
        campaign = campaignRepository.save(campaign);
        
        // Create delivery records
        List<MessageDelivery> deliveries = new ArrayList<>();
        for (BulkMessageRequest.RecipientInfo recipient : recipients) {
            MessageDelivery delivery = new MessageDelivery();
            delivery.setCampaign(campaign);
            delivery.setChannel(request.getChannel());
            delivery.setRecipientId(recipient.getRecipientId());
            delivery.setRecipientType(recipient.getRecipientType());
            delivery.setRecipientEmail(recipient.getEmail());
            delivery.setRecipientPhone(recipient.getPhone());
            delivery.setRecipientName(recipient.getName());
            delivery.setStatus(MessageStatus.PENDING);
            
            // Store custom variables as metadata
            if (recipient.getCustomVariables() != null) {
                try {
                    delivery.setMetadata(objectMapper.writeValueAsString(recipient.getCustomVariables()));
                } catch (Exception e) {
                    log.warn("Failed to serialize metadata: {}", e.getMessage());
                }
            }
            
            deliveries.add(delivery);
        }
        
        deliveryRepository.saveAll(deliveries);
        
        log.info("Campaign created: ID={} | Recipients={}", campaign.getId(), recipients.size());
        
        return mapToResponse(campaign);
    }

    @Override
    @Async
    public void startCampaign(Long campaignId) {
        log.info("Starting campaign: {}", campaignId);
        
        BulkMessageCampaign campaign = campaignRepository.findById(campaignId)
            .orElseThrow(() -> new RuntimeException("Campaign not found: " + campaignId));
        
        if (campaign.getStatus() != BulkMessageCampaign.CampaignStatus.PENDING &&
            campaign.getStatus() != BulkMessageCampaign.CampaignStatus.PAUSED) {
            throw new RuntimeException("Campaign cannot be started. Current status: " + campaign.getStatus());
        }
        
        campaign.setStatus(BulkMessageCampaign.CampaignStatus.PROCESSING);
        campaign.setStartedAt(LocalDateTime.now());
        campaignRepository.save(campaign);
        
        // Process campaign asynchronously
        processCampaign(campaign);
    }

    @Async
    private void processCampaign(BulkMessageCampaign campaign) {
        log.info("Processing campaign: {} | Total recipients: {}", campaign.getId(), campaign.getTotalRecipients());
        
        try {
            List<MessageDelivery> deliveries = deliveryRepository.findByCampaignId(campaign.getId());
            MessagingService messagingService = getMessagingService(campaign.getChannel());
            
            if (messagingService == null) {
                throw new RuntimeException("Messaging service not available for channel: " + campaign.getChannel());
            }
            
            int batchSize = campaign.getBatchSize();
            int delayBetweenBatches = campaign.getDelayBetweenBatches();
            int totalBatches = (int) Math.ceil((double) deliveries.size() / batchSize);
            
            RateLimiter rateLimiter = new RateLimiter(campaign.getRateLimitPerMinute());
            
            for (int batchIndex = 0; batchIndex < totalBatches; batchIndex++) {
                int start = batchIndex * batchSize;
                int end = Math.min(start + batchSize, deliveries.size());
                List<MessageDelivery> batch = deliveries.subList(start, end);
                
                log.info("Processing batch {}/{} | Messages: {}-{}", 
                        batchIndex + 1, totalBatches, start + 1, end);
                
                // Process batch
                for (MessageDelivery delivery : batch) {
                    if (campaign.getStatus() == BulkMessageCampaign.CampaignStatus.CANCELLED ||
                        campaign.getStatus() == BulkMessageCampaign.CampaignStatus.PAUSED) {
                        log.info("Campaign {} cancelled/paused. Stopping processing.", campaign.getId());
                        return;
                    }
                    
                    // Rate limiting
                    rateLimiter.acquire();
                    
                    // Send message
                    sendMessage(delivery, campaign, messagingService);
                    
                    // Update campaign counters
                    updateCampaignCounters(campaign);
                }
                
                // Delay between batches
                if (batchIndex < totalBatches - 1 && delayBetweenBatches > 0) {
                    try {
                        Thread.sleep(delayBetweenBatches);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        log.warn("Campaign processing interrupted");
                        return;
                    }
                }
            }
            
            // Mark campaign as completed
            campaign.setStatus(BulkMessageCampaign.CampaignStatus.COMPLETED);
            campaign.setCompletedAt(LocalDateTime.now());
            campaignRepository.save(campaign);
            
            log.info("Campaign {} completed successfully", campaign.getId());
            
        } catch (Exception e) {
            log.error("Error processing campaign {}: {}", campaign.getId(), e.getMessage(), e);
            campaign.setStatus(BulkMessageCampaign.CampaignStatus.FAILED);
            campaign.setErrorMessage(e.getMessage());
            campaignRepository.save(campaign);
        }
    }

    private void sendMessage(MessageDelivery delivery, BulkMessageCampaign campaign, MessagingService messagingService) {
        try {
            delivery.setStatus(MessageStatus.PROCESSING);
            deliveryRepository.save(delivery);
            
            // Build message request
            com.offket.crm.dto.messaging.SendMessageRequest request = 
                com.offket.crm.dto.messaging.SendMessageRequest.builder()
                    .channel(campaign.getChannel())
                    .recipientEmail(delivery.getRecipientEmail())
                    .recipientPhone(delivery.getRecipientPhone())
                    .recipientName(delivery.getRecipientName())
                    .recipientId(delivery.getRecipientId())
                    .recipientType(delivery.getRecipientType())
                    .messageContent(renderMessage(campaign.getMessageContent(), delivery))
                    .subject(campaign.getSubject())
                    .templateId(campaign.getTemplateId())
                    .build();
            
            // Send message
            com.offket.crm.dto.messaging.SendMessageResponse response = messagingService.sendMessage(request);
            
            // Update delivery status
            delivery.setStatus(response.getStatus());
            delivery.setProviderMessageId(response.getProviderMessageId());
            delivery.setCost(response.getCost());
            delivery.setSentAt(response.getSentAt());
            
            if (response.getStatus() == MessageStatus.FAILED) {
                delivery.setFailedAt(LocalDateTime.now());
                delivery.setErrorMessage(response.getErrorMessage());
                delivery.setRetryCount(delivery.getRetryCount() + 1);
            }
            
            deliveryRepository.save(delivery);
            
        } catch (Exception e) {
            log.error("Error sending message to {}: {}", delivery.getRecipientEmail(), e.getMessage());
            delivery.setStatus(MessageStatus.FAILED);
            delivery.setFailedAt(LocalDateTime.now());
            delivery.setErrorMessage(e.getMessage());
            delivery.setRetryCount(delivery.getRetryCount() + 1);
            deliveryRepository.save(delivery);
        }
    }

    private String renderMessage(String template, MessageDelivery delivery) {
        // Simple template rendering - replace {{variable}} with values
        String message = template;
        
        if (delivery.getRecipientName() != null) {
            message = message.replace("{{name}}", delivery.getRecipientName());
        }
        
        // Parse metadata for additional variables
        if (delivery.getMetadata() != null) {
            try {
                Map<String, String> variables = objectMapper.readValue(
                    delivery.getMetadata(), 
                    new TypeReference<Map<String, String>>() {}
                );
                for (Map.Entry<String, String> entry : variables.entrySet()) {
                    message = message.replace("{{" + entry.getKey() + "}}", entry.getValue());
                }
            } catch (Exception e) {
                log.warn("Failed to parse metadata: {}", e.getMessage());
            }
        }
        
        return message;
    }

    @Transactional
    private void updateCampaignCounters(BulkMessageCampaign campaign) {
        campaign.setSentCount(deliveryRepository.countByCampaignIdAndStatus(
            campaign.getId(), MessageStatus.SENT).intValue());
        campaign.setDeliveredCount(deliveryRepository.countByCampaignIdAndStatus(
            campaign.getId(), MessageStatus.DELIVERED).intValue());
        campaign.setFailedCount(deliveryRepository.countByCampaignIdAndStatus(
            campaign.getId(), MessageStatus.FAILED).intValue());
        campaign.setReadCount(deliveryRepository.countByCampaignIdAndStatus(
            campaign.getId(), MessageStatus.READ).intValue());
        
        // Calculate actual cost
        List<MessageDelivery> deliveries = deliveryRepository.findByCampaignId(campaign.getId());
        BigDecimal totalCost = deliveries.stream()
            .filter(d -> d.getCost() != null)
            .map(MessageDelivery::getCost)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        campaign.setActualCost(totalCost);
        
        campaignRepository.save(campaign);
    }

    private MessagingService getMessagingService(MessageChannel channel) {
        switch (channel) {
            case EMAIL:
                return emailMessagingService;
            case SMS:
                return smsMessagingService;
            case WHATSAPP:
                return whatsAppMessagingService;
            default:
                return null;
        }
    }

    private List<BulkMessageRequest.RecipientInfo> getRecipientsFromFilters(
            Map<String, Object> filters, MessageChannel channel) {
        // TODO: Implement filtering logic based on CRM entities
        // For now, return empty list
        log.warn("Recipient filtering not yet implemented");
        return new ArrayList<>();
    }

    private Long getCurrentUserId() {
        // TODO: Get from Spring Security context
        return 1L;
    }

    @Override
    @Transactional
    public void pauseCampaign(Long campaignId) {
        BulkMessageCampaign campaign = campaignRepository.findById(campaignId)
            .orElseThrow(() -> new RuntimeException("Campaign not found"));
        
        if (campaign.getStatus() == BulkMessageCampaign.CampaignStatus.PROCESSING) {
            campaign.setStatus(BulkMessageCampaign.CampaignStatus.PAUSED);
            campaignRepository.save(campaign);
            log.info("Campaign {} paused", campaignId);
        }
    }

    @Override
    public void resumeCampaign(Long campaignId) {
        startCampaign(campaignId);
    }

    @Override
    @Transactional
    public void cancelCampaign(Long campaignId) {
        BulkMessageCampaign campaign = campaignRepository.findById(campaignId)
            .orElseThrow(() -> new RuntimeException("Campaign not found"));
        
        campaign.setStatus(BulkMessageCampaign.CampaignStatus.CANCELLED);
        campaignRepository.save(campaign);
        log.info("Campaign {} cancelled", campaignId);
    }

    @Override
    public BulkMessageResponse getCampaignStatus(Long campaignId) {
        BulkMessageCampaign campaign = campaignRepository.findById(campaignId)
            .orElseThrow(() -> new RuntimeException("Campaign not found"));
        
        return mapToResponse(campaign);
    }

    @Override
    public List<BulkMessageResponse> getAllCampaigns() {
        return campaignRepository.findAll().stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    @Override
    public List<BulkMessageResponse> getCampaignsByStatus(BulkMessageCampaign.CampaignStatus status) {
        return campaignRepository.findByStatus(status).stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    private BulkMessageResponse mapToResponse(BulkMessageCampaign campaign) {
        double progress = campaign.getTotalRecipients() > 0 
            ? (double) campaign.getSentCount() / campaign.getTotalRecipients() * 100 
            : 0.0;
        
        return BulkMessageResponse.builder()
            .campaignId(campaign.getId())
            .name(campaign.getName())
            .description(campaign.getDescription())
            .channel(campaign.getChannel())
            .status(campaign.getStatus())
            .totalRecipients(campaign.getTotalRecipients())
            .sentCount(campaign.getSentCount())
            .deliveredCount(campaign.getDeliveredCount())
            .failedCount(campaign.getFailedCount())
            .readCount(campaign.getReadCount())
            .scheduledAt(campaign.getScheduledAt())
            .startedAt(campaign.getStartedAt())
            .completedAt(campaign.getCompletedAt())
            .estimatedCost(campaign.getEstimatedCost())
            .actualCost(campaign.getActualCost())
            .errorMessage(campaign.getErrorMessage())
            .progressPercentage(progress)
            .build();
    }

    /**
     * Simple rate limiter for message sending
     */
    private static class RateLimiter {
        private final int maxPerMinute;
        private final java.util.Queue<Long> timestamps = new java.util.concurrent.ConcurrentLinkedQueue<>();
        
        public RateLimiter(Integer maxPerMinute) {
            this.maxPerMinute = maxPerMinute != null ? maxPerMinute : Integer.MAX_VALUE;
        }
        
        public void acquire() {
            if (maxPerMinute == Integer.MAX_VALUE) {
                return; // No rate limiting
            }
            
            long now = System.currentTimeMillis();
            long oneMinuteAgo = now - 60000;
            
            // Remove old timestamps
            while (!timestamps.isEmpty() && timestamps.peek() < oneMinuteAgo) {
                timestamps.poll();
            }
            
            // Wait if rate limit exceeded
            while (timestamps.size() >= maxPerMinute) {
                try {
                    Thread.sleep(100); // Wait 100ms and check again
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
                // Remove expired timestamps
                while (!timestamps.isEmpty() && timestamps.peek() < System.currentTimeMillis() - 60000) {
                    timestamps.poll();
                }
            }
            
            timestamps.offer(now);
        }
    }

    @Override
    @Transactional
    public void updateMessageDeliveryStatus(String providerMessageId, com.offket.crm.model.MessageStatus status, String errorMessage) {
        try {
            Optional<MessageDelivery> deliveryOpt = deliveryRepository.findByProviderMessageId(providerMessageId);
            
            if (deliveryOpt.isPresent()) {
                MessageDelivery delivery = deliveryOpt.get();
                MessageStatus oldStatus = delivery.getStatus();
                delivery.setStatus(status);
                
                if (errorMessage != null) {
                    delivery.setErrorMessage(errorMessage);
                }
                
                // Update timestamps based on status
                LocalDateTime now = LocalDateTime.now();
                if (status == MessageStatus.DELIVERED && delivery.getDeliveredAt() == null) {
                    delivery.setDeliveredAt(now);
                } else if (status == MessageStatus.READ && delivery.getReadAt() == null) {
                    delivery.setReadAt(now);
                } else if (status == MessageStatus.FAILED && delivery.getFailedAt() == null) {
                    delivery.setFailedAt(now);
                }
                
                deliveryRepository.save(delivery);
                
                // Update campaign counters
                BulkMessageCampaign campaign = delivery.getCampaign();
                if (campaign != null) {
                    updateCampaignCounters(campaign);
                }
                
                log.info("Updated message delivery status: {} -> {} for provider message ID: {}", 
                        oldStatus, status, providerMessageId);
            } else {
                log.warn("Message delivery not found for provider message ID: {}", providerMessageId);
            }
        } catch (Exception e) {
            log.error("Error updating message delivery status for {}: {}", providerMessageId, e.getMessage(), e);
        }
    }
}

