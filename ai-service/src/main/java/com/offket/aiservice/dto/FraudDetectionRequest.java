package com.offket.aiservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FraudDetectionRequest {
    private String entityType; // LEAD, DEAL, CONTACT, TRANSACTION
    private Long entityId;
    private Map<String, Object> additionalData;
    private Boolean forceRecalculate;
}

