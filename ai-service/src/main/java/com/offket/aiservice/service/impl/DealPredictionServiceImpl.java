package com.offket.aiservice.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.offket.aiservice.dto.DealPredictionRequest;
import com.offket.aiservice.dto.DealPredictionResponse;
import com.offket.aiservice.model.DealPrediction;
import com.offket.aiservice.repository.DealPredictionRepository;
import com.offket.aiservice.service.AiClientService;
import com.offket.aiservice.service.DealPredictionService;
import com.offket.aiservice.service.ExternalServiceClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class DealPredictionServiceImpl implements DealPredictionService {

    private final DealPredictionRepository dealPredictionRepository;
    private final ExternalServiceClient externalServiceClient;
    private final AiClientService aiClientService;
    private final ObjectMapper objectMapper;

    @Value("${ai.deal-prediction.model-version:v1}")
    private String modelVersion;

    @Override
    @Transactional
    public DealPredictionResponse predictDeal(DealPredictionRequest request) {
        log.info("Predicting deal: {}", request.getDealId());

        DealPrediction existing = dealPredictionRepository.findByDealId(request.getDealId())
                .orElse(null);

        if (existing != null && !Boolean.TRUE.equals(request.getForceRecalculate())) {
            return mapToResponse(existing);
        }

        // Fetch deal data
        Map<String, Object> dealData = externalServiceClient.fetchDeal(request.getDealId())
                .block();

        if (dealData == null || dealData.isEmpty()) {
            throw new RuntimeException("Deal not found: " + request.getDealId());
        }

        // Build context
        String context = buildDealContext(dealData);

        // Predict win probability using AI
        String predictionPrompt = String.format(
                "Based on this deal information, predict the probability of winning (0-1): %s",
                context.substring(0, Math.min(500, context.length()))
        );
        
        // Mock probability calculation
        Double winProbability = calculateWinProbability(dealData);

        // Predict close date
        Instant predictedCloseDate = predictCloseDate(dealData);

        // Predict amount
        BigDecimal predictedAmount = predictAmount(dealData);

        // Generate reasoning
        String reasoning = aiClientService.generateText(
                "Explain why this deal has " + (winProbability * 100) + "% win probability. " + context,
                null, 0.7, 300
        );

        // Build factors
        Map<String, Object> factors = buildPredictionFactors(dealData, winProbability);

        // Calculate confidence
        Double confidenceScore = calculateConfidence(dealData);

        // Generate risk factors
        String riskFactors = identifyRiskFactors(dealData);

        // Generate recommendations
        String recommendations = null;
        if (Boolean.TRUE.equals(request.getIncludeRecommendations())) {
            recommendations = generateRecommendations(dealData, winProbability);
        }

        // Save prediction
        DealPrediction prediction;
        if (existing != null) {
            prediction = existing;
            prediction.setWinProbability(winProbability);
            prediction.setPredictedCloseDate(predictedCloseDate);
            prediction.setPredictedAmount(predictedAmount);
            prediction.setReasoning(reasoning);
            prediction.setConfidenceScore(confidenceScore);
            prediction.setRiskFactors(riskFactors);
            prediction.setRecommendations(recommendations);
        } else {
            prediction = DealPrediction.builder()
                    .dealId(request.getDealId())
                    .winProbability(winProbability)
                    .predictedCloseDate(predictedCloseDate)
                    .predictedAmount(predictedAmount)
                    .reasoning(reasoning)
                    .confidenceScore(confidenceScore)
                    .riskFactors(riskFactors)
                    .recommendations(recommendations)
                    .modelVersion(modelVersion)
                    .build();
        }

        try {
            prediction.setFactors(objectMapper.writeValueAsString(factors));
        } catch (Exception e) {
            log.error("Error serializing factors", e);
        }

        prediction = dealPredictionRepository.save(prediction);

        return mapToResponse(prediction);
    }

    @Override
    public DealPredictionResponse getDealPrediction(Long dealId) {
        DealPrediction prediction = dealPredictionRepository.findByDealId(dealId)
                .orElseThrow(() -> new RuntimeException("Deal prediction not found for deal: " + dealId));
        return mapToResponse(prediction);
    }

    private String buildDealContext(Map<String, Object> dealData) {
        StringBuilder context = new StringBuilder();
        context.append("Deal Information: ");
        if (dealData.get("title") != null) {
            context.append("Title: ").append(dealData.get("title")).append(". ");
        }
        if (dealData.get("stage") != null) {
            context.append("Stage: ").append(dealData.get("stage")).append(". ");
        }
        if (dealData.get("amount") != null) {
            context.append("Amount: ").append(dealData.get("amount")).append(". ");
        }
        if (dealData.get("status") != null) {
            context.append("Status: ").append(dealData.get("status")).append(". ");
        }
        return context.toString();
    }

    private Double calculateWinProbability(Map<String, Object> dealData) {
        // Mock probability calculation based on deal stage
        String stage = dealData.get("stage") != null ? dealData.get("stage").toString() : "";
        
        double baseProbability = 0.5;
        if (stage.contains("CLOSED_WON")) {
            baseProbability = 1.0;
        } else if (stage.contains("NEGOTIATION")) {
            baseProbability = 0.7;
        } else if (stage.contains("PROPOSAL")) {
            baseProbability = 0.6;
        } else if (stage.contains("QUALIFIED")) {
            baseProbability = 0.4;
        }
        
        return Math.max(0.0, Math.min(1.0, baseProbability));
    }

    private Instant predictCloseDate(Map<String, Object> dealData) {
        // Predict close date based on deal stage and created date
        Instant now = Instant.now();
        String stage = dealData.get("stage") != null ? dealData.get("stage").toString() : "";
        
        if (stage.contains("NEGOTIATION")) {
            return now.plus(7, ChronoUnit.DAYS);
        } else if (stage.contains("PROPOSAL")) {
            return now.plus(14, ChronoUnit.DAYS);
        } else {
            return now.plus(30, ChronoUnit.DAYS);
        }
    }

    private BigDecimal predictAmount(Map<String, Object> dealData) {
        // Use actual amount if available, otherwise predict
        Object amount = dealData.get("amount");
        if (amount != null) {
            if (amount instanceof Number) {
                return BigDecimal.valueOf(((Number) amount).doubleValue());
            }
        }
        return BigDecimal.valueOf(10000); // Default prediction
    }

    private Map<String, Object> buildPredictionFactors(Map<String, Object> dealData, Double winProbability) {
        Map<String, Object> factors = new HashMap<>();
        factors.put("stage", dealData.get("stage"));
        factors.put("amount", dealData.get("amount"));
        factors.put("winProbability", winProbability);
        return factors;
    }

    private Double calculateConfidence(Map<String, Object> dealData) {
        int completeness = 0;
        if (dealData.get("title") != null) completeness++;
        if (dealData.get("stage") != null) completeness++;
        if (dealData.get("amount") != null) completeness++;
        return completeness / 3.0;
    }

    private String identifyRiskFactors(Map<String, Object> dealData) {
        return "Risk factors identified: Deal stage, amount, and timeline considerations.";
    }

    private String generateRecommendations(Map<String, Object> dealData, Double winProbability) {
        if (winProbability < 0.5) {
            return "Recommendations: Focus on relationship building, address concerns, provide additional value.";
        } else {
            return "Recommendations: Maintain momentum, follow up regularly, prepare for closing.";
        }
    }

    private DealPredictionResponse mapToResponse(DealPrediction prediction) {
        Object factors = null;
        if (prediction.getFactors() != null) {
            try {
                factors = objectMapper.readValue(prediction.getFactors(), new TypeReference<Map<String, Object>>() {});
            } catch (Exception e) {
                log.error("Error parsing factors", e);
            }
        }

        return DealPredictionResponse.builder()
                .id(prediction.getId())
                .dealId(prediction.getDealId())
                .winProbability(prediction.getWinProbability())
                .predictedCloseDate(prediction.getPredictedCloseDate())
                .predictedAmount(prediction.getPredictedAmount())
                .reasoning(prediction.getReasoning())
                .factors(factors)
                .modelVersion(prediction.getModelVersion())
                .confidenceScore(prediction.getConfidenceScore())
                .riskFactors(prediction.getRiskFactors())
                .recommendations(prediction.getRecommendations())
                .createdAt(prediction.getCreatedAt())
                .updatedAt(prediction.getUpdatedAt())
                .build();
    }
}

