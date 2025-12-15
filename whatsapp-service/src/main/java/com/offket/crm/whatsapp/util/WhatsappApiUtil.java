package com.offket.crm.whatsapp.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class WhatsappApiUtil {

    private static final Logger logger = LoggerFactory.getLogger(WhatsappApiUtil.class);

    @Value("${whatsapp.api.base-url}")
    private String baseUrl;

    @Value("${whatsapp.api.access-token}")
    private String accessToken;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public WhatsappApiUtil(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    public String buildApiUrl(String phoneNumberId, String endpoint) {
        return baseUrl + "/" + phoneNumberId + "/" + endpoint;
    }

    public HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);
        return headers;
    }

    public boolean isSuccessResponse(String response) {
        try {
            JsonNode rootNode = objectMapper.readTree(response);
            return rootNode.has("success") && rootNode.get("success").asBoolean();
        } catch (Exception e) {
            logger.error("Error parsing response: {}", e.getMessage(), e);
            return false;
        }
    }

    public Map<String, Object> createTextMessagePayload(String to, String text) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("messaging_product", "whatsapp");
        payload.put("to", to);
        payload.put("type", "text");

        Map<String, Object> textObj = new HashMap<>();
        textObj.put("body", text);
        payload.put("text", textObj);

        return payload;
    }

    public Map<String, Object> createTemplateMessagePayload(String to, String templateName, String languageCode, Object components) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("messaging_product", "whatsapp");
        payload.put("to", to);
        payload.put("type", "template");

        Map<String, Object> templateObj = new HashMap<>();
        templateObj.put("name", templateName);

        Map<String, Object> languageObj = new HashMap<>();
        languageObj.put("code", languageCode);
        templateObj.put("language", languageObj);

        if (components != null) {
            templateObj.put("components", components);
        }

        payload.put("template", templateObj);

        return payload;
    }

    public Map<String, Object> createMediaMessagePayload(String to, String type, String mediaId, String caption) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("messaging_product", "whatsapp");
        payload.put("to", to);
        payload.put("type", type);

        Map<String, Object> mediaObj = new HashMap<>();
        mediaObj.put("id", mediaId);

        if (caption != null && !caption.isEmpty()) {
            mediaObj.put("caption", caption);
        }

        payload.put(type, mediaObj);

        return payload;
    }

    public Map<String, Object> createInteractiveMessagePayload(String to, String type, Object content) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("messaging_product", "whatsapp");
        payload.put("to", to);
        payload.put("type", "interactive");
        payload.put("interactive", content);
        return payload;
    }

    public Map<String, Object> createLocationMessagePayload(String to, double latitude, double longitude, String name, String address) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("messaging_product", "whatsapp");
        payload.put("to", to);
        payload.put("type", "location");

        Map<String, Object> locationObj = new HashMap<>();
        locationObj.put("latitude", latitude);
        locationObj.put("longitude", longitude);
        locationObj.put("name", name);
        locationObj.put("address", address);
        payload.put("location", locationObj);

        return payload;
    }

    public Map<String, Object> createContactsMessagePayload(String to, List<Object> contacts) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("messaging_product", "whatsapp");
        payload.put("to", to);
        payload.put("type", "contacts");
        payload.put("contacts", contacts);
        return payload;
    }

    public Map<String, Object> createReactionMessagePayload(String to, String messageId, String emoji) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("messaging_product", "whatsapp");
        payload.put("to", to);
        payload.put("type", "reaction");

        Map<String, Object> reactionObj = new HashMap<>();
        reactionObj.put("message_id", messageId);
        reactionObj.put("emoji", emoji);
        payload.put("reaction", reactionObj);

        return payload;
    }
}