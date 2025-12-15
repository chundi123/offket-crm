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
public class SalesReportResponse {

    private Instant startDate;
    private Instant endDate;
    private Long totalDeals;
    private Long wonDeals;
    private Long lostDeals;
    private Long openDeals;
    private BigDecimal totalRevenue;
    private BigDecimal wonRevenue;
    private BigDecimal lostRevenue;
    private BigDecimal openRevenue;
    private BigDecimal averageDealValue;
    private BigDecimal conversionRate;
    private BigDecimal winRate;
    private Map<String, Long> dealsByStage;
    private Map<String, BigDecimal> revenueByStage;
    private List<TimeSeriesData> revenueTrend;
    private List<TimeSeriesData> dealTrend;
    private List<TopPerformer> topPerformers;
    private List<DealSummary> recentDeals;
    private ForecastData forecast;
}

