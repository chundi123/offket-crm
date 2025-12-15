package com.offket.crm.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = false, exclude = {"lead"})
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "ai_lead_scores")
@ToString(exclude = {"lead"})
public class AiLeadScore extends BaseEntity {
    
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lead_id", nullable = false)
    private Lead lead;
    
    @Column(name = "score", precision = 5, scale = 2)
    private BigDecimal score; // Score from 0.00 to 100.00
    
    @Column(name = "confidence", precision = 5, scale = 2)
    private BigDecimal confidence; // Confidence level from 0.00 to 100.00
    
    @Column(name = "factors", columnDefinition = "TEXT")
    private String factors; // JSON representation of scoring factors
    
    @Column(name = "model_version")
    private String modelVersion;
}