package com.offket.reportservice.service.impl;

import com.offket.reportservice.dto.*;
import com.offket.reportservice.service.ExternalServiceClient;
import com.offket.reportservice.service.ProductivityReportService;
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
public class ProductivityReportServiceImpl implements ProductivityReportService {

    private final ExternalServiceClient externalServiceClient;

    @Value("${services.task-service}")
    private String taskServiceUrl;

    @Override
    public ProductivityReportResponse generateProductivityReport(ProductivityReportRequest request) {
        log.info("Generating productivity report for period: {} to {}", request.getStartDate(), request.getEndDate());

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

        List<Map<String, Object>> tasks = externalServiceClient
                .fetchTasks(taskServiceUrl + "/api/tasks", params)
                .block();

        if (tasks == null) {
            tasks = new ArrayList<>();
        }

        ProductivityReportResponse response = ProductivityReportResponse.builder()
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .build();

        long totalTasks = tasks.size();
        long completedTasks = tasks.stream()
                .filter(t -> "COMPLETED".equalsIgnoreCase(getStringValue(t, "status")))
                .count();
        long pendingTasks = tasks.stream()
                .filter(t -> "PENDING".equalsIgnoreCase(getStringValue(t, "status")) ||
                             "IN_PROGRESS".equalsIgnoreCase(getStringValue(t, "status")))
                .count();

        Instant now = Instant.now();
        long overdueTasks = tasks.stream()
                .filter(t -> {
                    Instant dueDate = getInstantValue(t, "dueDate");
                    return dueDate != null && dueDate.isBefore(now) &&
                           !"COMPLETED".equalsIgnoreCase(getStringValue(t, "status"));
                })
                .count();

        double completionRate = totalTasks > 0
                ? (double) completedTasks / totalTasks * 100
                : 0.0;

        // Calculate average task duration
        List<Map<String, Object>> completed = tasks.stream()
                .filter(t -> "COMPLETED".equalsIgnoreCase(getStringValue(t, "status")))
                .collect(Collectors.toList());

        double totalDurationHours = completed.stream()
                .mapToDouble(t -> {
                    Instant createdAt = getInstantValue(t, "createdAt");
                    Instant completedAt = getInstantValue(t, "completedAt");
                    if (createdAt != null && completedAt != null) {
                        return Duration.between(createdAt, completedAt).toHours();
                    }
                    return 0.0;
                })
                .sum();

        double averageTaskDurationHours = completed.size() > 0
                ? totalDurationHours / completed.size()
                : 0.0;

        response.setTotalTasks(totalTasks);
        response.setCompletedTasks(completedTasks);
        response.setPendingTasks(pendingTasks);
        response.setOverdueTasks(overdueTasks);
        response.setCompletionRate(completionRate);
        response.setAverageTaskDurationHours(averageTaskDurationHours);

        // Tasks by status
        Map<String, Long> tasksByStatus = tasks.stream()
                .collect(Collectors.groupingBy(
                        t -> getStringValue(t, "status"),
                        Collectors.counting()
                ));
        response.setTasksByStatus(tasksByStatus);

        // Tasks by priority
        Map<String, Long> tasksByPriority = tasks.stream()
                .collect(Collectors.groupingBy(
                        t -> getStringValue(t, "priority"),
                        Collectors.counting()
                ));
        response.setTasksByPriority(tasksByPriority);

        // Generate trends
        response.setTaskCompletionTrend(generateTaskCompletionTrend(tasks, request));
        response.setProductivityTrend(generateProductivityTrend(completed, request));

        // Top performers
        response.setTopPerformers(generateTopPerformers(tasks));

        // Recent tasks
        response.setRecentTasks(generateRecentTasks(tasks));

        // Activity metrics
        response.setActivityMetrics(generateActivityMetrics(tasks));

        return response;
    }

    private List<TimeSeriesData> generateTaskCompletionTrend(List<Map<String, Object>> tasks, ProductivityReportRequest request) {
        String groupBy = request.getGroupBy() != null ? request.getGroupBy() : "MONTH";
        Map<String, Long> completedByPeriod = new LinkedHashMap<>();

        tasks.stream()
                .filter(t -> "COMPLETED".equalsIgnoreCase(getStringValue(t, "status")))
                .forEach(task -> {
                    Instant completedAt = getInstantValue(task, "completedAt");
                    if (completedAt != null) {
                        String period = getPeriodLabel(completedAt, groupBy);
                        completedByPeriod.merge(period, 1L, Long::sum);
                    }
                });

        return completedByPeriod.entrySet().stream()
                .map(e -> TimeSeriesData.builder()
                        .label(e.getKey())
                        .count(e.getValue())
                        .build())
                .collect(Collectors.toList());
    }

    private List<TimeSeriesData> generateProductivityTrend(List<Map<String, Object>> completedTasks, ProductivityReportRequest request) {
        String groupBy = request.getGroupBy() != null ? request.getGroupBy() : "MONTH";
        Map<String, List<Double>> durationsByPeriod = new LinkedHashMap<>();

        completedTasks.forEach(task -> {
            Instant createdAt = getInstantValue(task, "createdAt");
            Instant completedAt = getInstantValue(task, "completedAt");
            if (createdAt != null && completedAt != null) {
                String period = getPeriodLabel(completedAt, groupBy);
                double hours = Duration.between(createdAt, completedAt).toHours();
                durationsByPeriod.computeIfAbsent(period, k -> new ArrayList<>()).add(hours);
            }
        });

        return durationsByPeriod.entrySet().stream()
                .map(e -> {
                    double avg = e.getValue().stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
                    return TimeSeriesData.builder()
                            .label(e.getKey())
                            .value(avg)
                            .build();
                })
                .collect(Collectors.toList());
    }

    private List<TopPerformer> generateTopPerformers(List<Map<String, Object>> tasks) {
        Map<Long, List<Map<String, Object>>> tasksByUser = tasks.stream()
                .filter(t -> "COMPLETED".equalsIgnoreCase(getStringValue(t, "status")))
                .collect(Collectors.groupingBy(t -> getLongValue(t, "assignedToId")));

        return tasksByUser.entrySet().stream()
                .map(e -> {
                    Long userId = e.getKey();
                    List<Map<String, Object>> userTasks = e.getValue();
                    double completionRate = (double) userTasks.size() / tasks.size() * 100;

                    return TopPerformer.builder()
                            .userId(userId)
                            .userName("User " + userId)
                            .count((long) userTasks.size())
                            .percentage(completionRate)
                            .build();
                })
                .sorted((a, b) -> Long.compare(b.getCount(), a.getCount()))
                .limit(10)
                .collect(Collectors.toList());
    }

    private List<TaskSummary> generateRecentTasks(List<Map<String, Object>> tasks) {
        return tasks.stream()
                .sorted((a, b) -> {
                    Instant aTime = getInstantValue(a, "createdAt");
                    Instant bTime = getInstantValue(b, "createdAt");
                    if (aTime == null) return 1;
                    if (bTime == null) return -1;
                    return bTime.compareTo(aTime);
                })
                .limit(10)
                .map(this::mapToTaskSummary)
                .collect(Collectors.toList());
    }

    private TaskSummary mapToTaskSummary(Map<String, Object> task) {
        Instant createdAt = getInstantValue(task, "createdAt");
        Instant completedAt = getInstantValue(task, "completedAt");
        Long durationMinutes = null;
        if (createdAt != null && completedAt != null) {
            durationMinutes = Duration.between(createdAt, completedAt).toMinutes();
        }

        return TaskSummary.builder()
                .id(getLongValue(task, "id"))
                .title(getStringValue(task, "title"))
                .status(getStringValue(task, "status"))
                .priority(getStringValue(task, "priority"))
                .assignedToUserId(getLongValue(task, "assignedToId"))
                .assignedToUserName("User " + getLongValue(task, "assignedToId"))
                .dueDate(getInstantValue(task, "dueDate"))
                .completedAt(completedAt)
                .durationMinutes(durationMinutes)
                .build();
    }

    private Map<String, Double> generateActivityMetrics(List<Map<String, Object>> tasks) {
        Map<String, Double> metrics = new HashMap<>();
        metrics.put("totalTasks", (double) tasks.size());
        metrics.put("completedTasks", (double) tasks.stream()
                .filter(t -> "COMPLETED".equalsIgnoreCase(getStringValue(t, "status")))
                .count());
        metrics.put("pendingTasks", (double) tasks.stream()
                .filter(t -> "PENDING".equalsIgnoreCase(getStringValue(t, "status")) ||
                             "IN_PROGRESS".equalsIgnoreCase(getStringValue(t, "status")))
                .count());
        metrics.put("overdueTasks", (double) tasks.stream()
                .filter(t -> {
                    Instant dueDate = getInstantValue(t, "dueDate");
                    return dueDate != null && dueDate.isBefore(Instant.now()) &&
                           !"COMPLETED".equalsIgnoreCase(getStringValue(t, "status"));
                })
                .count());
        return metrics;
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

