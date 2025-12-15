package com.offket.crm.service;

import com.offket.crm.dto.PageResponse;
import com.offket.crm.dto.deal.AiDealProbabilityDto;
import com.offket.crm.dto.deal.DealRequest;
import com.offket.crm.dto.deal.DealResponse;
import com.offket.crm.model.Deal;
import com.offket.crm.model.DealPipelineStage;
import com.offket.crm.model.DealStage;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface DealService {
    PageResponse<DealResponse> listDeals(Pageable pageable);
    DealResponse getDeal(Long id);
    DealResponse createDeal(DealRequest dealRequest);
    DealResponse updateDeal(Long id, DealRequest dealRequest);
    void deleteDeal(Long id);
    DealResponse updateDealStage(Long id, DealStage stage);
    DealResponse updateDealPipelineStage(Long id, Long pipelineStageId);
    DealResponse assignDealToUser(Long dealId, Long userId);
    
    // Deal Pipeline Stages
    List<DealPipelineStage> getAllPipelineStages();
    List<DealPipelineStage> getActivePipelineStages();
    DealPipelineStage getPipelineStageById(Long id);
    DealPipelineStage createPipelineStage(DealPipelineStage pipelineStage);
    DealPipelineStage updatePipelineStage(Long id, DealPipelineStage pipelineStage);
    void deletePipelineStage(Long id);
    
    // Revenue Tracking
    BigDecimal getTotalRevenue();
    BigDecimal getRevenueByPeriod(LocalDate startDate, LocalDate endDate);
    Map<String, BigDecimal> getRevenueByStage();
    Map<String, BigDecimal> getRevenueByOwner();
    Map<LocalDate, BigDecimal> getRevenueForecast(int months);
    
    // AI Deal Probability
    AiDealProbabilityDto getDealProbability(Long dealId);
    void recalculateAllDealProbabilities();
    AiDealProbabilityDto calculateDealProbability(Deal deal);
    
    // Deal Stage Automation
    void automateDealStage(Deal deal);
    void processDealStageTransitions();
}