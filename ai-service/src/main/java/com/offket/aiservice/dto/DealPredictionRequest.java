package com.offket.aiservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DealPredictionRequest {
    private Long dealId;
    private Boolean includeRecommendations;
    private Boolean forceRecalculate;
}

