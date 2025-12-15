package com.offket.taskservice.service;

public interface EmailService {
    boolean sendTaskEmail(String to, String subject, String body);
}

