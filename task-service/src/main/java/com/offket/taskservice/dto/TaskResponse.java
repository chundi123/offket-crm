package com.offket.taskservice.dto;

import com.offket.taskservice.model.CalendarProvider;
import com.offket.taskservice.model.EntityType;
import com.offket.taskservice.model.TaskPriority;
import com.offket.taskservice.model.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskResponse {

    private Long id;
    private String title;
    private String description;
    private TaskStatus status;
    private TaskPriority priority;
    private Instant dueDate;
    private Instant startDate;
    private Instant completedAt;
    private Long assignedToUserId;
    private Long ownerId;
    private EntityType relatedEntityType;
    private Long relatedEntityId;
    private Long organizationId;
    private Long teamId;
    private Long createdBy;
    private Integer estimatedDurationMinutes;
    private Integer actualDurationMinutes;
    private Boolean isRecurring;
    private String recurrencePattern;
    private String calendarEventId;
    private CalendarProvider calendarProvider;
    private Boolean isSyncedToCalendar;
    private Instant createdAt;
    private Instant updatedAt;
    
    // Computed fields
    private Boolean isOverdue;
    private Long daysUntilDue;
    private Long reminderCount;
}

