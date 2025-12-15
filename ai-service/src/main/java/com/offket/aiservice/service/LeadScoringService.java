package com.offket.aiservice.service;

import com.offket.aiservice.dto.LeadScoreRequest;
import com.offket.aiservice.dto.LeadScoreResponse;

public interface LeadScoringService {
    LeadScoreResponse scoreLead(LeadScoreRequest request);
    LeadScoreResponse getLeadScore(Long leadId);
    void recalculateAllScores();
}

