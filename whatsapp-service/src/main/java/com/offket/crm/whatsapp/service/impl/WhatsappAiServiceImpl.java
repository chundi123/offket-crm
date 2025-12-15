package com.offket.crm.whatsapp.service.impl;

import com.offket.crm.whatsapp.ai.AiService;
import com.offket.crm.whatsapp.dto.AiSmartReplyRequestDto;
import com.offket.crm.whatsapp.dto.AiSmartReplyResponseDto;
import com.offket.crm.whatsapp.mapper.WhatsappMessageMapper;
import com.offket.crm.whatsapp.model.WhatsappMessage;
import com.offket.crm.whatsapp.repository.WhatsappMessageRepository;
import com.offket.crm.whatsapp.service.WhatsappAiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class WhatsappAiServiceImpl implements WhatsappAiService {

    @Autowired
    private AiService aiService;

    @Autowired
    private WhatsappMessageRepository whatsappMessageRepository;

    @Autowired
    private WhatsappMessageMapper whatsappMessageMapper;

    @Override
    public AiSmartReplyResponseDto processIncomingMessageForAi(Long messageId) {
        WhatsappMessage message = whatsappMessageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Message not found with id: " + messageId));

        // Get chat history for context
        List<WhatsappMessage> chatHistory = whatsappMessageRepository
                .findByChatSessionIdOrderByCreatedAtAsc(message.getChatSessionId());

        List<String> historyTexts = chatHistory.stream()
                .map(WhatsappMessage::getContent)
                .collect(Collectors.toList());

        // Create AI request
        AiSmartReplyRequestDto requestDto = new AiSmartReplyRequestDto();
        requestDto.setMessageId(message.getId().toString());
        requestDto.setMessageContent(message.getContent());
        requestDto.setSenderPhoneNumber(message.getFromPhoneNumber());
        requestDto.setChatHistory(historyTexts);
        requestDto.setContext(determineContextFromMessageType(message.getMessageType()));

        // Generate AI response
        AiSmartReplyResponseDto responseDto = aiService.generateSmartReply(requestDto);

        // Update message with AI insights
        updateMessageWithAiData(message, responseDto);

        return responseDto;
    }

    @Override
    public void updateMessageWithAiInsights(Long messageId) {
        processIncomingMessageForAi(messageId);
    }

    private void updateMessageWithAiData(WhatsappMessage message, AiSmartReplyResponseDto responseDto) {
        // Update message with AI insights
        message.setCategory(responseDto.getSuggestedCategory());
        message.setSentiment(responseDto.getSentiment());
        message.setLeadScore(responseDto.getLeadQualificationScore());
        message.setSummary(responseDto.getChatSummary());
        message.setUpdatedAt(LocalDateTime.now());
        
        // Save updated message
        whatsappMessageRepository.save(message);
    }

    private String determineContextFromMessageType(String messageType) {
        if (messageType == null) {
            return "GENERAL";
        }
        
        String type = messageType.toUpperCase();
        if (type.contains("PRODUCT") || type.contains("ORDER") || type.contains("BUY")) {
            return "SALES";
        } else if (type.contains("SUPPORT") || type.contains("HELP") || type.contains("ISSUE")) {
            return "SUPPORT";
        } else if (type.contains("PAYMENT") || type.contains("BILL") || type.contains("INVOICE")) {
            return "PAYMENT";
        } else {
            return "GENERAL";
        }
    }
}