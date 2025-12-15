package com.offket.crm.whatsapp.service;

import com.offket.crm.whatsapp.dto.WhatsappMessageDto;
import com.offket.crm.whatsapp.dto.WhatsappMessageRequestDto;

public interface AIAutoReplyService {
    boolean shouldAutoReply(WhatsappMessageDto message);
    WhatsappMessageRequestDto generateAutoReply(WhatsappMessageDto incomingMessage);
    String analyzeMessageIntent(String messageContent);
    String generateContextualResponse(String messageContent, String context);
}

