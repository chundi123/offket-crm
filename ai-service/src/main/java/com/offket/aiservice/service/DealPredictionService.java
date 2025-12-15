package com.offket.aiservice.service;

import com.offket.aiservice.dto.DealPredictionRequest;
import com.offket.aiservice.dto.DealPredictionResponse;

public interface DealPredictionService {
    DealPredictionResponse predictDeal(DealPredictionRequest request);
    DealPredictionResponse getDealPrediction(Long dealId);
}

