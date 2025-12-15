package com.offket.aiservice.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.offket.aiservice.dto.LeadScoreRequest;
import com.offket.aiservice.dto.LeadScoreResponse;
import com.offket.aiservice.model.LeadScore;
import com.offket.aiservice.model.ScoreLevel;
import com.offket.aiservice.repository.LeadScoreRepository;
import com.offket.aiservice.service.AiClientService;
import com.offket.aiservice.service.ExternalServiceClient;
import com.offket.aiservice.service.LeadScoringService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class LeadScoringServiceImpl implements LeadScoringService {

    private final LeadScoreRepository leadScoreRepository;
    private final ExternalServiceClient externalServiceClient;
    private final AiClientService aiClientService;
    private final ObjectMapper objectMapper;

    @Value("${ai.lead-scoring.model-version:v1}")
    private String modelVersion;

    @Value("${ai.lead-scoring.high-score-threshold:75}")
    private Double highScoreThreshold;

    @Value("${ai.lead-scoring.medium-score-threshold:50}")
    private Double mediumScoreThreshold;

    @Override
    @Transactional
    public LeadScoreResponse scoreLead(LeadScoreRequest request) {
        log.info("Scoring lead: {}", request.getLeadId());

        // Check if score exists and should be recalculated
        LeadScore existingScore = leadScoreRepository.findByLeadId(request.getLeadId())
                .orElse(null);

        if (existingScore != null && !Boolean.TRUE.equals(request.getForceRecalculate())) {
            return mapToResponse(existingScore);
        }

        // Fetch lead data
        Map<String, Object> leadData = externalServiceClient.fetchLead(request.getLeadId())
                .block();

        if (leadData == null || leadData.isEmpty()) {
            throw new RuntimeException("Lead not found: " + request.getLeadId());
        }

        // Build context for AI scoring
        String context = buildLeadContext(leadData);
        String criteria = "Evaluate lead quality based on: company size, industry, budget, decision timeline, engagement level";

        // Calculate score using AI
        Double score = aiClientService.calculateScore(context, criteria);

        // Determine score level
        ScoreLevel scoreLevel = determineScoreLevel(score);

        // Generate reasoning using AI
        String reasoningPrompt = String.format(
                "Explain why this lead scored %.1f/100. Lead details: %s",
                score, context.substring(0, Math.min(500, context.length()))
        );
        String reasoning = aiClientService.generateText(reasoningPrompt, null, 0.7, 200);

        // Build factors map
        Map<String, Object> factors = buildScoringFactors(leadData, score);

        // Calculate confidence score
        Double confidenceScore = calculateConfidence(leadData);

        // Save or update score
        LeadScore leadScore;
        if (existingScore != null) {
            leadScore = existingScore;
            leadScore.setScore(score);
            leadScore.setScoreLevel(scoreLevel);
            leadScore.setReasoning(reasoning);
            leadScore.setConfidenceScore(confidenceScore);
            leadScore.setLastUpdated(Instant.now());
        } else {
            leadScore = LeadScore.builder()
                    .leadId(request.getLeadId())
                    .score(score)
                    .scoreLevel(scoreLevel)
                    .reasoning(reasoning)
                    .confidenceScore(confidenceScore)
                    .modelVersion(modelVersion)
                    .lastUpdated(Instant.now())
                    .build();
        }

        try {
            leadScore.setFactors(objectMapper.writeValueAsString(factors));
        } catch (Exception e) {
            log.error("Error serializing factors", e);
        }

        leadScore = leadScoreRepository.save(leadScore);

        return mapToResponse(leadScore);
    }

    @Override
    public LeadScoreResponse getLeadScore(Long leadId) {
        LeadScore leadScore = leadScoreRepository.findByLeadId(leadId)
                .orElseThrow(() -> new RuntimeException("Lead score not found for lead: " + leadId));
        return mapToResponse(leadScore);
    }

    @Override
    @Transactional
    public void recalculateAllScores() {
        log.info("Recalculating all lead scores");
        // In production, this would fetch all leads and recalculate scores
        // For now, it's a placeholder
    }

    private String buildLeadContext(Map<String, Object> leadData) {
        StringBuilder context = new StringBuilder();
        context.append("Lead Information: ");
        if (leadData.get("companyName") != null) {
            context.append("Company: ").append(leadData.get("companyName")).append(". ");
        }
        if (leadData.get("industry") != null) {
            context.append("Industry: ").append(leadData.get("industry")).append(". ");
        }
        if (leadData.get("status") != null) {
            context.append("Status: ").append(leadData.get("status")).append(". ");
        }
        if (leadData.get("source") != null) {
            context.append("Source: ").append(leadData.get("source")).append(". ");
        }
        return context.toString();
    }

    private ScoreLevel determineScoreLevel(Double score) {
        if (score >= highScoreThreshold) {
            return ScoreLevel.VERY_HIGH;
        } else if (score >= mediumScoreThreshold) {
            return ScoreLevel.HIGH;
        } else if (score >= 25) {
            return ScoreLevel.MEDIUM;
        } else {
            return ScoreLevel.LOW;
        }
    }

    private Map<String, Object> buildScoringFactors(Map<String, Object> leadData, Double score) {
        Map<String, Object> factors = new HashMap<>();
        factors.put("companySize", leadData.get("companySize"));
        factors.put("industry", leadData.get("industry"));
        factors.put("status", leadData.get("status"));
        factors.put("source", leadData.get("source"));
        factors.put("calculatedScore", score);
        return factors;
    }

    private Double calculateConfidence(Map<String, Object> leadData) {
        // Simple confidence calculation based on data completeness
        int completeness = 0;
        if (leadData.get("companyName") != null) completeness++;
        if (leadData.get("industry") != null) completeness++;
        if (leadData.get("status") != null) completeness++;
        if (leadData.get("source") != null) completeness++;
        
        return completeness / 4.0;
    }

    private LeadScoreResponse mapToResponse(LeadScore leadScore) {
        Object factors = null;
        if (leadScore.getFactors() != null) {
            try {
                factors = objectMapper.readValue(leadScore.getFactors(), new TypeReference<Map<String, Object>>() {});
            } catch (Exception e) {
                log.error("Error parsing factors", e);
            }
        }

        return LeadScoreResponse.builder()
                .id(leadScore.getId())
                .leadId(leadScore.getLeadId())
                .score(leadScore.getScore())
                .scoreLevel(leadScore.getScoreLevel())
                .reasoning(leadScore.getReasoning())
                .factors(factors)
                .modelVersion(leadScore.getModelVersion())
                .confidenceScore(leadScore.getConfidenceScore())
                .lastUpdated(leadScore.getLastUpdated())
                .createdAt(leadScore.getCreatedAt())
                .build();
    }
}

