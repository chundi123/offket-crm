package com.offket.reportservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductivityReportResponse {

    private Instant startDate;
    private Instant endDate;
    private Long totalTasks;
    private Long completedTasks;
    private Long pendingTasks;
    private Long overdueTasks;
    private Double completionRate;
    private Double averageTaskDurationHours;
    private Map<String, Long> tasksByStatus;
    private Map<String, Long> tasksByPriority;
    private List<TimeSeriesData> taskCompletionTrend;
    private List<TimeSeriesData> productivityTrend;
    private List<TopPerformer> topPerformers;
    private List<TaskSummary> recentTasks;
    private Map<String, Double> activityMetrics;
}

