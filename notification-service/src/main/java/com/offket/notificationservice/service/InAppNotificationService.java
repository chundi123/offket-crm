package com.offket.notificationservice.service;

import com.offket.notificationservice.model.Notification;

public interface InAppNotificationService {
    void sendInAppNotification(Notification notification);
    void sendToUser(Long userId, Notification notification);
    void broadcastNotification(Notification notification);
}

