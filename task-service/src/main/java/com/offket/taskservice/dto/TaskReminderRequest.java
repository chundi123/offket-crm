package com.offket.taskservice.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskReminderRequest {

    @NotNull(message = "Task ID is required")
    private Long taskId;

    @NotNull(message = "Reminder time is required")
    private Instant reminderTime;

    private String reminderType; // EMAIL, SMS, PUSH, IN_APP
}

