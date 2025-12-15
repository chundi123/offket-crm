package com.offket.taskservice.service;

import com.offket.taskservice.dto.TaskRequest;
import com.offket.taskservice.dto.TaskResponse;
import com.offket.taskservice.dto.TaskUpdateRequest;
import com.offket.taskservice.model.Task;
import com.offket.taskservice.model.TaskPriority;
import com.offket.taskservice.model.TaskStatus;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Component
public class TaskMapper {

    public Task toEntity(TaskRequest request) {
        return Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .status(request.getStatus() != null ? request.getStatus() : TaskStatus.PENDING)
                .priority(request.getPriority() != null ? request.getPriority() : TaskPriority.MEDIUM)
                .assignedToUserId(request.getAssignedToUserId())
                .dueDate(request.getDueDate())
                .startDate(request.getStartDate())
                .ownerId(request.getOwnerId())
                .relatedEntityType(request.getRelatedEntityType())
                .relatedEntityId(request.getRelatedEntityId())
                .organizationId(request.getOrganizationId())
                .teamId(request.getTeamId())
                .estimatedDurationMinutes(request.getEstimatedDurationMinutes())
                .isRecurring(request.getIsRecurring() != null ? request.getIsRecurring() : false)
                .recurrencePattern(request.getRecurrencePattern())
                .build();
    }

    public TaskResponse toResponse(Task task) {
        Boolean isOverdue = null;
        Long daysUntilDue = null;

        if (task.getDueDate() != null) {
            Instant now = Instant.now();
            if (now.isAfter(task.getDueDate()) && 
                task.getStatus() != TaskStatus.COMPLETED && 
                task.getStatus() != TaskStatus.CANCELLED) {
                isOverdue = true;
            } else if (now.isBefore(task.getDueDate())) {
                isOverdue = false;
                daysUntilDue = ChronoUnit.DAYS.between(now, task.getDueDate());
            }
        }

        return TaskResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .priority(task.getPriority())
                .dueDate(task.getDueDate())
                .startDate(task.getStartDate())
                .completedAt(task.getCompletedAt())
                .assignedToUserId(task.getAssignedToUserId())
                .ownerId(task.getOwnerId())
                .relatedEntityType(task.getRelatedEntityType())
                .relatedEntityId(task.getRelatedEntityId())
                .organizationId(task.getOrganizationId())
                .teamId(task.getTeamId())
                .createdBy(task.getCreatedBy())
                .estimatedDurationMinutes(task.getEstimatedDurationMinutes())
                .actualDurationMinutes(task.getActualDurationMinutes())
                .isRecurring(task.getIsRecurring())
                .recurrencePattern(task.getRecurrencePattern())
                .calendarEventId(task.getCalendarEventId())
                .calendarProvider(task.getCalendarProvider())
                .isSyncedToCalendar(task.getIsSyncedToCalendar())
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .isOverdue(isOverdue)
                .daysUntilDue(daysUntilDue)
                .build();
    }

    public void updateEntity(Task task, TaskUpdateRequest request) {
        if (request.getTitle() != null) task.setTitle(request.getTitle());
        if (request.getDescription() != null) task.setDescription(request.getDescription());
        if (request.getStatus() != null) task.setStatus(request.getStatus());
        if (request.getPriority() != null) task.setPriority(request.getPriority());
        if (request.getAssignedToUserId() != null) task.setAssignedToUserId(request.getAssignedToUserId());
        if (request.getDueDate() != null) task.setDueDate(request.getDueDate());
        if (request.getStartDate() != null) task.setStartDate(request.getStartDate());
        if (request.getEstimatedDurationMinutes() != null) task.setEstimatedDurationMinutes(request.getEstimatedDurationMinutes());
        if (request.getActualDurationMinutes() != null) task.setActualDurationMinutes(request.getActualDurationMinutes());
    }
}

