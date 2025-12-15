package com.offket.aiservice.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "deal_predictions", indexes = {
    @Index(name = "idx_deal_predictions_deal_id", columnList = "dealId"),
    @Index(name = "idx_deal_predictions_probability", columnList = "winProbability"),
    @Index(name = "idx_deal_predictions_date", columnList = "predictedCloseDate")
})
public class DealPrediction extends BaseEntity {

    @Column(name = "deal_id", nullable = false)
    private Long dealId;

    @Column(name = "win_probability", nullable = false)
    private Double winProbability; // 0-1

    @Column(name = "predicted_close_date")
    private Instant predictedCloseDate;

    @Column(name = "predicted_amount")
    private BigDecimal predictedAmount;

    @Column(columnDefinition = "TEXT")
    private String reasoning; // AI-generated reasoning

    @Column(columnDefinition = "JSON")
    private String factors; // JSON object with prediction factors

    @Column(name = "model_version")
    private String modelVersion;

    @Column(name = "confidence_score")
    private Double confidenceScore; // 0-1

    @Column(name = "risk_factors", columnDefinition = "TEXT")
    private String riskFactors;

    @Column(name = "recommendations", columnDefinition = "TEXT")
    private String recommendations;
}

