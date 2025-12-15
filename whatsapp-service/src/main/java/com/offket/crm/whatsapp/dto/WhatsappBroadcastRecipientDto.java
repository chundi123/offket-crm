package com.offket.crm.whatsapp.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class WhatsappBroadcastRecipientDto {
    private Long id;
    private Long broadcastId;
    private String recipientWaId;
    private String recipientPhone;
    private String recipientName;
    private String entityType;
    private Long entityId;
    private String messageId;
    private String status;
    private String failureReason;
    private LocalDateTime sentAt;
    private LocalDateTime deliveredAt;
    private LocalDateTime readAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}