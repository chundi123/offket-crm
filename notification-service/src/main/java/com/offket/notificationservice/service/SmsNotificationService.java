package com.offket.notificationservice.service;

import com.offket.notificationservice.model.Notification;

public interface SmsNotificationService {
    boolean sendSms(Notification notification);
    boolean sendSms(String to, String message);
}

