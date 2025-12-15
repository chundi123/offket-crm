package com.offket.aiservice.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "fraud_detections", indexes = {
    @Index(name = "idx_fraud_entity_type", columnList = "entityType,entityId"),
    @Index(name = "idx_fraud_risk_level", columnList = "riskLevel"),
    @Index(name = "idx_fraud_score", columnList = "riskScore"),
    @Index(name = "idx_fraud_created", columnList = "createdAt")
})
public class FraudDetection extends BaseEntity {

    @Column(name = "entity_type", nullable = false)
    private String entityType; // LEAD, DEAL, CONTACT, TRANSACTION, etc.

    @Column(name = "entity_id", nullable = false)
    private Long entityId;

    @Column(name = "risk_score", nullable = false)
    private Double riskScore; // 0-1

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_level", nullable = false)
    private FraudRiskLevel riskLevel;

    @Column(columnDefinition = "TEXT")
    private String reasoning; // AI-generated reasoning

    @Column(columnDefinition = "JSON")
    private String detectedPatterns; // JSON array of detected fraud patterns

    @Column(columnDefinition = "JSON")
    private String riskFactors; // JSON object with risk factors

    @Column(name = "model_version")
    private String modelVersion;

    @Column(name = "confidence_score")
    private Double confidenceScore; // 0-1

    @Column(name = "is_flagged")
    @Builder.Default
    private Boolean isFlagged = false;

    @Column(name = "flagged_at")
    private Instant flaggedAt;

    @Column(name = "reviewed_by")
    private Long reviewedBy;

    @Column(name = "reviewed_at")
    private Instant reviewedAt;

    @Column(name = "review_status")
    private String reviewStatus; // PENDING, APPROVED, REJECTED, FALSE_POSITIVE
}

