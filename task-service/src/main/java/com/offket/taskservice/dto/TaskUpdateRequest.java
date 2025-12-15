package com.offket.taskservice.dto;

import com.offket.taskservice.model.TaskPriority;
import com.offket.taskservice.model.TaskStatus;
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
public class TaskUpdateRequest {

    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String title;

    private String description;

    private TaskStatus status;

    private TaskPriority priority;

    private Long assignedToUserId;

    private Instant dueDate;

    private Instant startDate;

    private Integer estimatedDurationMinutes;

    private Integer actualDurationMinutes;
}

