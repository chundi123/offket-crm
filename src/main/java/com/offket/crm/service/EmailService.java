package com.offket.crm.service;

public interface EmailService {
    void sendSimpleMessage(String to, String subject, String text);
    void sendNotificationEmail(String to, String notificationType, String details);
}