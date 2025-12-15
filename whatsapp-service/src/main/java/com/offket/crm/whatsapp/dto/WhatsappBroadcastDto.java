package com.offket.crm.whatsapp.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class WhatsappBroadcastDto {
    private Long id;
    private Long accountId;
    private String name;
    private String messageContent;
    private String recipientFilters;
    private Integer totalRecipients;
    private Integer sentCount;
    private Integer deliveredCount;
    private Integer readCount;
    private Integer failedCount;
    private String status;
    private LocalDateTime scheduledTime;
    private LocalDateTime completedTime;
    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}