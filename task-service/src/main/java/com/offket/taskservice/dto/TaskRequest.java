package com.offket.taskservice.dto;

import com.offket.taskservice.model.EntityType;
import com.offket.taskservice.model.TaskPriority;
import com.offket.taskservice.model.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String title;

    private String description;

    private TaskStatus status;

    private TaskPriority priority;

    @NotNull(message = "Assigned user ID is required")
    private Long assignedToUserId;

    private Instant dueDate;

    private Instant startDate;

    private Long ownerId;

    private EntityType relatedEntityType;

    private Long relatedEntityId;

    private Long organizationId;

    private Long teamId;

    private Integer estimatedDurationMinutes;

    private Boolean isRecurring;

    private String recurrencePattern; // JSON string

    private Boolean syncToCalendar;
}

