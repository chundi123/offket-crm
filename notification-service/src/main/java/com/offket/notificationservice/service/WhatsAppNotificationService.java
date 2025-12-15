package com.offket.notificationservice.service;

import com.offket.notificationservice.model.Notification;

public interface WhatsAppNotificationService {
    boolean sendWhatsApp(Notification notification);
    boolean sendWhatsApp(String to, String message);
}

