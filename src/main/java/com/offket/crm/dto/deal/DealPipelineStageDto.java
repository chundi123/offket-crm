package com.offket.crm.dto.deal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DealPipelineStageDto {
    private Long id;
    private String name;
    private String description;
    private Integer orderIndex;
    private BigDecimal winProbability;
    private Boolean isActive;
}