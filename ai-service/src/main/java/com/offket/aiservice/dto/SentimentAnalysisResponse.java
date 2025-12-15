package com.offket.aiservice.dto;

import com.offket.aiservice.model.SentimentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SentimentAnalysisResponse {
    private Long id;
    private Long ticketId;
    private Long commentId;
    private String textAnalyzed;
    private SentimentType sentimentType;
    private Double sentimentScore;
    private Double positiveScore;
    private Double neutralScore;
    private Double negativeScore;
    private List<String> keywords;
    private String summary;
    private String modelVersion;
    private Double confidenceScore;
    private Instant createdAt;
}

