package com.offket.crm.whatsapp.scheduler;

import com.offket.crm.whatsapp.model.WhatsappMessage;
import com.offket.crm.whatsapp.repository.WhatsappMessageRepository;
import com.offket.crm.whatsapp.service.WhatsappMessageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class MessageRetryScheduler {

    private static final Logger logger = LoggerFactory.getLogger(MessageRetryScheduler.class);

    @Autowired
    private WhatsappMessageRepository whatsappMessageRepository;

    @Autowired
    private WhatsappMessageService whatsappMessageService;

    // Run every 5 minutes to check for failed messages that need retry
    @Scheduled(fixedDelay = 300000) // 5 minutes
    public void retryFailedMessages() {
        logger.info("Starting scheduled retry for failed WhatsApp messages");

        try {
            Pageable pageable = PageRequest.of(0, 50); // Process 50 messages at a time
            Page<WhatsappMessage> failedMessagesPage = whatsappMessageRepository
                    .findByStatusAndRetryCountLessThanOrderByCreatedAtAsc("FAILED", 3, pageable);

            List<WhatsappMessage> failedMessages = failedMessagesPage.getContent();

            if (failedMessages.isEmpty()) {
                logger.info("No failed messages found for retry");
                return;
            }

            logger.info("Found {} failed messages to retry", failedMessages.size());

            for (WhatsappMessage message : failedMessages) {
                try {
                    // Check if message is old enough to retry (at least 1 minute since last attempt)
                    if (message.getUpdatedAt() != null && 
                        message.getUpdatedAt().isAfter(LocalDateTime.now().minusMinutes(1))) {
                        continue; // Skip if too recent
                    }

                    logger.info("Retrying message ID: {}", message.getId());
                    whatsappMessageService.retrySendMessage(message);
                    
                } catch (Exception e) {
                    logger.error("Error retrying message ID {}: {}", message.getId(), e.getMessage(), e);
                    // Increment retry count even on exception to eventually stop retrying
                    message.setRetryCount(message.getRetryCount() + 1);
                    message.setUpdatedAt(LocalDateTime.now());
                    whatsappMessageRepository.save(message);
                }
            }
            
        } catch (Exception e) {
            logger.error("Error in retryFailedMessages scheduler: {}", e.getMessage(), e);
        }

        logger.info("Completed scheduled retry for failed WhatsApp messages");
    }
}