package com.offket.ticketservice.service;

public interface WhatsAppService {
    boolean sendTicketMessage(String to, String message);
}

