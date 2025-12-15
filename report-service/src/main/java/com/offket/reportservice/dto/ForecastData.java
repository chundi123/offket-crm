package com.offket.reportservice.dto;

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
public class ForecastData {
    private Instant date;
    private BigDecimal predictedValue;
    private BigDecimal confidenceLower;
    private BigDecimal confidenceUpper;
}

