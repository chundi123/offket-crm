package com.offket.crm.whatsapp.dto;

import lombok.Data;

import java.util.List;

@Data
public class AiSmartReplyResponseDto {
    private String messageId;
    private List<String> suggestedReplies;
    private String suggestedCategory;
    private Double leadQualificationScore;
    private String sentiment;
    private String chatSummary;
}