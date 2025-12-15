package com.offket.crm.whatsapp.ai;

import com.offket.crm.whatsapp.dto.AiSmartReplyRequestDto;
import com.offket.crm.whatsapp.dto.AiSmartReplyResponseDto;

public interface AiService {
    AiSmartReplyResponseDto generateSmartReply(AiSmartReplyRequestDto requestDto);
    String autoTagMessage(String messageContent);
    double qualifyLeadFromChat(String chatContent);
    String analyzeSentiment(String messageContent);
    String generateChatSummary(String chatContent);
}