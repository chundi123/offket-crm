package com.offket.crm.whatsapp.dto;

import lombok.Data;

import java.util.List;

@Data
public class AiSmartReplyRequestDto {
    private String messageId;
    private String messageContent;
    private String senderPhoneNumber;
    private List<String> chatHistory;
    private String context; // e.g., "sales", "support", "billing"
}