package com.offket.crm.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * ENTERPRISE-GRADE: Dead Letter Topic Consumer
 * 
 * CRITICAL: Handles messages that failed after all retries
 * 
 * Purpose:
 * - Prevents message loss
 * - Enables manual recovery
 * - Provides audit trail for failures
 * - Prevents consumer blocking
 * 
 * Strategy:
 * - Log failed messages with full context
 * - Store in database for manual review
 * - Alert operations team
 * - Never block consumer processing
 */
@Service
@ConditionalOnProperty(name = "spring.kafka.bootstrap-servers")
public class KafkaDeadLetterConsumer {

    private static final Logger log = LoggerFactory.getLogger(KafkaDeadLetterConsumer.class);
    private static final String DLQ_TOPIC = "crm-notifications-dlq";

    public KafkaDeadLetterConsumer() {
        // Constructor for Spring bean creation
    }

    /**
     * ENTERPRISE-GRADE: DLQ Consumer
     * 
     * Handles messages that failed after all retry attempts
     * This ensures one bad message NEVER blocks the consumer
     * 
     * @param failedMessage The message that failed processing
     * @param acknowledgment Manual acknowledgment
     */
    @KafkaListener(topics = DLQ_TOPIC, groupId = "crm-dlq-group")
    public void consumeDeadLetterMessage(String failedMessage, Acknowledgment acknowledgment) {
        try {
            log.error("DEAD LETTER MESSAGE RECEIVED: {}", failedMessage);
            
            // ENTERPRISE: Log with full context for operations team
            Map<String, Object> dlqRecord = new HashMap<>();
            dlqRecord.put("message", failedMessage);
            dlqRecord.put("timestamp", LocalDateTime.now().toString());
            dlqRecord.put("topic", DLQ_TOPIC);
            dlqRecord.put("action", "DLQ_CONSUMED");
            
            // TODO: Store in database for manual review
            // TODO: Send alert to operations team
            // TODO: Create ticket in issue tracking system
            
            log.error("DLQ Record: {}", dlqRecord);
            
            // Always acknowledge DLQ messages to prevent blocking
            // Operations team will handle manually
            if (acknowledgment != null) {
                acknowledgment.acknowledge();
            }
            
        } catch (Exception e) {
            // CRITICAL: Even DLQ processing failures should not block
            log.error("CRITICAL: Failed to process DLQ message. Message: {}", failedMessage, e);
            
            // Acknowledge to prevent infinite loop
            if (acknowledgment != null) {
                acknowledgment.acknowledge();
            }
        }
    }
}

