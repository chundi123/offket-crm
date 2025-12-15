package com.offket.aiservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SentimentAnalysisRequest {
    private Long ticketId;
    private Long commentId;
    private String text;
    private Boolean includeSummary;
}

