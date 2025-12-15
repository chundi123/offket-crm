package com.offket.notificationservice.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;

    public void sendNotificationEvent(String event) {
        try {
            kafkaTemplate.send("crm.notification.events", event);
            log.debug("Sent notification event to Kafka");
        } catch (Exception e) {
            log.error("Error sending notification event to Kafka: {}", e.getMessage(), e);
        }
    }

    public void sendNotificationRequest(String request) {
        try {
            kafkaTemplate.send("crm.notification.requests", request);
            log.debug("Sent notification request to Kafka");
        } catch (Exception e) {
            log.error("Error sending notification request to Kafka: {}", e.getMessage(), e);
        }
    }
}

