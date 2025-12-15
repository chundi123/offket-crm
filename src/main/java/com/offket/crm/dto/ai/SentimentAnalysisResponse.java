package com.offket.crm.dto.ai;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SentimentAnalysisResponse {
    private Long ticketId;
    private String sentimentLabel;
    private double sentimentScore;
    private String confidenceLevel;
}