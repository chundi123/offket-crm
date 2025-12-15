package com.offket.reportservice.service.impl;

import com.offket.reportservice.dto.*;
import com.offket.reportservice.service.ExternalServiceClient;
import com.offket.reportservice.service.FinanceReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class FinanceReportServiceImpl implements FinanceReportService {

    private final ExternalServiceClient externalServiceClient;

    @Value("${services.deal-service}")
    private String dealServiceUrl;

    @Override
    public FinanceReportResponse generateFinanceReport(FinanceReportRequest request) {
        log.info("Generating finance report for period: {} to {}", request.getStartDate(), request.getEndDate());

        // Fetch won deals for revenue
        Map<String, String> params = new HashMap<>();
        if (request.getStartDate() != null) {
            params.put("startDate", request.getStartDate().toString());
        }
        if (request.getEndDate() != null) {
            params.put("endDate", request.getEndDate().toString());
        }
        params.put("stage", "CLOSED_WON");

        List<Map<String, Object>> deals = externalServiceClient
                .fetchDeals(dealServiceUrl + "/api/deals", params)
                .block();

        if (deals == null) {
            deals = new ArrayList<>();
        }

        FinanceReportResponse response = FinanceReportResponse.builder()
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .build();

        // Calculate revenue
        BigDecimal totalRevenue = deals.stream()
                .map(d -> getBigDecimalValue(d, "amount"))
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // For expenses, in a real system, you would fetch from an expense service
        BigDecimal totalExpenses = BigDecimal.ZERO; // Placeholder

        BigDecimal netProfit = totalRevenue.subtract(totalExpenses);
        BigDecimal profitMargin = totalRevenue.compareTo(BigDecimal.ZERO) > 0
                ? netProfit.divide(totalRevenue, 4, java.math.RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                : BigDecimal.ZERO;

        response.setTotalRevenue(totalRevenue);
        response.setTotalExpenses(totalExpenses);
        response.setNetProfit(netProfit);
        response.setProfitMargin(profitMargin);

        // Revenue by source (in this case, by deal stage or type)
        Map<String, BigDecimal> revenueBySource = deals.stream()
                .collect(Collectors.groupingBy(
                        d -> getStringValue(d, "stage"),
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                d -> getBigDecimalValue(d, "amount"),
                                BigDecimal::add
                        )
                ));
        response.setRevenueBySource(revenueBySource);

        // Expenses by category (placeholder)
        response.setExpensesByCategory(new HashMap<>());

        // Generate trends
        response.setRevenueTrend(generateRevenueTrend(deals, request));
        response.setProfitTrend(generateProfitTrend(deals, totalExpenses, request));

        // Monthly summaries
        response.setMonthlySummaries(generateMonthlySummaries(deals, request));

        // Revenue by month
        Map<String, BigDecimal> revenueByMonth = deals.stream()
                .collect(Collectors.groupingBy(
                        d -> {
                            Instant createdAt = getInstantValue(d, "createdAt");
                            if (createdAt != null) {
                                return createdAt.atZone(java.time.ZoneId.systemDefault()).getMonth().toString();
                            }
                            return "Unknown";
                        },
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                d -> getBigDecimalValue(d, "amount"),
                                BigDecimal::add
                        )
                ));
        response.setRevenueByMonth(revenueByMonth);

        // Calculate growth rate (simplified)
        response.setGrowthRate(BigDecimal.ZERO); // Would need historical data

        return response;
    }

    private List<TimeSeriesData> generateRevenueTrend(List<Map<String, Object>> deals, FinanceReportRequest request) {
        String groupBy = request.getGroupBy() != null ? request.getGroupBy() : "MONTH";
        Map<String, BigDecimal> revenueByPeriod = new LinkedHashMap<>();

        deals.forEach(deal -> {
            Instant createdAt = getInstantValue(deal, "createdAt");
            if (createdAt != null) {
                String period = getPeriodLabel(createdAt, groupBy);
                BigDecimal amount = getBigDecimalValue(deal, "amount");
                revenueByPeriod.merge(period, amount != null ? amount : BigDecimal.ZERO, BigDecimal::add);
            }
        });

        return revenueByPeriod.entrySet().stream()
                .map(e -> TimeSeriesData.builder()
                        .label(e.getKey())
                        .value(e.getValue().doubleValue())
                        .build())
                .collect(Collectors.toList());
    }

    private List<TimeSeriesData> generateProfitTrend(List<Map<String, Object>> deals, BigDecimal expenses, FinanceReportRequest request) {
        String groupBy = request.getGroupBy() != null ? request.getGroupBy() : "MONTH";
        Map<String, BigDecimal> profitByPeriod = new LinkedHashMap<>();

        deals.forEach(deal -> {
            Instant createdAt = getInstantValue(deal, "createdAt");
            if (createdAt != null) {
                String period = getPeriodLabel(createdAt, groupBy);
                BigDecimal amount = getBigDecimalValue(deal, "amount");
                // Simplified: assume expenses are distributed evenly
                BigDecimal periodExpenses = expenses.divide(BigDecimal.valueOf(deals.size()), 2, java.math.RoundingMode.HALF_UP);
                BigDecimal profit = (amount != null ? amount : BigDecimal.ZERO).subtract(periodExpenses);
                profitByPeriod.merge(period, profit, BigDecimal::add);
            }
        });

        return profitByPeriod.entrySet().stream()
                .map(e -> TimeSeriesData.builder()
                        .label(e.getKey())
                        .value(e.getValue().doubleValue())
                        .build())
                .collect(Collectors.toList());
    }

    private List<FinancialSummary> generateMonthlySummaries(List<Map<String, Object>> deals, FinanceReportRequest request) {
        Map<String, List<Map<String, Object>>> dealsByMonth = deals.stream()
                .collect(Collectors.groupingBy(d -> {
                    Instant createdAt = getInstantValue(d, "createdAt");
                    if (createdAt != null) {
                        return createdAt.atZone(java.time.ZoneId.systemDefault()).getMonth().toString();
                    }
                    return "Unknown";
                }));

        return dealsByMonth.entrySet().stream()
                .map(e -> {
                    String month = e.getKey();
                    List<Map<String, Object>> monthDeals = e.getValue();
                    BigDecimal revenue = monthDeals.stream()
                            .map(d -> getBigDecimalValue(d, "amount"))
                            .filter(Objects::nonNull)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal expenses = BigDecimal.ZERO; // Placeholder
                    BigDecimal profit = revenue.subtract(expenses);
                    BigDecimal profitMargin = revenue.compareTo(BigDecimal.ZERO) > 0
                            ? profit.divide(revenue, 4, java.math.RoundingMode.HALF_UP)
                            .multiply(BigDecimal.valueOf(100))
                            : BigDecimal.ZERO;

                    return FinancialSummary.builder()
                            .periodLabel(month)
                            .revenue(revenue)
                            .expenses(expenses)
                            .profit(profit)
                            .profitMargin(profitMargin)
                            .build();
                })
                .sorted(Comparator.comparing(FinancialSummary::getPeriodLabel))
                .collect(Collectors.toList());
    }

    private String getPeriodLabel(Instant instant, String groupBy) {
        return switch (groupBy.toUpperCase()) {
            case "DAY" -> instant.truncatedTo(ChronoUnit.DAYS).toString();
            case "WEEK" -> "Week " + instant.atZone(java.time.ZoneId.systemDefault()).get(java.time.temporal.WeekFields.ISO.weekOfYear());
            case "MONTH" -> instant.atZone(java.time.ZoneId.systemDefault()).getMonth().toString();
            case "QUARTER" -> "Q" + ((instant.atZone(java.time.ZoneId.systemDefault()).getMonthValue() - 1) / 3 + 1);
            case "YEAR" -> String.valueOf(instant.atZone(java.time.ZoneId.systemDefault()).getYear());
            default -> instant.toString();
        };
    }

    private String getStringValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value != null ? value.toString() : null;
    }

    private BigDecimal getBigDecimalValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) return null;
        if (value instanceof BigDecimal) {
            return (BigDecimal) value;
        }
        if (value instanceof Number) {
            return BigDecimal.valueOf(((Number) value).doubleValue());
        }
        try {
            return new BigDecimal(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Instant getInstantValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) return null;
        if (value instanceof Instant) {
            return (Instant) value;
        }
        if (value instanceof String) {
            try {
                return Instant.parse((String) value);
            } catch (Exception e) {
                return null;
            }
        }
        return null;
    }
}

