package com.offket.reportservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FinanceReportResponse {

    private Instant startDate;
    private Instant endDate;
    private BigDecimal totalRevenue;
    private BigDecimal totalExpenses;
    private BigDecimal netProfit;
    private BigDecimal profitMargin;
    private Map<String, BigDecimal> revenueBySource;
    private Map<String, BigDecimal> expensesByCategory;
    private List<TimeSeriesData> revenueTrend;
    private List<TimeSeriesData> profitTrend;
    private List<ForecastData> revenueForecast;
    private BigDecimal growthRate;
    private Map<String, BigDecimal> revenueByMonth;
    private List<FinancialSummary> monthlySummaries;
}

