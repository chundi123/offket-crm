package com.offket.crm.serviceimpl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.offket.crm.dto.lead.AiLeadScoreDto;
import com.offket.crm.model.AiLeadScore;
import com.offket.crm.model.Lead;
import com.offket.crm.model.LeadSource;
import com.offket.crm.model.LeadStatus;
import com.offket.crm.repository.AiLeadScoreRepository;
import com.offket.crm.service.AiLeadScoringService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

@Service
public class AiLeadScoringServiceImpl implements AiLeadScoringService {

    private static final String MODEL_VERSION = "v1.0";
    
    private final AiLeadScoreRepository aiLeadScoreRepository;
    private final ObjectMapper objectMapper;
    
    public AiLeadScoringServiceImpl(AiLeadScoreRepository aiLeadScoreRepository, ObjectMapper objectMapper) {
        this.aiLeadScoreRepository = aiLeadScoreRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public AiLeadScoreDto scoreLead(Lead lead) {
        // Calculate lead score based on various factors
        BigDecimal score = calculateLeadScore(lead);
        BigDecimal confidence = calculateConfidence(lead);
        
        // Determine scoring factors
        Map<String, Object> factors = determineScoringFactors(lead);
        
        String factorsJson = "{}";
        try {
            factorsJson = objectMapper.writeValueAsString(factors);
        } catch (Exception e) {
            // Ignore serialization errors
        }
        
        return AiLeadScoreDto.builder()
                .leadId(lead.getId())
                .score(score)
                .confidence(confidence)
                .factors(factorsJson)
                .modelVersion(MODEL_VERSION)
                .build();
    }

    @Override
    public void updateLeadScore(Lead lead) {
        AiLeadScoreDto scoreDto = scoreLead(lead);
        
        AiLeadScore aiLeadScore = aiLeadScoreRepository.findByLead(lead)
                .orElse(new AiLeadScore());
        
        aiLeadScore.setLead(lead);
        aiLeadScore.setScore(scoreDto.getScore());
        aiLeadScore.setConfidence(scoreDto.getConfidence());
        aiLeadScore.setFactors(scoreDto.getFactors());
        aiLeadScore.setModelVersion(scoreDto.getModelVersion());
        
        aiLeadScoreRepository.save(aiLeadScore);
        
        // Update the lead with the new score
        lead.setAiLeadScore(aiLeadScore);
    }
    
    private BigDecimal calculateLeadScore(Lead lead) {
        // Fixed weight map to avoid inflating scores when factors are missing
        BigDecimal sourceWeight = BigDecimal.valueOf(0.20);
        BigDecimal statusWeight = BigDecimal.valueOf(0.25);
        BigDecimal ageWeight = BigDecimal.valueOf(0.15);
        BigDecimal amountWeight = BigDecimal.valueOf(0.15);
        BigDecimal assignmentWeight = BigDecimal.valueOf(0.10);
        BigDecimal totalWeight = sourceWeight.add(statusWeight).add(ageWeight).add(amountWeight).add(assignmentWeight); // 0.85

        BigDecimal weightedSum = BigDecimal.ZERO;

        // Factor 1: Lead source
        BigDecimal sourceScore = lead.getSource() != null ? getSourceScore(lead.getSource()) : BigDecimal.ZERO;
        weightedSum = weightedSum.add(sourceScore.multiply(sourceWeight));

        // Factor 2: Lead status
        BigDecimal statusScore = lead.getStatus() != null ? getStatusScore(lead.getStatus()) : BigDecimal.ZERO;
        weightedSum = weightedSum.add(statusScore.multiply(statusWeight));

        // Factor 3: Days since creation
        BigDecimal ageScore = lead.getCreatedAt() != null ? getAgeScore(lead.getCreatedAt()) : BigDecimal.ZERO;
        weightedSum = weightedSum.add(ageScore.multiply(ageWeight));

        // Factor 4: Amount estimate
        BigDecimal amountScore = lead.getAmountEstimate() != null ? getAmountScore(lead.getAmountEstimate()) : BigDecimal.ZERO;
        weightedSum = weightedSum.add(amountScore.multiply(amountWeight));

        // Factor 5: Assigned user
        BigDecimal assignmentScore = lead.getAssignedTo() != null ? getAssignmentScore() : BigDecimal.ZERO;
        weightedSum = weightedSum.add(assignmentScore.multiply(assignmentWeight));

        if (totalWeight.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal score = weightedSum.divide(totalWeight, 2, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
            if (score.compareTo(BigDecimal.ZERO) < 0) {
                return BigDecimal.ZERO;
            }
            if (score.compareTo(BigDecimal.valueOf(100)) > 0) {
                return BigDecimal.valueOf(100);
            }
            return score;
        }

        return BigDecimal.ZERO;
    }
    
    private BigDecimal calculateConfidence(Lead lead) {
        int availableFactors = 0;
        int totalFactors = 5; // source, status, createdAt, amount, assignment
        
        if (lead.getSource() != null) availableFactors++;
        if (lead.getStatus() != null) availableFactors++;
        if (lead.getCreatedAt() != null) availableFactors++;
        if (lead.getAmountEstimate() != null) availableFactors++;
        if (lead.getAssignedTo() != null) availableFactors++;

        if (availableFactors == 0) {
            return BigDecimal.ZERO;
        }
        
        return BigDecimal.valueOf((double) availableFactors / totalFactors * 100)
                .setScale(2, RoundingMode.HALF_UP);
    }
    
    private Map<String, Object> determineScoringFactors(Lead lead) {
        Map<String, Object> factors = new HashMap<>();
        
        if (lead.getSource() != null) {
            factors.put("source", Map.of(
                "value", lead.getSource().name(),
                "score", getSourceScore(lead.getSource())
            ));
        }
        
        if (lead.getStatus() != null) {
            factors.put("status", Map.of(
                "value", lead.getStatus().name(),
                "score", getStatusScore(lead.getStatus())
            ));
        }
        
        if (lead.getCreatedAt() != null) {
            long daysOld = ChronoUnit.DAYS.between(lead.getCreatedAt().toLocalDate(), java.time.LocalDate.now());
            factors.put("age", Map.of(
                "value", daysOld + " days",
                "score", getAgeScore(lead.getCreatedAt())
            ));
        }
        
        if (lead.getAmountEstimate() != null) {
            factors.put("amount", Map.of(
                "value", lead.getAmountEstimate(),
                "score", getAmountScore(lead.getAmountEstimate())
            ));
        }
        
        if (lead.getAssignedTo() != null) {
            factors.put("assignment", Map.of(
                "value", "Assigned",
                "score", getAssignmentScore()
            ));
        }
        
        return factors;
    }
    
    private BigDecimal getSourceScore(LeadSource source) {
        switch (source) {
            case REFERRAL: return BigDecimal.valueOf(0.9);
            case EVENT: return BigDecimal.valueOf(0.8);
            case SOCIAL_MEDIA: return BigDecimal.valueOf(0.7);
            case EMAIL_CAMPAIGN: return BigDecimal.valueOf(0.6);
            case WEBSITE: return BigDecimal.valueOf(0.3);
            case PHONE_INBOUND: return BigDecimal.valueOf(0.7);
            case PHONE_OUTBOUND: return BigDecimal.valueOf(0.4);
            case CHAT: return BigDecimal.valueOf(0.6);
            default: return BigDecimal.valueOf(0.5);
        }
    }
    
    private BigDecimal getStatusScore(LeadStatus status) {
        switch (status) {
            case CONVERTED: return BigDecimal.valueOf(1.0);
            case NEGOTIATION: return BigDecimal.valueOf(0.9);
            case QUALIFIED: return BigDecimal.valueOf(0.8);
            case CONTACTED: return BigDecimal.valueOf(0.6);
            case NEW: return BigDecimal.valueOf(0.4);
            case LOST: return BigDecimal.valueOf(0.1);
            default: return BigDecimal.valueOf(0.5);
        }
    }
    
    private BigDecimal getAgeScore(java.time.LocalDateTime createdAt) {
        long daysOld = ChronoUnit.DAYS.between(createdAt.toLocalDate(), java.time.LocalDate.now());
        
        // More recent leads get higher scores (last 30 days)
        if (daysOld <= 7) {
            return BigDecimal.valueOf(1.0); // Very recent
        } else if (daysOld <= 14) {
            return BigDecimal.valueOf(0.8); // Recent
        } else if (daysOld <= 30) {
            return BigDecimal.valueOf(0.6); // Moderately recent
        } else if (daysOld <= 90) {
            return BigDecimal.valueOf(0.4); // Older
        } else {
            return BigDecimal.valueOf(0.2); // Very old
        }
    }
    
    private BigDecimal getAmountScore(BigDecimal amount) {
        // Higher amounts get higher scores
        if (amount.compareTo(BigDecimal.valueOf(100000)) >= 0) {
            return BigDecimal.valueOf(1.0); // High value
        } else if (amount.compareTo(BigDecimal.valueOf(50000)) >= 0) {
            return BigDecimal.valueOf(0.8); // Medium-high value
        } else if (amount.compareTo(BigDecimal.valueOf(10000)) >= 0) {
            return BigDecimal.valueOf(0.6); // Medium value
        } else if (amount.compareTo(BigDecimal.valueOf(1000)) >= 0) {
            return BigDecimal.valueOf(0.4); // Low-medium value
        } else {
            return BigDecimal.valueOf(0.2); // Low value
        }
    }
    
    private BigDecimal getAssignmentScore() {
        // Assigned leads get higher scores
        return BigDecimal.valueOf(1.0);
    }
    
    // Engagement scoring removed for now; add back when real engagement signals exist
}