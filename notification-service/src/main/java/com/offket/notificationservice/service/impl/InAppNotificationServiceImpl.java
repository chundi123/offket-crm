package com.offket.notificationservice.service.impl;

import com.offket.notificationservice.dto.NotificationResponse;
import com.offket.notificationservice.model.Notification;
import com.offket.notificationservice.service.InAppNotificationService;
import com.offket.notificationservice.service.NotificationMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class InAppNotificationServiceImpl implements InAppNotificationService {

    private final SimpMessagingTemplate messagingTemplate;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final NotificationMapper notificationMapper;

    @Override
    @Transactional
    public void sendInAppNotification(Notification notification) {
        try {
            NotificationResponse response = notificationMapper.toResponse(notification);
            
            // Send via WebSocket to specific user
            sendToUser(notification.getUserId(), notification);
            
            // Also publish to Kafka for other services
            publishToKafka(notification);
            
            log.info("In-app notification sent to user {}", notification.getUserId());
        } catch (Exception e) {
            log.error("Error sending in-app notification: {}", e.getMessage(), e);
        }
    }

    @Override
    public void sendToUser(Long userId, Notification notification) {
        try {
            NotificationResponse response = notificationMapper.toResponse(notification);
            String destination = "/user/" + userId + "/notifications";
            messagingTemplate.convertAndSend(destination, response);
            log.debug("WebSocket notification sent to user {} at {}", userId, destination);
        } catch (Exception e) {
            log.error("Error sending WebSocket notification to user {}: {}", userId, e.getMessage(), e);
        }
    }

    @Override
    public void broadcastNotification(Notification notification) {
        try {
            NotificationResponse response = notificationMapper.toResponse(notification);
            messagingTemplate.convertAndSend("/topic/notifications", response);
            log.info("Broadcast notification sent to all users");
        } catch (Exception e) {
            log.error("Error broadcasting notification: {}", e.getMessage(), e);
        }
    }

    private void publishToKafka(Notification notification) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", "notification.sent");
            event.put("notificationId", notification.getId());
            event.put("userId", notification.getUserId());
            event.put("channel", notification.getChannel());
            event.put("type", notification.getType());
            event.put("title", notification.getTitle());
            event.put("message", notification.getMessage());
            event.put("timestamp", notification.getCreatedAt().toString());

            kafkaTemplate.send("crm.notification.events", event.toString());
            log.debug("Published notification event to Kafka");
        } catch (Exception e) {
            log.error("Error publishing notification to Kafka: {}", e.getMessage(), e);
        }
    }
}

