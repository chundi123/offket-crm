package com.offket.aiservice.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.offket.aiservice.dto.FraudDetectionRequest;
import com.offket.aiservice.dto.FraudDetectionResponse;
import com.offket.aiservice.model.FraudDetection;
import com.offket.aiservice.model.FraudRiskLevel;
import com.offket.aiservice.repository.FraudDetectionRepository;
import com.offket.aiservice.service.AiClientService;
import com.offket.aiservice.service.ExternalServiceClient;
import com.offket.aiservice.service.FraudDetectionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class FraudDetectionServiceImpl implements FraudDetectionService {

    private final FraudDetectionRepository fraudDetectionRepository;
    private final ExternalServiceClient externalServiceClient;
    private final AiClientService aiClientService;
    private final ObjectMapper objectMapper;

    @Value("${ai.fraud-detection.model-version:v1}")
    private String modelVersion;

    @Value("${ai.fraud-detection.risk-threshold:0.7}")
    private Double riskThreshold;

    @Override
    @Transactional
    public FraudDetectionResponse detectFraud(FraudDetectionRequest request) {
        log.info("Detecting fraud for entity: {} {}", request.getEntityType(), request.getEntityId());

        FraudDetection existing = fraudDetectionRepository
                .findByEntityTypeAndEntityId(request.getEntityType(), request.getEntityId())
                .orElse(null);

        if (existing != null && !Boolean.TRUE.equals(request.getForceRecalculate())) {
            return mapToResponse(existing);
        }

        // Fetch entity data
        Map<String, Object> entityData = fetchEntityData(request.getEntityType(), request.getEntityId());

        // Merge with additional data
        if (request.getAdditionalData() != null) {
            entityData.putAll(request.getAdditionalData());
        }

        // Build context for fraud detection
        String context = buildFraudContext(request.getEntityType(), entityData);

        // Detect fraud using AI
        String fraudResult = aiClientService.detectFraud(context, request.getEntityType());

        // Calculate risk score
        Double riskScore = calculateRiskScore(fraudResult, entityData);

        // Determine risk level
        FraudRiskLevel riskLevel = determineRiskLevel(riskScore);

        // Detect patterns
        List<String> detectedPatterns = detectFraudPatterns(entityData);

        // Build risk factors
        Map<String, Object> riskFactors = buildRiskFactors(entityData, riskScore);

        // Generate reasoning
        String reasoning = generateFraudReasoning(riskScore, detectedPatterns, entityData);

        // Calculate confidence
        Double confidenceScore = calculateConfidence(entityData, riskScore);

        // Determine if should be flagged
        Boolean isFlagged = riskScore >= riskThreshold;

        // Save detection
        FraudDetection detection;
        if (existing != null) {
            detection = existing;
            detection.setRiskScore(riskScore);
            detection.setRiskLevel(riskLevel);
            detection.setReasoning(reasoning);
            detection.setConfidenceScore(confidenceScore);
            detection.setIsFlagged(isFlagged);
            if (isFlagged && detection.getFlaggedAt() == null) {
                detection.setFlaggedAt(Instant.now());
            }
        } else {
            detection = FraudDetection.builder()
                    .entityType(request.getEntityType())
                    .entityId(request.getEntityId())
                    .riskScore(riskScore)
                    .riskLevel(riskLevel)
                    .reasoning(reasoning)
                    .confidenceScore(confidenceScore)
                    .isFlagged(isFlagged)
                    .flaggedAt(isFlagged ? Instant.now() : null)
                    .modelVersion(modelVersion)
                    .build();
        }

        try {
            detection.setDetectedPatterns(objectMapper.writeValueAsString(detectedPatterns));
            detection.setRiskFactors(objectMapper.writeValueAsString(riskFactors));
        } catch (Exception e) {
            log.error("Error serializing fraud detection data", e);
        }

        detection = fraudDetectionRepository.save(detection);

        return mapToResponse(detection);
    }

    @Override
    public FraudDetectionResponse getFraudDetection(String entityType, Long entityId) {
        FraudDetection detection = fraudDetectionRepository
                .findByEntityTypeAndEntityId(entityType, entityId)
                .orElseThrow(() -> new RuntimeException(
                        "Fraud detection not found for " + entityType + ": " + entityId));
        return mapToResponse(detection);
    }

    @Override
    public List<FraudDetectionResponse> getHighRiskFrauds() {
        List<FraudDetection> detections = fraudDetectionRepository.findByHighRisk(riskThreshold);
        return detections.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public FraudDetectionResponse reviewFraud(Long id, String reviewStatus, Long reviewedBy) {
        FraudDetection detection = fraudDetectionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Fraud detection not found: " + id));

        detection.setReviewStatus(reviewStatus);
        detection.setReviewedBy(reviewedBy);
        detection.setReviewedAt(Instant.now());

        // If approved as false positive, unflag
        if ("FALSE_POSITIVE".equalsIgnoreCase(reviewStatus)) {
            detection.setIsFlagged(false);
        }

        detection = fraudDetectionRepository.save(detection);

        return mapToResponse(detection);
    }

    private Map<String, Object> fetchEntityData(String entityType, Long entityId) {
        if (entityId == null) {
            return new HashMap<>();
        }

        return switch (entityType.toUpperCase()) {
            case "LEAD" -> externalServiceClient.fetchLead(entityId).block();
            case "DEAL" -> externalServiceClient.fetchDeal(entityId).block();
            case "CONTACT" -> externalServiceClient.fetchContact(entityId).block();
            default -> new HashMap<>();
        };
    }

    private String buildFraudContext(String entityType, Map<String, Object> entityData) {
        StringBuilder context = new StringBuilder();
        context.append("Entity Type: ").append(entityType).append(". ");
        context.append("Data: ");
        entityData.forEach((key, value) -> {
            if (value != null) {
                context.append(key).append("=").append(value).append(", ");
            }
        });
        return context.toString();
    }

    private Double calculateRiskScore(String fraudResult, Map<String, Object> entityData) {
        double baseScore = 0.0;

        // Base score from AI result
        if ("HIGH_RISK".equals(fraudResult)) {
            baseScore = 0.8;
        } else if ("MEDIUM_RISK".equals(fraudResult)) {
            baseScore = 0.5;
        } else {
            baseScore = 0.2;
        }

        // Additional risk factors
        if (entityData.containsKey("email")) {
            String email = entityData.get("email").toString();
            if (email.contains("temp") || email.contains("fake")) {
                baseScore += 0.2;
            }
        }

        if (entityData.containsKey("phone")) {
            String phone = entityData.get("phone").toString();
            if (phone.length() < 10) {
                baseScore += 0.1;
            }
        }

        return Math.max(0.0, Math.min(1.0, baseScore));
    }

    private FraudRiskLevel determineRiskLevel(Double riskScore) {
        if (riskScore >= 0.8) {
            return FraudRiskLevel.CRITICAL;
        } else if (riskScore >= 0.6) {
            return FraudRiskLevel.HIGH;
        } else if (riskScore >= 0.4) {
            return FraudRiskLevel.MEDIUM;
        } else {
            return FraudRiskLevel.LOW;
        }
    }

    private List<String> detectFraudPatterns(Map<String, Object> entityData) {
        List<String> patterns = new ArrayList<>();

        if (entityData.containsKey("email")) {
            String email = entityData.get("email").toString();
            if (email.contains("temp") || email.contains("test")) {
                patterns.add("SUSPICIOUS_EMAIL");
            }
        }

        if (entityData.containsKey("phone")) {
            String phone = entityData.get("phone").toString();
            if (phone.matches(".*(111|222|333|444|555|666|777|888|999).*")) {
                patterns.add("REPEATED_DIGITS");
            }
        }

        if (entityData.size() < 3) {
            patterns.add("INCOMPLETE_DATA");
        }

        return patterns;
    }

    private Map<String, Object> buildRiskFactors(Map<String, Object> entityData, Double riskScore) {
        Map<String, Object> factors = new HashMap<>();
        factors.put("riskScore", riskScore);
        factors.put("dataCompleteness", entityData.size());
        factors.put("emailVerified", entityData.containsKey("emailVerified"));
        return factors;
    }

    private String generateFraudReasoning(Double riskScore, List<String> patterns, Map<String, Object> entityData) {
        StringBuilder reasoning = new StringBuilder();
        reasoning.append("Risk Score: ").append(String.format("%.2f", riskScore * 100)).append("%. ");
        if (!patterns.isEmpty()) {
            reasoning.append("Detected Patterns: ").append(String.join(", ", patterns)).append(". ");
        }
        reasoning.append("Entity data completeness: ").append(entityData.size()).append(" fields.");
        return reasoning.toString();
    }

    private Double calculateConfidence(Map<String, Object> entityData, Double riskScore) {
        // Confidence based on data completeness and risk score magnitude
        double completeness = Math.min(1.0, entityData.size() / 10.0);
        double magnitude = Math.abs(riskScore - 0.5) * 2; // Higher confidence for extreme scores
        return (completeness + magnitude) / 2.0;
    }

    private FraudDetectionResponse mapToResponse(FraudDetection detection) {
        List<String> patterns = new ArrayList<>();
        if (detection.getDetectedPatterns() != null) {
            try {
                patterns = objectMapper.readValue(detection.getDetectedPatterns(), new TypeReference<List<String>>() {});
            } catch (Exception e) {
                log.error("Error parsing detected patterns", e);
            }
        }

        Object riskFactors = null;
        if (detection.getRiskFactors() != null) {
            try {
                riskFactors = objectMapper.readValue(detection.getRiskFactors(), new TypeReference<Map<String, Object>>() {});
            } catch (Exception e) {
                log.error("Error parsing risk factors", e);
            }
        }

        return FraudDetectionResponse.builder()
                .id(detection.getId())
                .entityType(detection.getEntityType())
                .entityId(detection.getEntityId())
                .riskScore(detection.getRiskScore())
                .riskLevel(detection.getRiskLevel())
                .reasoning(detection.getReasoning())
                .detectedPatterns(patterns)
                .riskFactors(riskFactors)
                .modelVersion(detection.getModelVersion())
                .confidenceScore(detection.getConfidenceScore())
                .isFlagged(detection.getIsFlagged())
                .flaggedAt(detection.getFlaggedAt())
                .reviewStatus(detection.getReviewStatus())
                .createdAt(detection.getCreatedAt())
                .build();
    }
}

