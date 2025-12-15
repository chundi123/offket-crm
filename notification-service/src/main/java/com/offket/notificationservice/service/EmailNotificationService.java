package com.offket.notificationservice.service;

import com.offket.notificationservice.model.Notification;

public interface EmailNotificationService {
    boolean sendEmail(Notification notification);
    boolean sendEmail(String to, String subject, String body);
}

