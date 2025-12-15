package com.offket.crm.whatsapp.service;

import com.offket.crm.whatsapp.dto.WhatsappMessageDto;
import com.offket.crm.whatsapp.dto.WhatsappMessageRequestDto;
import com.offket.crm.whatsapp.dto.WhatsappTemplateMessageRequestDto;
import com.offket.crm.whatsapp.model.WhatsappMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface WhatsappMessageService {

    WhatsappMessageDto sendTextMessage(WhatsappMessageRequestDto requestDto);

    WhatsappMessageDto sendTemplateMessage(WhatsappTemplateMessageRequestDto requestDto);

    WhatsappMessageDto sendMediaMessage(WhatsappMessageRequestDto requestDto);

    List<WhatsappMessageDto> getMessagesByChatSessionId(Long chatSessionId);

    Page<WhatsappMessageDto> getMessagesByChatSessionId(Long chatSessionId, Pageable pageable);

    WhatsappMessageDto getMessageById(Long id);

    void updateMessageStatus(Long messageId, String status);

    void retrySendMessage(WhatsappMessage message);
}