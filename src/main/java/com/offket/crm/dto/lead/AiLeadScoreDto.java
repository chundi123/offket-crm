package com.offket.crm.dto.lead;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiLeadScoreDto {
    private Long leadId;
    private BigDecimal score; // Score from 0.00 to 100.00
    private BigDecimal confidence; // Confidence level from 0.00 to 100.00
    private String factors; // JSON representation of scoring factors
    private String modelVersion;
}