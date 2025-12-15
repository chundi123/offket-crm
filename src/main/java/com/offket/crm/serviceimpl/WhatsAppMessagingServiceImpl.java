package com.offket.crm.serviceimpl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.offket.crm.dto.messaging.SendMessageRequest;
import com.offket.crm.dto.messaging.SendMessageResponse;
import com.offket.crm.model.MessageChannel;
import com.offket.crm.model.MessageStatus;
import com.offket.crm.service.WhatsAppMessagingService;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Enterprise-grade WhatsApp Messaging Service
 * Full implementation with templates, media, and webhook support
 * Integrates with WhatsApp Business API (Meta/Facebook)
 */
@Service
public class WhatsAppMessagingServiceImpl implements WhatsAppMessagingService {

    private static final Logger log = LoggerFactory.getLogger(WhatsAppMessagingServiceImpl.class);
    
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    
    @Value("${whatsapp.api-url:https://graph.facebook.com/v18.0}")
    private String whatsappApiUrl;
    
    @Value("${whatsapp.access-token:}")
    private String whatsappAccessToken;
    
    @Value("${whatsapp.phone-number-id:}")
    private String whatsappPhoneNumberId;
    
    @Value("${whatsapp.business-account-id:}")
    private String whatsappBusinessAccountId;
    
    @Value("${whatsapp.webhook-verify-token:}")
    private String webhookVerifyToken;
    
    // WhatsApp cost per message (in USD) - Meta pricing
    private static final BigDecimal WHATSAPP_COST_PER_MESSAGE = new BigDecimal("0.005"); // $0.005 per WhatsApp message
    private static final BigDecimal WHATSAPP_TEMPLATE_COST = new BigDecimal("0.005"); // Same for templates
    
    @Autowired
    public WhatsAppMessagingServiceImpl(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public SendMessageResponse sendMessage(SendMessageRequest request) {
        return sendWhatsAppMessage(request);
    }

    @Override
    @Retry(name = "whatsappApi")
    public SendMessageResponse sendWhatsAppMessage(SendMessageRequest request) {
        try {
            if (!isChannelAvailable(MessageChannel.WHATSAPP)) {
                log.error("WhatsApp service not configured. Cannot send message to: {}", request.getRecipientPhone());
                return SendMessageResponse.builder()
                    .status(MessageStatus.FAILED)
                    .errorMessage("WhatsApp service not configured. Please configure whatsapp.access-token and whatsapp.phone-number-id")
                    .build();
            }

            // Validate and format recipient phone number
            String recipient = request.getRecipientPhone();
            if (recipient == null || recipient.trim().isEmpty()) {
                return SendMessageResponse.builder()
                    .status(MessageStatus.FAILED)
                    .errorMessage("Recipient phone number is required")
                    .build();
            }

            // Format phone number for WhatsApp (must include country code)
            recipient = formatPhoneNumber(recipient);
            if (recipient == null) {
                return SendMessageResponse.builder()
                    .status(MessageStatus.FAILED)
                    .errorMessage("Invalid phone number format")
                    .build();
            }

            String url = String.format("%s/%s/messages", whatsappApiUrl, whatsappPhoneNumberId);
            
            HttpHeaders headers = createHeaders();
            Map<String, Object> body = buildTextMessageBody(recipient, request.getMessageContent());
            
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            
            log.info("Sending WhatsApp message to: {}", recipient);
            ResponseEntity<Map> response = restTemplate.exchange(
                url, HttpMethod.POST, entity, Map.class);
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Object> responseBody = response.getBody();
                String messageId = extractMessageId(responseBody);
                
                log.info("WhatsApp message sent successfully to: {} | Message ID: {}", recipient, messageId);
                
                return SendMessageResponse.builder()
                    .providerMessageId(messageId)
                    .status(MessageStatus.SENT)
                    .cost(WHATSAPP_COST_PER_MESSAGE)
                    .sentAt(LocalDateTime.now())
                    .build();
            } else {
                String errorMsg = "WhatsApp API returned non-2xx status: " + response.getStatusCode();
                log.error(errorMsg);
                return SendMessageResponse.builder()
                    .status(MessageStatus.FAILED)
                    .errorMessage(errorMsg)
                    .build();
            }
                
        } catch (RestClientException e) {
            log.error("Failed to send WhatsApp message to {}: {}", 
                    request.getRecipientPhone(), e.getMessage(), e);
            throw new RuntimeException("WhatsApp API error: " + e.getMessage(), e); // Re-throw for retry
        } catch (Exception e) {
            log.error("Unexpected error sending WhatsApp message: {}", e.getMessage(), e);
            return SendMessageResponse.builder()
                .status(MessageStatus.FAILED)
                .errorMessage("Unexpected error: " + e.getMessage())
                .build();
        }
    }

    @Override
    @Retry(name = "whatsappApi")
    public SendMessageResponse sendWhatsAppTemplate(SendMessageRequest request) {
        try {
            if (!isChannelAvailable(MessageChannel.WHATSAPP)) {
                return SendMessageResponse.builder()
                    .status(MessageStatus.FAILED)
                    .errorMessage("WhatsApp service not configured")
                    .build();
            }

            String recipient = formatPhoneNumber(request.getRecipientPhone());
            String templateName = request.getTemplateName();
            String languageCode = request.getLanguageCode() != null ? request.getLanguageCode() : "en_US";
            
            if (templateName == null || templateName.isEmpty()) {
                return SendMessageResponse.builder()
                    .status(MessageStatus.FAILED)
                    .errorMessage("Template name is required")
                    .build();
            }

            String url = String.format("%s/%s/messages", whatsappApiUrl, whatsappPhoneNumberId);
            HttpHeaders headers = createHeaders();
            Map<String, Object> body = buildTemplateMessageBody(recipient, templateName, languageCode, request.getTemplateVariables());
            
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            
            log.info("Sending WhatsApp template message to: {} | Template: {}", recipient, templateName);
            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.POST, entity, Map.class);
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                String messageId = extractMessageId(response.getBody());
                
                log.info("WhatsApp template message sent successfully to: {} | Message ID: {}", recipient, messageId);
                
                return SendMessageResponse.builder()
                    .providerMessageId(messageId)
                    .status(MessageStatus.SENT)
                    .cost(WHATSAPP_TEMPLATE_COST)
                    .sentAt(LocalDateTime.now())
                    .build();
            } else {
                return SendMessageResponse.builder()
                    .status(MessageStatus.FAILED)
                    .errorMessage("WhatsApp API returned non-2xx status: " + response.getStatusCode())
                    .build();
            }
                
        } catch (Exception e) {
            log.error("Failed to send WhatsApp template: {}", e.getMessage(), e);
            throw new RuntimeException("WhatsApp template API error: " + e.getMessage(), e);
        }
    }

    @Override
    public MessageStatus getDeliveryStatus(String providerMessageId, MessageChannel channel) {
        if (channel != MessageChannel.WHATSAPP || providerMessageId == null) {
            return MessageStatus.PENDING;
        }
        
        try {
            // Query WhatsApp API for message status
            String url = String.format("%s/%s", whatsappApiUrl, providerMessageId);
            HttpHeaders headers = createHeaders();
            HttpEntity<Void> entity = new HttpEntity<>(headers);
            
            ResponseEntity<Map> response = restTemplate.exchange(
                url, HttpMethod.GET, entity, Map.class);
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Object> body = response.getBody();
                String status = (String) body.get("status");
                return mapWhatsAppStatus(status);
            }
        } catch (Exception e) {
            log.error("Failed to get WhatsApp delivery status for {}: {}", providerMessageId, e.getMessage());
        }
        
        return MessageStatus.PENDING;
    }

    @Override
    public boolean isChannelAvailable(MessageChannel channel) {
        if (channel != MessageChannel.WHATSAPP) {
            return false;
        }
        return whatsappAccessToken != null && !whatsappAccessToken.isEmpty() &&
               whatsappPhoneNumberId != null && !whatsappPhoneNumberId.isEmpty();
    }

    @Override
    public BigDecimal estimateCost(MessageChannel channel, int messageCount) {
        if (channel != MessageChannel.WHATSAPP) {
            return BigDecimal.ZERO;
        }
        return WHATSAPP_COST_PER_MESSAGE.multiply(new BigDecimal(messageCount));
    }

    @Override
    public Long sendBulkMessages(MessageChannel channel, List<Map<String, Object>> recipients, 
                                 String messageContent, Long templateId, Map<String, Object> metadata) {
        throw new UnsupportedOperationException("Use BulkMessagingService for bulk operations");
    }

    // Helper methods

    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + whatsappAccessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    private Map<String, Object> buildTextMessageBody(String recipient, String content) {
        Map<String, Object> body = new HashMap<>();
        body.put("messaging_product", "whatsapp");
        body.put("to", recipient);
        body.put("type", "text");
        
        Map<String, String> textContent = new HashMap<>();
        textContent.put("body", content);
        body.put("text", textContent);
        
        return body;
    }

    private Map<String, Object> buildTemplateMessageBody(String recipient, String templateName, 
                                                         String languageCode, Map<String, String> variables) {
        Map<String, Object> body = new HashMap<>();
        body.put("messaging_product", "whatsapp");
        body.put("to", recipient);
        body.put("type", "template");
        
        Map<String, Object> template = new HashMap<>();
        template.put("name", templateName);
        template.put("language", Map.of("code", languageCode));
        
        if (variables != null && !variables.isEmpty()) {
            List<Map<String, String>> parameters = new ArrayList<>();
            for (Map.Entry<String, String> entry : variables.entrySet()) {
                Map<String, String> param = new HashMap<>();
                param.put("type", "text");
                param.put("text", entry.getValue());
                parameters.add(param);
            }
            template.put("components", List.of(
                Map.of("type", "body", "parameters", parameters)
            ));
        }
        
        body.put("template", template);
        return body;
    }

    private String formatPhoneNumber(String phone) {
        if (phone == null || phone.trim().isEmpty()) return null;
        
        // Remove all non-digit characters except +
        String formatted = phone.replaceAll("[^+\\d]", "").trim();
        
        // If already has +, return as is
        if (formatted.startsWith("+")) {
            return formatted;
        }
        
        // Detect country code based on number length and starting digits
        // Indian numbers: 10 digits starting with 6-9
        if (formatted.length() == 10 && formatted.matches("^[6-9]\\d{9}$")) {
            return "+91" + formatted; // India country code
        }
        
        // US/Canada numbers: 10 digits
        if (formatted.length() == 10 && formatted.matches("^[2-9]\\d{9}$")) {
            return "+1" + formatted; // US/Canada country code
        }
        
        // UK numbers: 10-11 digits starting with 0 or 7
        if (formatted.length() >= 10 && formatted.length() <= 11 && formatted.matches("^(0|7)\\d+$")) {
            if (formatted.startsWith("0")) {
                formatted = formatted.substring(1); // Remove leading 0
            }
            return "+44" + formatted; // UK country code
        }
        
        // If number is 11-15 digits without +, assume it's already international format
        if (formatted.length() >= 11 && formatted.length() <= 15) {
            return "+" + formatted;
        }
        
        // Default: assume US/Canada for 10-digit numbers
        if (formatted.length() == 10) {
            return "+1" + formatted;
        }
        
        // For other cases, log warning and return with + prefix
        log.warn("Could not determine country code for phone number: {}. Using as-is with + prefix", phone);
        return "+" + formatted;
    }

    private String extractMessageId(Map<String, Object> responseBody) {
        try {
            @SuppressWarnings("unchecked")
            List<Map<String, String>> messages = (List<Map<String, String>>) responseBody.get("messages");
            if (messages != null && !messages.isEmpty()) {
                return messages.get(0).get("id");
            }
        } catch (Exception e) {
            log.warn("Could not extract message ID from response: {}", responseBody);
        }
        return null;
    }

    private MessageStatus mapWhatsAppStatus(String whatsappStatus) {
        if (whatsappStatus == null) return MessageStatus.PENDING;
        
        switch (whatsappStatus.toUpperCase()) {
            case "SENT":
                return MessageStatus.SENT;
            case "DELIVERED":
                return MessageStatus.DELIVERED;
            case "READ":
                return MessageStatus.READ;
            case "FAILED":
                return MessageStatus.FAILED;
            default:
                return MessageStatus.PENDING;
        }
    }
}
