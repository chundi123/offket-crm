package com.offket.aiservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DealPredictionResponse {
    private Long id;
    private Long dealId;
    private Double winProbability;
    private Instant predictedCloseDate;
    private BigDecimal predictedAmount;
    private String reasoning;
    private Object factors;
    private String modelVersion;
    private Double confidenceScore;
    private String riskFactors;
    private String recommendations;
    private Instant createdAt;
    private Instant updatedAt;
}

