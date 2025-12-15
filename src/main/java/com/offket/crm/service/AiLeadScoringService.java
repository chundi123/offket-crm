package com.offket.crm.service;

import com.offket.crm.dto.lead.AiLeadScoreDto;
import com.offket.crm.model.Lead;

public interface AiLeadScoringService {
    AiLeadScoreDto scoreLead(Lead lead);
    void updateLeadScore(Lead lead);
}