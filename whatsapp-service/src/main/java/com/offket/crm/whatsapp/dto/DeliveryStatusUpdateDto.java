package com.offket.crm.whatsapp.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DeliveryStatusUpdateDto {
    private String messageId;
    private String status; // sent, delivered, read, failed, rejected
    private LocalDateTime timestamp;
    private LocalDateTime deliveredAt;
    private LocalDateTime readAt;
    private String errorCode;
    private String errorMessage;
    private String recipientPhone;
    private String pricingModel;
    private String pricingCategory;
    private String conversationId;
    private String conversationOriginType;
}

