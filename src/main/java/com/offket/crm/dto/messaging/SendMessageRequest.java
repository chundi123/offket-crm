package com.offket.crm.dto.messaging;

import com.offket.crm.model.MessageChannel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SendMessageRequest {
    private MessageChannel channel; // WHATSAPP, EMAIL, SMS
    private String recipientEmail;
    private String recipientPhone;
    private String recipientName;
    private Long recipientId; // Lead/Contact/User ID
    private String recipientType; // LEAD, CONTACT, USER
    private String messageContent;
    private String subject; // For email
    private Long templateId; // Optional template
    private String templateName; // WhatsApp template name
    private String languageCode; // WhatsApp template language code (e.g., "en_US")
    private Map<String, String> templateVariables; // For template rendering
    private Map<String, Object> metadata; // Additional data
}

