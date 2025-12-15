package com.offket.aiservice.service;

import com.offket.aiservice.dto.FraudDetectionRequest;
import com.offket.aiservice.dto.FraudDetectionResponse;

import java.util.List;

public interface FraudDetectionService {
    FraudDetectionResponse detectFraud(FraudDetectionRequest request);
    FraudDetectionResponse getFraudDetection(String entityType, Long entityId);
    List<FraudDetectionResponse> getHighRiskFrauds();
    FraudDetectionResponse reviewFraud(Long id, String reviewStatus, Long reviewedBy);
}

