package com.offket.crm.dto.deal;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiDealProbabilityDto {
    private Long dealId;
    private BigDecimal probability; // Probability from 0.00 to 100.00
    private BigDecimal confidence; // Confidence level from 0.00 to 100.00
    private String factors; // JSON representation of probability factors
    private String modelVersion;
}