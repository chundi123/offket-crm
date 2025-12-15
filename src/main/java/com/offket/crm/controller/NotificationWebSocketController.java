package com.offket.crm.controller;

import com.offket.crm.model.Notification;
import com.offket.crm.service.WebSocketNotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.annotation.SubscribeMapping;
import org.springframework.stereotype.Controller;

@Controller
public class NotificationWebSocketController {

    @SuppressWarnings("unused")
    @Autowired
    private WebSocketNotificationService webSocketNotificationService;

    @SubscribeMapping("/notifications")
    public String subscribeToNotifications() {
        return "Subscribed to notifications";
    }

    @MessageMapping("/notification.read")
    public void markNotificationAsRead(@Payload Notification notification) {
        // Handle marking notification as read
        // In a real implementation, you would update the notification status in the database
    }
}