package com.offket.crm.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "ai_deal_probabilities")
public class AiDealProbability extends BaseEntity {
    
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "deal_id", nullable = false)
    private Deal deal;
    
    @Column(name = "probability", precision = 5, scale = 2)
    private BigDecimal probability; // Probability from 0.00 to 100.00
    
    @Column(name = "confidence", precision = 5, scale = 2)
    private BigDecimal confidence; // Confidence level from 0.00 to 100.00
    
    @Column(name = "factors", columnDefinition = "TEXT")
    private String factors; // JSON representation of probability factors
    
    @Column(name = "model_version")
    private String modelVersion;
}