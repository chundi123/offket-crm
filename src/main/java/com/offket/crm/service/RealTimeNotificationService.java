package com.offket.crm.service;

import com.offket.crm.dto.notification.WebSocketNotification;
import com.offket.crm.model.Notification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class RealTimeNotificationService {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @SuppressWarnings("null")
    public void broadcastNotification(Notification notification) {
        WebSocketNotification wsNotification = new WebSocketNotification();
        wsNotification.setId(notification.getId());
        wsNotification.setTitle(notification.getTitle());
        wsNotification.setMessage(notification.getMessage());
        wsNotification.setType(notification.getType() != null ? notification.getType().name() : "INFO");
        wsNotification.setCreatedAt(notification.getCreatedAt());
        wsNotification.setRead(false);

        // Broadcast to all users (in a real app, you might want to send to specific users)
        messagingTemplate.convertAndSend("/topic/notifications", wsNotification);
    }

    @SuppressWarnings("null")
    public void sendNotificationToUser(Long userId, Notification notification) {
        WebSocketNotification wsNotification = new WebSocketNotification();
        wsNotification.setId(notification.getId());
        wsNotification.setTitle(notification.getTitle());
        wsNotification.setMessage(notification.getMessage());
        wsNotification.setType(notification.getType() != null ? notification.getType().name() : "INFO");
        wsNotification.setCreatedAt(notification.getCreatedAt());
        wsNotification.setRead(false);

        // Send to specific user
        if (userId != null) {
            String userIdStr = userId.toString();
            messagingTemplate.convertAndSendToUser(
                    userIdStr, 
                    "/queue/notifications", 
                    wsNotification
            );
        }
    }
}