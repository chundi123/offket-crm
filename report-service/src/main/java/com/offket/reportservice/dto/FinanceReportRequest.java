package com.offket.reportservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FinanceReportRequest {

    private Instant startDate;
    private Instant endDate;
    private Long organizationId;
    private List<String> revenueSources;
    private Boolean includeExpenses;
    private Boolean includeForecast;
    private String currency;
    private String groupBy;
}

