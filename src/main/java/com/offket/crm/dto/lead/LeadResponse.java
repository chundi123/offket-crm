package com.offket.crm.dto.lead;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import com.offket.crm.dto.user.UserSummaryDto;
import com.offket.crm.dto.contact.ContactResponse;
import com.offket.crm.model.AiLeadScore;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeadResponse {
    private Long id;
    private String title;
    private String source;
    private BigDecimal amountEstimate;
    private String status;
    private ContactResponse contact;
    private UserSummaryDto assignedTo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // AI Scoring fields
    private BigDecimal aiScore;
    private BigDecimal aiConfidence;
    private String aiFactors;
    private String aiModelVersion;
    
    public static LeadResponse from(com.offket.crm.model.Lead lead) {
        LeadResponse response = new LeadResponse();
        response.setId(lead.getId());
        response.setTitle(lead.getTitle());
        response.setSource(lead.getSource() != null ? lead.getSource().name() : null);
        response.setAmountEstimate(lead.getAmountEstimate());
        response.setStatus(lead.getStatus() != null ? lead.getStatus().name() : null);
        response.setCreatedAt(lead.getCreatedAt());
        response.setUpdatedAt(lead.getUpdatedAt());
        
        try {
            if (lead.getAssignedTo() != null) {
                UserSummaryDto assignedTo = new UserSummaryDto();
                assignedTo.setId(lead.getAssignedTo().getId());
                assignedTo.setUsername(lead.getAssignedTo().getUsername());
                assignedTo.setEmail(lead.getAssignedTo().getEmail());
                response.setAssignedTo(assignedTo);
            }
        } catch (org.hibernate.LazyInitializationException e) {
            org.slf4j.LoggerFactory.getLogger(LeadResponse.class)
                .warn("Lazy loading exception for lead assignedTo: {}", e.getMessage());
            // AssignedTo not loaded, skip it
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(LeadResponse.class)
                .warn("Error loading lead assignedTo: {}", e.getMessage());
        }
        
        // Set AI scoring information if available
        try {
            if (lead.getAiLeadScore() != null) {
                AiLeadScore aiScore = lead.getAiLeadScore();
                response.setAiScore(aiScore.getScore());
                response.setAiConfidence(aiScore.getConfidence());
                response.setAiFactors(aiScore.getFactors());
                response.setAiModelVersion(aiScore.getModelVersion());
            }
        } catch (org.hibernate.LazyInitializationException e) {
            org.slf4j.LoggerFactory.getLogger(LeadResponse.class)
                .warn("Lazy loading exception for lead aiLeadScore: {}", e.getMessage());
            // AI score not loaded, skip it
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(LeadResponse.class)
                .warn("Error loading lead aiLeadScore: {}", e.getMessage());
        }
        
        return response;
    }
}