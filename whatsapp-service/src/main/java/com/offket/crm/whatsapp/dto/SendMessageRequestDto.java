package com.offket.crm.whatsapp.dto;

import lombok.Data;

@Data
public class SendMessageRequestDto {
    private Long accountId;
    private String recipientPhoneNumber; // Recipient's phone number
    private String messageType; // TEXT, TEMPLATE, IMAGE, DOCUMENT, etc.
    private String content; // Text content for text messages
    private String templateName; // Template name for template messages
    private String language; // Language for template messages
    private Object templateParameters; // Parameters for template messages
    private String mediaUrl; // URL for media files
    private String mediaCaption; // Caption for media files
    private String mediaFilename; // Filename for media files
    private Long sessionId; // Existing session ID (optional)
    private String entityType; // Entity type to link (LEAD, CONTACT, DEAL, TICKET)
    private Long entityId; // Entity ID to link
}