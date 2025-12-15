package com.offket.crm.whatsapp.service.impl;

import com.offket.crm.whatsapp.dto.WhatsappMessageDto;
import com.offket.crm.whatsapp.dto.WhatsappMessageRequestDto;
import com.offket.crm.whatsapp.service.AIAutoReplyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class AIAutoReplyServiceImpl implements AIAutoReplyService {

    private static final Logger logger = LoggerFactory.getLogger(AIAutoReplyServiceImpl.class);

    @Value("${ai.service.url:http://localhost:8090/api/ai}")
    private String aiServiceUrl;

    private final RestTemplate restTemplate;
    private final Map<String, String> commonResponses;

    public AIAutoReplyServiceImpl(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
        this.commonResponses = initializeCommonResponses();
    }

    @Override
    public boolean shouldAutoReply(WhatsappMessageDto message) {
        // Don't auto-reply to messages sent by us
        if (Boolean.TRUE.equals(message.getFromMe())) {
            return false;
        }

        // Don't auto-reply to media-only messages without text
        if (message.getContent() == null || message.getContent().trim().isEmpty()) {
            return false;
        }

        // Check if message is a greeting or common question
        String content = message.getContent().toLowerCase().trim();
        
        // Simple keyword-based detection
        String[] greetings = {"hello", "hi", "hey", "good morning", "good afternoon", "good evening"};
        String[] questions = {"what", "when", "where", "how", "why", "who", "?", "help", "support"};
        
        boolean isGreeting = Arrays.stream(greetings).anyMatch(content::startsWith);
        boolean isQuestion = Arrays.stream(questions).anyMatch(content::contains);
        
        return isGreeting || isQuestion;
    }

    @Override
    public WhatsappMessageRequestDto generateAutoReply(WhatsappMessageDto incomingMessage) {
        logger.info("Generating auto-reply for message: {}", incomingMessage.getId());

        String intent = analyzeMessageIntent(incomingMessage.getContent());
        String response = generateContextualResponse(incomingMessage.getContent(), intent);

        WhatsappMessageRequestDto reply = new WhatsappMessageRequestDto();
        reply.setTo(incomingMessage.getFromPhoneNumber());
        reply.setText(response);
        reply.setChatSessionId(incomingMessage.getChatSessionId());

        return reply;
    }

    @Override
    public String analyzeMessageIntent(String messageContent) {
        if (messageContent == null || messageContent.trim().isEmpty()) {
            return "UNKNOWN";
        }

        String content = messageContent.toLowerCase().trim();

        // Intent classification
        if (content.matches(".*(hello|hi|hey|greetings).*")) {
            return "GREETING";
        } else if (content.matches(".*(price|cost|pricing|how much).*")) {
            return "PRICING";
        } else if (content.matches(".*(support|help|issue|problem|error).*")) {
            return "SUPPORT";
        } else if (content.matches(".*(order|purchase|buy|product).*")) {
            return "PURCHASE";
        } else if (content.matches(".*(thank|thanks|appreciate).*")) {
            return "GRATITUDE";
        } else if (content.matches(".*(cancel|refund|return).*")) {
            return "CANCELLATION";
        } else if (content.matches(".*\\?.*")) {
            return "QUESTION";
        } else {
            return "GENERAL";
        }
    }

    @Override
    public String generateContextualResponse(String messageContent, String context) {
        // Try AI service first
        try {
            return callAIService(messageContent, context);
        } catch (Exception e) {
            logger.warn("AI service unavailable, using rule-based response: {}", e.getMessage());
        }

        // Fallback to rule-based responses
        return getRuleBasedResponse(context, messageContent);
    }

    private String callAIService(String messageContent, String context) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> request = new HashMap<>();
            request.put("message", messageContent);
            request.put("context", context);
            request.put("type", "whatsapp_reply");

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);
            ResponseEntity<Map> response = restTemplate.exchange(
                    aiServiceUrl + "/generate-reply",
                    HttpMethod.POST,
                    entity,
                    Map.class
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                return (String) response.getBody().get("reply");
            }
        } catch (Exception e) {
            logger.error("Error calling AI service: {}", e.getMessage(), e);
            throw e;
        }

        return getRuleBasedResponse(context, messageContent);
    }

    private String getRuleBasedResponse(String intent, String originalMessage) {
        switch (intent) {
            case "GREETING":
                return "Hello! Thank you for contacting us. How can I assist you today?";
            case "PRICING":
                return "Thank you for your interest! Our pricing varies based on your needs. A member of our team will contact you shortly with detailed information.";
            case "SUPPORT":
                return "I'm here to help! Could you please provide more details about the issue you're experiencing?";
            case "PURCHASE":
                return "Great! I'd be happy to help you with your purchase. Let me connect you with our sales team.";
            case "GRATITUDE":
                return "You're welcome! Is there anything else I can help you with?";
            case "CANCELLATION":
                return "I understand you'd like to cancel. Let me connect you with our support team to assist with this request.";
            case "QUESTION":
                return "Thank you for your question. Let me get that information for you. One moment please.";
            default:
                return "Thank you for your message. Our team will respond to you shortly.";
        }
    }

    private Map<String, String> initializeCommonResponses() {
        Map<String, String> responses = new HashMap<>();
        responses.put("greeting", "Hello! How can I help you today?");
        responses.put("pricing", "Thank you for your interest. Our team will contact you with pricing details.");
        responses.put("support", "I'm here to help. Please describe your issue.");
        return responses;
    }
}

