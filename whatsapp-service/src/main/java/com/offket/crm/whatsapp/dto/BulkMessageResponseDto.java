package com.offket.crm.whatsapp.dto;

import com.offket.crm.whatsapp.model.WhatsappBulkMessage;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BulkMessageResponseDto {
    private Long id;
    private String campaignId;
    private String campaignName;
    private String templateName;
    private String templateLanguage;
    private Integer totalRecipients;
    private Integer sentCount;
    private Integer deliveredCount;
    private Integer readCount;
    private Integer failedCount;
    private WhatsappBulkMessage.BulkMessageStatus status;
    private LocalDateTime scheduledAt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private String errorMessage;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

