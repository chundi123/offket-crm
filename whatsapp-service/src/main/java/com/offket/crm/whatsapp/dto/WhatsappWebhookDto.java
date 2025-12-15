package com.offket.crm.whatsapp.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WhatsappWebhookDto {
    private Long id;
    private String payload;
    private LocalDateTime receivedAt;
}