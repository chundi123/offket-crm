package com.offket.crm.dto.deal;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import com.offket.crm.dto.user.UserSummaryDto;
import com.offket.crm.dto.lead.LeadResponse;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DealResponse {
    private Long id;
    private String title;
    private BigDecimal amount;
    private String stage;
    private DealPipelineStageDto pipelineStage;
    private UserSummaryDto owner;
    private LeadResponse lead;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public static DealResponse from(com.offket.crm.model.Deal deal) {
        DealResponse response = new DealResponse();
        response.setId(deal.getId());
        response.setTitle(deal.getTitle());
        response.setAmount(deal.getAmount());
        response.setStage(deal.getStage() != null ? deal.getStage().name() : null);
        response.setCreatedAt(deal.getCreatedAt());
        response.setUpdatedAt(deal.getUpdatedAt());
        
        if (deal.getPipelineStage() != null) {
            DealPipelineStageDto pipelineStage = new DealPipelineStageDto();
            pipelineStage.setId(deal.getPipelineStage().getId());
            pipelineStage.setName(deal.getPipelineStage().getName());
            pipelineStage.setDescription(deal.getPipelineStage().getDescription());
            pipelineStage.setOrderIndex(deal.getPipelineStage().getOrderIndex());
            pipelineStage.setWinProbability(deal.getPipelineStage().getWinProbability());
            pipelineStage.setIsActive(deal.getPipelineStage().getIsActive());
            response.setPipelineStage(pipelineStage);
        }
        
        try {
            if (deal.getOwner() != null) {
                UserSummaryDto owner = new UserSummaryDto();
                owner.setId(deal.getOwner().getId());
                owner.setUsername(deal.getOwner().getUsername());
                owner.setEmail(deal.getOwner().getEmail());
                owner.setActive(deal.getOwner().isActive());
                response.setOwner(owner);
            }
        } catch (org.hibernate.LazyInitializationException e) {
            org.slf4j.LoggerFactory.getLogger(DealResponse.class)
                .warn("Lazy loading exception for deal owner: {}", e.getMessage());
            // Owner not loaded, skip it
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(DealResponse.class)
                .warn("Error loading deal owner: {}", e.getMessage());
        }
        
        try {
            if (deal.getLead() != null) {
                LeadResponse lead = new LeadResponse();
                lead.setId(deal.getLead().getId());
                lead.setTitle(deal.getLead().getTitle());
                response.setLead(lead);
            }
        } catch (org.hibernate.LazyInitializationException e) {
            org.slf4j.LoggerFactory.getLogger(DealResponse.class)
                .warn("Lazy loading exception for deal lead: {}", e.getMessage());
            // Lead not loaded, skip it
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(DealResponse.class)
                .warn("Error loading deal lead: {}", e.getMessage());
        }
        
        return response;
    }
}