package com.offket.crm.whatsapp.service;

import com.offket.crm.whatsapp.dto.WhatsappChatSessionDto;

import java.util.Optional;

public interface WhatsappChatSessionService {
    Optional<WhatsappChatSessionDto> findByPhoneNumber(String phoneNumber);
    WhatsappChatSessionDto createChatSession(String phoneNumber, String accountId);
    Long ensureChatSessionExists(String phoneNumber, String phoneNumberId);
}