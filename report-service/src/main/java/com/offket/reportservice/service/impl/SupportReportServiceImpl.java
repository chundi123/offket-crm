package com.offket.reportservice.service.impl;

import com.offket.reportservice.dto.*;
import com.offket.reportservice.service.ExternalServiceClient;
import com.offket.reportservice.service.SupportReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SupportReportServiceImpl implements SupportReportService {

    private final ExternalServiceClient externalServiceClient;

    @Value("${services.ticket-service}")
    private String ticketServiceUrl;

    @Override
    public SupportReportResponse generateSupportReport(SupportReportRequest request) {
        log.info("Generating support report for period: {} to {}", request.getStartDate(), request.getEndDate());

        Map<String, String> params = new HashMap<>();
        if (request.getStartDate() != null) {
            params.put("startDate", request.getStartDate().toString());
        }
        if (request.getEndDate() != null) {
            params.put("endDate", request.getEndDate().toString());
        }
        if (request.getUserId() != null) {
            params.put("assignedToId", request.getUserId().toString());
        }

        List<Map<String, Object>> tickets = externalServiceClient
                .fetchTickets(ticketServiceUrl + "/api/tickets", params)
                .block();

        if (tickets == null) {
            tickets = new ArrayList<>();
        }

        SupportReportResponse response = SupportReportResponse.builder()
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .build();

        long totalTickets = tickets.size();
        long openTickets = tickets.stream()
                .filter(t -> "OPEN".equalsIgnoreCase(getStringValue(t, "status")))
                .count();
        long inProgressTickets = tickets.stream()
                .filter(t -> "IN_PROGRESS".equalsIgnoreCase(getStringValue(t, "status")))
                .count();
        long resolvedTickets = tickets.stream()
                .filter(t -> "RESOLVED".equalsIgnoreCase(getStringValue(t, "status")))
                .count();
        long closedTickets = tickets.stream()
                .filter(t -> "CLOSED".equalsIgnoreCase(getStringValue(t, "status")))
                .count();

        // Calculate average resolution time
        List<Map<String, Object>> resolvedOrClosed = tickets.stream()
                .filter(t -> "RESOLVED".equalsIgnoreCase(getStringValue(t, "status")) ||
                             "CLOSED".equalsIgnoreCase(getStringValue(t, "status")))
                .collect(Collectors.toList());

        double totalResolutionHours = resolvedOrClosed.stream()
                .mapToDouble(t -> {
                    Instant createdAt = getInstantValue(t, "createdAt");
                    Instant resolvedAt = getInstantValue(t, "resolvedAt");
                    if (createdAt != null && resolvedAt != null) {
                        return Duration.between(createdAt, resolvedAt).toHours();
                    }
                    return 0.0;
                })
                .sum();

        double averageResolutionTimeHours = resolvedOrClosed.size() > 0
                ? totalResolutionHours / resolvedOrClosed.size()
                : 0.0;

        response.setTotalTickets(totalTickets);
        response.setOpenTickets(openTickets);
        response.setInProgressTickets(inProgressTickets);
        response.setResolvedTickets(resolvedTickets);
        response.setClosedTickets(closedTickets);
        response.setAverageResolutionTimeHours(averageResolutionTimeHours);

        // Tickets by status
        Map<String, Long> ticketsByStatus = tickets.stream()
                .collect(Collectors.groupingBy(
                        t -> getStringValue(t, "status"),
                        Collectors.counting()
                ));
        response.setTicketsByStatus(ticketsByStatus);

        // Tickets by priority
        Map<String, Long> ticketsByPriority = tickets.stream()
                .collect(Collectors.groupingBy(
                        t -> getStringValue(t, "priority"),
                        Collectors.counting()
                ));
        response.setTicketsByPriority(ticketsByPriority);

        // Generate trends
        response.setTicketVolumeTrend(generateTicketVolumeTrend(tickets, request));
        response.setResolutionTimeTrend(generateResolutionTimeTrend(resolvedOrClosed, request));

        // Top agents
        response.setTopAgents(generateTopAgents(tickets));

        // Recent tickets
        response.setRecentTickets(generateRecentTickets(tickets));

        return response;
    }

    private List<TimeSeriesData> generateTicketVolumeTrend(List<Map<String, Object>> tickets, SupportReportRequest request) {
        String groupBy = request.getGroupBy() != null ? request.getGroupBy() : "MONTH";
        Map<String, Long> ticketsByPeriod = new LinkedHashMap<>();

        tickets.forEach(ticket -> {
            Instant createdAt = getInstantValue(ticket, "createdAt");
            if (createdAt != null) {
                String period = getPeriodLabel(createdAt, groupBy);
                ticketsByPeriod.merge(period, 1L, Long::sum);
            }
        });

        return ticketsByPeriod.entrySet().stream()
                .map(e -> TimeSeriesData.builder()
                        .label(e.getKey())
                        .count(e.getValue())
                        .build())
                .collect(Collectors.toList());
    }

    private List<TimeSeriesData> generateResolutionTimeTrend(List<Map<String, Object>> tickets, SupportReportRequest request) {
        String groupBy = request.getGroupBy() != null ? request.getGroupBy() : "MONTH";
        Map<String, List<Double>> resolutionTimesByPeriod = new LinkedHashMap<>();

        tickets.forEach(ticket -> {
            Instant createdAt = getInstantValue(ticket, "createdAt");
            Instant resolvedAt = getInstantValue(ticket, "resolvedAt");
            if (createdAt != null && resolvedAt != null) {
                String period = getPeriodLabel(createdAt, groupBy);
                double hours = Duration.between(createdAt, resolvedAt).toHours();
                resolutionTimesByPeriod.computeIfAbsent(period, k -> new ArrayList<>()).add(hours);
            }
        });

        return resolutionTimesByPeriod.entrySet().stream()
                .map(e -> {
                    double avg = e.getValue().stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
                    return TimeSeriesData.builder()
                            .label(e.getKey())
                            .value(avg)
                            .build();
                })
                .collect(Collectors.toList());
    }

    private List<TopAgent> generateTopAgents(List<Map<String, Object>> tickets) {
        Map<Long, List<Map<String, Object>>> ticketsByAgent = tickets.stream()
                .filter(t -> "RESOLVED".equalsIgnoreCase(getStringValue(t, "status")) ||
                             "CLOSED".equalsIgnoreCase(getStringValue(t, "status")))
                .collect(Collectors.groupingBy(t -> getLongValue(t, "assignedToId")));

        return ticketsByAgent.entrySet().stream()
                .map(e -> {
                    Long userId = e.getKey();
                    List<Map<String, Object>> agentTickets = e.getValue();
                    double avgResolutionTime = agentTickets.stream()
                            .mapToDouble(t -> {
                                Instant createdAt = getInstantValue(t, "createdAt");
                                Instant resolvedAt = getInstantValue(t, "resolvedAt");
                                if (createdAt != null && resolvedAt != null) {
                                    return Duration.between(createdAt, resolvedAt).toHours();
                                }
                                return 0.0;
                            })
                            .average()
                            .orElse(0.0);

                    return TopAgent.builder()
                            .userId(userId)
                            .userName("User " + userId)
                            .ticketsResolved((long) agentTickets.size())
                            .averageResolutionTimeHours(avgResolutionTime)
                            .build();
                })
                .sorted((a, b) -> Long.compare(b.getTicketsResolved(), a.getTicketsResolved()))
                .limit(10)
                .collect(Collectors.toList());
    }

    private List<TicketSummary> generateRecentTickets(List<Map<String, Object>> tickets) {
        return tickets.stream()
                .sorted((a, b) -> {
                    Instant aTime = getInstantValue(a, "createdAt");
                    Instant bTime = getInstantValue(b, "createdAt");
                    if (aTime == null) return 1;
                    if (bTime == null) return -1;
                    return bTime.compareTo(aTime);
                })
                .limit(10)
                .map(this::mapToTicketSummary)
                .collect(Collectors.toList());
    }

    private TicketSummary mapToTicketSummary(Map<String, Object> ticket) {
        Instant createdAt = getInstantValue(ticket, "createdAt");
        Instant resolvedAt = getInstantValue(ticket, "resolvedAt");
        Long resolutionTimeHours = null;
        if (createdAt != null && resolvedAt != null) {
            resolutionTimeHours = Duration.between(createdAt, resolvedAt).toHours();
        }

        return TicketSummary.builder()
                .id(getLongValue(ticket, "id"))
                .ticketNumber(getStringValue(ticket, "ticketNumber"))
                .subject(getStringValue(ticket, "subject"))
                .status(getStringValue(ticket, "status"))
                .priority(getStringValue(ticket, "priority"))
                .assignedToUserId(getLongValue(ticket, "assignedToId"))
                .assignedToUserName("User " + getLongValue(ticket, "assignedToId"))
                .createdAt(createdAt)
                .resolvedAt(resolvedAt)
                .resolutionTimeHours(resolutionTimeHours)
                .build();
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

