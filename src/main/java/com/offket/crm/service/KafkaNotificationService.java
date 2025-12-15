package com.offket.crm.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.offket.crm.event.NotificationEvent;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@Profile("!test")
@ConditionalOnBean(KafkaTemplate.class)
public class KafkaNotificationService {

    private static final String NOTIFICATION_TOPIC = "crm-notifications";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public KafkaNotificationService(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void sendNotification(NotificationEvent notificationEvent) {
        try {
            String notificationJson = objectMapper.writeValueAsString(notificationEvent);
            kafkaTemplate.send(NOTIFICATION_TOPIC, notificationJson);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        } catch (Exception e) {
            // Gracefully handle Kafka connection errors
            System.err.println("Failed to send notification to Kafka: " + e.getMessage());
        }
    }
}