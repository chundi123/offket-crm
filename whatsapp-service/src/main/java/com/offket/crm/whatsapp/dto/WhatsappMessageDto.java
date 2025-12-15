package com.offket.crm.whatsapp.dto;

import lombok.Data;

@Data
public class WhatsappMessageDto {
    private Long id;
    private Long accountId;
    private Long chatSessionId;
    private String messageId;
    private String messageType;
    private String direction;
    private String fromPhoneNumber;
    private String toPhoneNumber;
    private Boolean fromMe;
    private String status;
    private String content;
    private String mediaUrl;
    private String mediaMimeType;
    private String mediaSha256;
    private String mediaEncryptionKey;
    private String mediaFilename;
    private String errorCode;
    private String errorMessage;
    private String timestamp;
    private java.time.LocalDateTime sentAt;
    private java.time.LocalDateTime deliveredAt;
    private java.time.LocalDateTime readAt;
}