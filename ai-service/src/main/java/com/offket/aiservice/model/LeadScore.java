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
@Table(name = "lead_scores", indexes = {
    @Index(name = "idx_lead_scores_lead_id", columnList = "leadId"),
    @Index(name = "idx_lead_scores_score", columnList = "score"),
    @Index(name = "idx_lead_scores_level", columnList = "scoreLevel")
})
public class LeadScore extends BaseEntity {

    @Column(name = "lead_id", nullable = false)
    private Long leadId;

    @Column(nullable = false)
    private Double score; // 0-100

    @Enumerated(EnumType.STRING)
    @Column(name = "score_level", nullable = false)
    private ScoreLevel scoreLevel;

    @Column(columnDefinition = "TEXT")
    private String reasoning; // AI-generated reasoning

    @Column(columnDefinition = "JSON")
    private String factors; // JSON object with scoring factors

    @Column(name = "model_version")
    private String modelVersion;

    @Column(name = "confidence_score")
    private Double confidenceScore; // 0-1

    @Column(name = "last_updated")
    private Instant lastUpdated;
}

