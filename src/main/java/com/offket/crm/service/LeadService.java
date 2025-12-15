package com.offket.crm.service;

import com.offket.crm.dto.PageResponse;
import com.offket.crm.dto.lead.AiLeadScoreDto;
import com.offket.crm.dto.lead.LeadRequest;
import com.offket.crm.dto.lead.LeadResponse;
import com.offket.crm.dto.deal.DealResponse;
import com.offket.crm.model.LeadStatus;
import org.springframework.data.domain.Pageable;

public interface LeadService {
    PageResponse<LeadResponse> listLeads(Pageable pageable);
    LeadResponse getLead(Long id);
    LeadResponse createLead(LeadRequest leadRequest);
    LeadResponse updateLead(Long id, LeadRequest leadRequest);
    void deleteLead(Long id);
    LeadResponse assignLeadToUser(Long leadId, Long userId);
    LeadResponse updateLeadStatus(Long leadId, LeadStatus status);
    DealResponse convertLeadToDeal(Long leadId, String performedBy);
    LeadResponse createLeadFromWebForm(com.offket.crm.dto.WebFormRequest request);
    
    // AI Lead Scoring
    AiLeadScoreDto getLeadScore(Long leadId);
    void recalculateAllLeadScores();
}