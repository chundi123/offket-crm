package com.offket.reportservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskSummary {
    private Long id;
    private String title;
    private String status;
    private String priority;
    private Long assignedToUserId;
    private String assignedToUserName;
    private Instant dueDate;
    private Instant completedAt;
    private Long durationMinutes;
}

