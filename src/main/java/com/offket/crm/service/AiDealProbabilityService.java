package com.offket.crm.service;

import com.offket.crm.dto.deal.AiDealProbabilityDto;
import com.offket.crm.model.AiDealProbability;
import com.offket.crm.model.Deal;

public interface AiDealProbabilityService {
    AiDealProbabilityDto calculateDealProbability(Deal deal);
    void updateDealProbability(Deal deal);
    AiDealProbability getOrCreateAiDealProbability(Deal deal);
    void deleteByDeal(Deal deal);
}