package com.offket.crm.service;

import com.offket.crm.model.Notification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class WebSocketNotificationService {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @SuppressWarnings("null")
    public void sendNotificationToUser(Long userId, Notification notification) {
        try {
            String destination = "/queue/notifications/user/" + userId;
            messagingTemplate.convertAndSend(destination, notification);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("null")
    public void broadcastNotification(Notification notification) {
        try {
            messagingTemplate.convertAndSend("/topic/notifications", notification);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}