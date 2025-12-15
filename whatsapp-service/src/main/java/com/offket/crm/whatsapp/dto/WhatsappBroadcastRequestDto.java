package com.offket.crm.whatsapp.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class WhatsappBroadcastRequestDto {
    private Long accountId;
    private String name;
    private String messageContent;
    private String recipientFilters;
    private List<String> recipientPhones;
    private String status;
    private LocalDateTime scheduledTime;
    private Long createdBy;
}