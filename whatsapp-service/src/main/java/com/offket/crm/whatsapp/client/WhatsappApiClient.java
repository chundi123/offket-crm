package com.offket.crm.whatsapp.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.offket.crm.whatsapp.dto.WhatsappMessageRequestDto;
import com.offket.crm.whatsapp.dto.WhatsappTemplateMessageRequestDto;
import com.offket.crm.whatsapp.util.WhatsappApiUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * PRODUCTION-READY WhatsApp API Client
 * 
 * CRITICAL FIX: Wrapped with Resilience4j retry for fault tolerance
 */
@Component
public class WhatsappApiClient {

    private static final Logger logger = LoggerFactory.getLogger(WhatsappApiClient.class);

    @Value("${whatsapp.api.phone-number-id}")
    private String phoneNumberId;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private WhatsappApiUtil whatsappApiUtil;

    /**
     * CRITICAL FIX: Wrapped with @Retry annotation
     * Automatically retries on network errors and 5xx errors
     * Uses exponential backoff (1s, 2s, 4s)
     */
    @Retry(name = "whatsappApi")
    public String sendTextMessage(WhatsappMessageRequestDto requestDto) {
        try {
            String url = whatsappApiUtil.buildApiUrl(phoneNumberId, "messages");
            HttpHeaders headers = whatsappApiUtil.createHeaders();

            var payload = whatsappApiUtil.createTextMessagePayload(requestDto.getTo(), requestDto.getText());
            
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
            
            logger.info("Text message sent. Response: {}", response.getBody());
            return response.getBody();
        } catch (Exception e) {
            logger.error("Error sending text message: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to send text message", e);
        }
    }

    /**
     * CRITICAL FIX: Wrapped with @Retry annotation
     */
    @Retry(name = "whatsappApi")
    public String sendTemplateMessage(WhatsappTemplateMessageRequestDto requestDto) {
        try {
            String url = whatsappApiUtil.buildApiUrl(phoneNumberId, "messages");
            HttpHeaders headers = whatsappApiUtil.createHeaders();

            var payload = whatsappApiUtil.createTemplateMessagePayload(
                requestDto.getTo(),
                requestDto.getTemplateName(),
                requestDto.getTemplateLanguage(),
                requestDto.getComponents()
            );

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);

            logger.info("Template message sent. Response: {}", response.getBody());
            return response.getBody();
        } catch (Exception e) {
            logger.error("Error sending template message: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to send template message", e);
        }
    }

    /**
     * CRITICAL FIX: Wrapped with @Retry annotation
     */
    @Retry(name = "whatsappApi")
    public String sendMediaMessage(WhatsappMessageRequestDto requestDto) {
        try {
            String url = whatsappApiUtil.buildApiUrl(phoneNumberId, "messages");
            HttpHeaders headers = whatsappApiUtil.createHeaders();

            var payload = whatsappApiUtil.createMediaMessagePayload(
                requestDto.getTo(),
                requestDto.getType(),
                requestDto.getMediaUrl(),
                requestDto.getCaption()
            );

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);

            logger.info("Media message sent. Response: {}", response.getBody());
            return response.getBody();
        } catch (Exception e) {
            logger.error("Error sending media message: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to send media message", e);
        }
    }
}