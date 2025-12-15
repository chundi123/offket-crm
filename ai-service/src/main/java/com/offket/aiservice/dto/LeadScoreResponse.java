package com.offket.aiservice.dto;

import com.offket.aiservice.model.ScoreLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeadScoreResponse {
    private Long id;
    private Long leadId;
    private Double score;
    private ScoreLevel scoreLevel;
    private String reasoning;
    private Object factors;
    private String modelVersion;
    private Double confidenceScore;
    private Instant lastUpdated;
    private Instant createdAt;
}

