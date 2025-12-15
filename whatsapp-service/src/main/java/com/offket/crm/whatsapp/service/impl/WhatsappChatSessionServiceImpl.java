package com.offket.crm.whatsapp.service.impl;

import com.offket.crm.whatsapp.dto.WhatsappChatSessionDto;
import com.offket.crm.whatsapp.mapper.WhatsappChatSessionMapper;
import com.offket.crm.whatsapp.model.WhatsappChatSession;
import com.offket.crm.whatsapp.repository.WhatsappChatSessionRepository;
import com.offket.crm.whatsapp.service.WhatsappChatSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class WhatsappChatSessionServiceImpl implements WhatsappChatSessionService {

    @Autowired
    private WhatsappChatSessionRepository whatsappChatSessionRepository;

    @Autowired
    private WhatsappChatSessionMapper whatsappChatSessionMapper;

    @Override
    public Optional<WhatsappChatSessionDto> findByPhoneNumber(String phoneNumber) {
        Optional<WhatsappChatSession> chatSession = whatsappChatSessionRepository.findByWaPhone(phoneNumber);
        return chatSession.map(whatsappChatSessionMapper::toDto);
    }

    @Override
    public WhatsappChatSessionDto createChatSession(String phoneNumber, String accountId) {
        WhatsappChatSession chatSession = new WhatsappChatSession();
        chatSession.setWaPhone(phoneNumber);
        chatSession.setPhoneNumber(phoneNumber);
        chatSession.setAccountId(accountId);
        chatSession.setStatus("ACTIVE");
        
        chatSession = whatsappChatSessionRepository.save(chatSession);
        return whatsappChatSessionMapper.toDto(chatSession);
    }

    @Override
    public Long ensureChatSessionExists(String phoneNumber, String phoneNumberId) {
        Optional<WhatsappChatSession> existingSession = whatsappChatSessionRepository.findByWaPhone(phoneNumber);
        
        if (existingSession.isPresent()) {
            return existingSession.get().getId();
        } else {
            // Create new chat session
            WhatsappChatSession chatSession = new WhatsappChatSession();
            chatSession.setWaPhone(phoneNumber);
            chatSession.setPhoneNumber(phoneNumber);
            chatSession.setAccountId(phoneNumberId);
            chatSession.setStatus("ACTIVE");
            
            chatSession = whatsappChatSessionRepository.save(chatSession);
            return chatSession.getId();
        }
    }
}