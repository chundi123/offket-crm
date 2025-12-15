package com.offket.aiservice.dto;

import com.offket.aiservice.model.FraudRiskLevel;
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
public class FraudDetectionResponse {
    private Long id;
    private String entityType;
    private Long entityId;
    private Double riskScore;
    private FraudRiskLevel riskLevel;
    private String reasoning;
    private List<String> detectedPatterns;
    private Object riskFactors;
    private String modelVersion;
    private Double confidenceScore;
    private Boolean isFlagged;
    private Instant flaggedAt;
    private String reviewStatus;
    private Instant createdAt;
}

