package com.offket.dealservice.dto;

import java.math.BigDecimal;
import java.time.YearMonth;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ForecastResponse {
    private YearMonth period;
    private BigDecimal pipelineAmount;
    private BigDecimal weightedAmount;
    private BigDecimal commitAmount;
    private BigDecimal bestCaseAmount;
    private BigDecimal closedAmount;
}

