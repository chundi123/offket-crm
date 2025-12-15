package com.offket.ticketservice.service;

public interface EmailService {
    boolean sendTicketEmail(String to, String subject, String body);
}

