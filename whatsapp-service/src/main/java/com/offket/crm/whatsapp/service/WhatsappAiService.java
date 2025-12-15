package com.offket.crm.whatsapp.service;

import com.offket.crm.whatsapp.dto.AiSmartReplyResponseDto;

public interface WhatsappAiService {
    AiSmartReplyResponseDto processIncomingMessageForAi(Long messageId);
    void updateMessageWithAiInsights(Long messageId);
}