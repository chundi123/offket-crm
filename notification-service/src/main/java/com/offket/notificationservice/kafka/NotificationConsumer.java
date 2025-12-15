package com.offket.notificationservice.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.offket.notificationservice.dto.NotificationRequest;
import com.offket.notificationservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationConsumer {

    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "crm.notification.requests", groupId = "notification-service-group")
    public void consumeNotificationRequest(String message) {
        try {
            log.info("Received notification request from Kafka: {}", message);
            NotificationRequest request = objectMapper.readValue(message, NotificationRequest.class);
            notificationService.sendNotification(request);
        } catch (Exception e) {
            log.error("Error processing notification request from Kafka: {}", e.getMessage(), e);
        }
    }

    @KafkaListener(topics = "crm.notifications", groupId = "notification-service-group")
    public void consumeNotification(String message) {
        try {
            log.info("Received notification from Kafka: {}", message);
            NotificationRequest request = objectMapper.readValue(message, NotificationRequest.class);
            notificationService.sendNotification(request);
        } catch (Exception e) {
            log.error("Error processing notification from Kafka: {}", e.getMessage(), e);
        }
    }
}

