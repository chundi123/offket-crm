package com.offket.aiservice.service;

import com.offket.aiservice.dto.SentimentAnalysisRequest;
import com.offket.aiservice.dto.SentimentAnalysisResponse;

public interface SentimentAnalysisService {
    SentimentAnalysisResponse analyzeSentiment(SentimentAnalysisRequest request);
    SentimentAnalysisResponse getSentimentAnalysis(Long ticketId);
}

