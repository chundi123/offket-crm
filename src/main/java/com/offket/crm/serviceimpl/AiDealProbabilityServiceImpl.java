package com.offket.crm.serviceimpl;

import com.offket.crm.dto.deal.AiDealProbabilityDto;
import com.offket.crm.model.AiDealProbability;
import com.offket.crm.model.Deal;
import com.offket.crm.model.DealStage;
import com.offket.crm.repository.AiDealProbabilityRepository;
import com.offket.crm.service.AiDealProbabilityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

@Service
public class AiDealProbabilityServiceImpl implements AiDealProbabilityService {

    private static final String MODEL_VERSION = "v1.2";
    
    @Autowired
    private AiDealProbabilityRepository aiDealProbabilityRepository;

    @Override
    public AiDealProbabilityDto calculateDealProbability(Deal deal) {
        // Calculate deal probability based on various factors
        BigDecimal probability = calculateDealProbabilityScore(deal);
        BigDecimal confidence = calculateConfidence(deal);
        
        // Determine scoring factors
        Map<String, Object> factors = determineScoringFactors(deal);
        
        String factorsJson = "{}";
        try {
            factorsJson = new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(factors);
        } catch (Exception e) {
            // Ignore serialization errors
        }
        
        AiDealProbabilityDto dto = new AiDealProbabilityDto();
        dto.setDealId(deal.getId());
        dto.setProbability(probability);
        dto.setConfidence(confidence);
        dto.setFactors(factorsJson);
        dto.setModelVersion(MODEL_VERSION);
        
        return dto;
    }
    
    private BigDecimal calculateDealProbabilityScore(Deal deal) {
        BigDecimal score = BigDecimal.ZERO;
        int factorCount = 0;
        
        // Factor 1: Deal stage (weight: 30%)
        if (deal.getStage() != null) {
            BigDecimal stageScore = getStageScore(deal.getStage());
            score = score.add(stageScore.multiply(BigDecimal.valueOf(0.30)));
            factorCount++;
        }
        
        // Factor 2: Deal amount (weight: 20%)
        if (deal.getAmount() != null) {
            BigDecimal amountScore = getAmountScore(deal.getAmount());
            score = score.add(amountScore.multiply(BigDecimal.valueOf(0.20)));
            factorCount++;
        }
        
        // Factor 3: Pipeline stage (weight: 20%)
        if (deal.getPipelineStage() != null && deal.getPipelineStage().getWinProbability() != null) {
            BigDecimal pipelineScore = deal.getPipelineStage().getWinProbability().divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            score = score.add(pipelineScore.multiply(BigDecimal.valueOf(0.20)));
            factorCount++;
        }
        
        // Factor 4: Days in current stage (weight: 15%)
        if (deal.getCreatedAt() != null) {
            BigDecimal ageScore = getAgeScore(deal.getCreatedAt());
            score = score.add(ageScore.multiply(BigDecimal.valueOf(0.15)));
            factorCount++;
        }
        
        // Factor 5: Owner experience (weight: 15%)
        // This is a placeholder - in a real implementation, you'd check the owner's history
        BigDecimal ownerScore = BigDecimal.valueOf(0.7);
        score = score.add(ownerScore.multiply(BigDecimal.valueOf(0.15)));
        factorCount++;
        
        // Normalize score if we have factors
        if (factorCount > 0) {
            score = score.divide(BigDecimal.valueOf(factorCount), 2, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
        }
        
        // Ensure score is between 0 and 100
        if (score.compareTo(BigDecimal.ZERO) < 0) {
            score = BigDecimal.ZERO;
        }
        if (score.compareTo(BigDecimal.valueOf(100)) > 0) {
            score = BigDecimal.valueOf(100);
        }
        
        return score;
    }
    
    private BigDecimal calculateConfidence(Deal deal) {
        int availableFactors = 0;
        int totalFactors = 5; // Total possible factors
        
        if (deal.getStage() != null) availableFactors++;
        if (deal.getAmount() != null) availableFactors++;
        if (deal.getPipelineStage() != null && deal.getPipelineStage().getWinProbability() != null) availableFactors++;
        if (deal.getCreatedAt() != null) availableFactors++;
        // Owner experience is always available in this implementation
        availableFactors++;
        
        return BigDecimal.valueOf((double) availableFactors / totalFactors * 100)
                .setScale(2, RoundingMode.HALF_UP);
    }
    
    private Map<String, Object> determineScoringFactors(Deal deal) {
        Map<String, Object> factors = new HashMap<>();
        
        if (deal.getStage() != null) {
            factors.put("stage", Map.of(
                "value", deal.getStage().name(),
                "score", getStageScore(deal.getStage())
            ));
        }
        
        if (deal.getAmount() != null) {
            factors.put("amount", Map.of(
                "value", deal.getAmount(),
                "score", getAmountScore(deal.getAmount())
            ));
        }
        
        if (deal.getPipelineStage() != null && deal.getPipelineStage().getWinProbability() != null) {
            factors.put("pipelineStage", Map.of(
                "value", deal.getPipelineStage().getName(),
                "score", deal.getPipelineStage().getWinProbability().divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
            ));
        }
        
        if (deal.getCreatedAt() != null) {
            long daysOld = ChronoUnit.DAYS.between(deal.getCreatedAt().toLocalDate(), java.time.LocalDate.now());
            factors.put("age", Map.of(
                "value", daysOld + " days",
                "score", getAgeScore(deal.getCreatedAt())
            ));
        }
        
        // Owner experience factor
        factors.put("ownerExperience", Map.of(
            "value", "Medium",
            "score", 0.7
        ));
        
        return factors;
    }
    
    private BigDecimal getStageScore(DealStage stage) {
        switch (stage) {
            case CLOSED_WON: return BigDecimal.valueOf(1.0);
            case CLOSED_LOST: return BigDecimal.valueOf(0.0);
            case NEGOTIATION: return BigDecimal.valueOf(0.8);
            case PROPOSAL: return BigDecimal.valueOf(0.7);
            case VALUE_PROPOSITION: return BigDecimal.valueOf(0.6);
            case NEEDS_ANALYSIS: return BigDecimal.valueOf(0.5);
            case QUALIFICATION: return BigDecimal.valueOf(0.4);
            case PROSPECTING: return BigDecimal.valueOf(0.3);
            default: return BigDecimal.valueOf(0.5);
        }
    }
    
    private BigDecimal getAmountScore(BigDecimal amount) {
        // Higher amounts generally correlate with higher probability (more effort invested)
        if (amount.compareTo(BigDecimal.valueOf(100000)) >= 0) {
            return BigDecimal.valueOf(0.9); // High value
        } else if (amount.compareTo(BigDecimal.valueOf(50000)) >= 0) {
            return BigDecimal.valueOf(0.8); // Medium-high value
        } else if (amount.compareTo(BigDecimal.valueOf(10000)) >= 0) {
            return BigDecimal.valueOf(0.7); // Medium value
        } else if (amount.compareTo(BigDecimal.valueOf(1000)) >= 0) {
            return BigDecimal.valueOf(0.6); // Low-medium value
        } else {
            return BigDecimal.valueOf(0.5); // Low value
        }
    }
    
    private BigDecimal getAgeScore(java.time.LocalDateTime createdAt) {
        long daysOld = ChronoUnit.DAYS.between(createdAt.toLocalDate(), java.time.LocalDate.now());
        
        // Deals that have been in progress longer may be more likely to close
        if (daysOld <= 7) {
            return BigDecimal.valueOf(0.5); // New deal
        } else if (daysOld <= 30) {
            return BigDecimal.valueOf(0.7); // Established deal
        } else if (daysOld <= 90) {
            return BigDecimal.valueOf(0.8); // Mature deal
        } else {
            return BigDecimal.valueOf(0.9); // Long-standing deal
        }
    }

    @Override
    public void updateDealProbability(Deal deal) {
        AiDealProbabilityDto probabilityDto = calculateDealProbability(deal);
        
        AiDealProbability aiDealProbability = getOrCreateAiDealProbability(deal);
        aiDealProbability.setProbability(probabilityDto.getProbability());
        aiDealProbability.setConfidence(probabilityDto.getConfidence());
        aiDealProbability.setFactors(probabilityDto.getFactors());
        aiDealProbability.setModelVersion(probabilityDto.getModelVersion());
        
        aiDealProbabilityRepository.save(aiDealProbability);
    }

    @Override
    public AiDealProbability getOrCreateAiDealProbability(Deal deal) {
        return aiDealProbabilityRepository.findByDeal(deal)
                .orElseGet(() -> {
                    AiDealProbability newProbability = new AiDealProbability();
                    newProbability.setDeal(deal);
                    return newProbability;
                });
    }

    @Override
    public void deleteByDeal(Deal deal) {
        aiDealProbabilityRepository.deleteByDeal(deal);
    }
}