package com.offket.crm.whatsapp.dto;

import lombok.Data;

@Data
public class WhatsappChatSessionDto {
    private Long id;
    private Long accountId;
    private String waId;
    private String waPhone;
    private String profileName;
    private String entityType;
    private Long entityId;
    private java.time.LocalDateTime lastMessageAt;
    private Integer unreadCount;
    private Boolean archived;
}