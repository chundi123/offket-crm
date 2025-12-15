package com.offket.reportservice.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.offket.reportservice.dto.*;
import com.offket.reportservice.service.ExternalServiceClient;
import com.offket.reportservice.service.SalesReportService;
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
public class SalesReportServiceImpl implements SalesReportService {

    private final ExternalServiceClient externalServiceClient;
    private final ObjectMapper objectMapper;

    @Value("${services.deal-service}")
    private String dealServiceUrl;

    @Override
    public SalesReportResponse generateSalesReport(SalesReportRequest request) {
        log.info("Generating sales report for period: {} to {}", request.getStartDate(), request.getEndDate());

        // Fetch deals from deal-service
        Map<String, String> params = new HashMap<>();
        if (request.getStartDate() != null) {
            params.put("startDate", request.getStartDate().toString());
        }
        if (request.getEndDate() != null) {
            params.put("endDate", request.getEndDate().toString());
        }
        if (request.getUserId() != null) {
            params.put("ownerId", request.getUserId().toString());
        }

        List<Map<String, Object>> deals = externalServiceClient
                .fetchDeals(dealServiceUrl + "/api/deals", params)
                .block();

        if (deals == null) {
            deals = new ArrayList<>();
        }

        SalesReportResponse response = SalesReportResponse.builder()
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .build();

        // Calculate metrics
        long totalDeals = deals.size();
        long wonDeals = deals.stream()
                .filter(d -> "CLOSED_WON".equalsIgnoreCase(getStringValue(d, "stage")))
                .count();
        long lostDeals = deals.stream()
                .filter(d -> "CLOSED_LOST".equalsIgnoreCase(getStringValue(d, "stage")))
                .count();
        long openDeals = totalDeals - wonDeals - lostDeals;

        BigDecimal totalRevenue = deals.stream()
                .filter(d -> "CLOSED_WON".equalsIgnoreCase(getStringValue(d, "stage")))
                .map(d -> getBigDecimalValue(d, "amount"))
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal wonRevenue = totalRevenue;
        BigDecimal lostRevenue = deals.stream()
                .filter(d -> "CLOSED_LOST".equalsIgnoreCase(getStringValue(d, "stage")))
                .map(d -> getBigDecimalValue(d, "amount"))
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal openRevenue = deals.stream()
                .filter(d -> !"CLOSED_WON".equalsIgnoreCase(getStringValue(d, "stage")) &&
                             !"CLOSED_LOST".equalsIgnoreCase(getStringValue(d, "stage")))
                .map(d -> getBigDecimalValue(d, "amount"))
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal averageDealValue = totalDeals > 0 && wonDeals > 0
                ? totalRevenue.divide(BigDecimal.valueOf(wonDeals), 2, java.math.RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        BigDecimal conversionRate = totalDeals > 0
                ? BigDecimal.valueOf(wonDeals).divide(BigDecimal.valueOf(totalDeals), 4, java.math.RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                : BigDecimal.ZERO;

        BigDecimal winRate = (wonDeals + lostDeals) > 0
                ? BigDecimal.valueOf(wonDeals).divide(BigDecimal.valueOf(wonDeals + lostDeals), 4, java.math.RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                : BigDecimal.ZERO;

        response.setTotalDeals(totalDeals);
        response.setWonDeals(wonDeals);
        response.setLostDeals(lostDeals);
        response.setOpenDeals(openDeals);
        response.setTotalRevenue(totalRevenue);
        response.setWonRevenue(wonRevenue);
        response.setLostRevenue(lostRevenue);
        response.setOpenRevenue(openRevenue);
        response.setAverageDealValue(averageDealValue);
        response.setConversionRate(conversionRate);
        response.setWinRate(winRate);

        // Deals by stage
        Map<String, Long> dealsByStage = deals.stream()
                .collect(Collectors.groupingBy(
                        d -> getStringValue(d, "stage"),
                        Collectors.counting()
                ));
        response.setDealsByStage(dealsByStage);

        // Revenue by stage
        Map<String, BigDecimal> revenueByStage = deals.stream()
                .filter(d -> "CLOSED_WON".equalsIgnoreCase(getStringValue(d, "stage")))
                .collect(Collectors.groupingBy(
                        d -> getStringValue(d, "stage"),
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                d -> getBigDecimalValue(d, "amount"),
                                BigDecimal::add
                        )
                ));
        response.setRevenueByStage(revenueByStage);

        // Generate time series data
        response.setRevenueTrend(generateRevenueTrend(deals, request));
        response.setDealTrend(generateDealTrend(deals, request));

        // Top performers
        response.setTopPerformers(generateTopPerformers(deals));

        // Recent deals
        response.setRecentDeals(generateRecentDeals(deals));

        return response;
    }

    private List<TimeSeriesData> generateRevenueTrend(List<Map<String, Object>> deals, SalesReportRequest request) {
        // Group by time period based on groupBy
        String groupBy = request.getGroupBy() != null ? request.getGroupBy() : "MONTH";
        Map<String, BigDecimal> revenueByPeriod = new LinkedHashMap<>();

        deals.stream()
                .filter(d -> "CLOSED_WON".equalsIgnoreCase(getStringValue(d, "stage")))
                .forEach(deal -> {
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

    private List<TimeSeriesData> generateDealTrend(List<Map<String, Object>> deals, SalesReportRequest request) {
        String groupBy = request.getGroupBy() != null ? request.getGroupBy() : "MONTH";
        Map<String, Long> dealsByPeriod = new LinkedHashMap<>();

        deals.forEach(deal -> {
            Instant createdAt = getInstantValue(deal, "createdAt");
            if (createdAt != null) {
                String period = getPeriodLabel(createdAt, groupBy);
                dealsByPeriod.merge(period, 1L, Long::sum);
            }
        });

        return dealsByPeriod.entrySet().stream()
                .map(e -> TimeSeriesData.builder()
                        .label(e.getKey())
                        .count(e.getValue())
                        .build())
                .collect(Collectors.toList());
    }

    private List<TopPerformer> generateTopPerformers(List<Map<String, Object>> deals) {
        Map<Long, List<Map<String, Object>>> dealsByUser = deals.stream()
                .filter(d -> "CLOSED_WON".equalsIgnoreCase(getStringValue(d, "stage")))
                .collect(Collectors.groupingBy(d -> getLongValue(d, "ownerId")));

        return dealsByUser.entrySet().stream()
                .map(e -> {
                    Long userId = e.getKey();
                    List<Map<String, Object>> userDeals = e.getValue();
                    BigDecimal totalValue = userDeals.stream()
                            .map(d -> getBigDecimalValue(d, "amount"))
                            .filter(Objects::nonNull)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                    return TopPerformer.builder()
                            .userId(userId)
                            .userName("User " + userId) // In real implementation, fetch from user service
                            .count((long) userDeals.size())
                            .value(totalValue)
                            .build();
                })
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .limit(10)
                .collect(Collectors.toList());
    }

    private List<DealSummary> generateRecentDeals(List<Map<String, Object>> deals) {
        return deals.stream()
                .sorted((a, b) -> {
                    Instant aTime = getInstantValue(a, "createdAt");
                    Instant bTime = getInstantValue(b, "createdAt");
                    if (aTime == null) return 1;
                    if (bTime == null) return -1;
                    return bTime.compareTo(aTime);
                })
                .limit(10)
                .map(this::mapToDealSummary)
                .collect(Collectors.toList());
    }

    private DealSummary mapToDealSummary(Map<String, Object> deal) {
        return DealSummary.builder()
                .id(getLongValue(deal, "id"))
                .title(getStringValue(deal, "title"))
                .amount(getBigDecimalValue(deal, "amount"))
                .stage(getStringValue(deal, "stage"))
                .status(getStringValue(deal, "status"))
                .ownerId(getLongValue(deal, "ownerId"))
                .ownerName("User " + getLongValue(deal, "ownerId"))
                .createdAt(getInstantValue(deal, "createdAt"))
                .expectedCloseDate(getInstantValue(deal, "expectedCloseDate"))
                .build();
    }

    private String getPeriodLabel(Instant instant, String groupBy) {
        // Simplified period labeling
        return switch (groupBy.toUpperCase()) {
            case "DAY" -> instant.truncatedTo(ChronoUnit.DAYS).toString();
            case "WEEK" -> "Week " + instant.atZone(java.time.ZoneId.systemDefault()).get(java.time.temporal.WeekFields.ISO.weekOfYear());
            case "MONTH" -> instant.atZone(java.time.ZoneId.systemDefault()).getMonth().toString();
            case "QUARTER" -> "Q" + ((instant.atZone(java.time.ZoneId.systemDefault()).getMonthValue() - 1) / 3 + 1);
            case "YEAR" -> String.valueOf(instant.atZone(java.time.ZoneId.systemDefault()).getYear());
            default -> instant.toString();
        };
    }

    // Helper methods to safely extract values from Map
    private String getStringValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value != null ? value.toString() : null;
    }

    private Long getLongValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) return null;
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        try {
            return Long.parseLong(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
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

