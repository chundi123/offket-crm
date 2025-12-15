package com.offket.taskservice.service;

import com.offket.taskservice.dto.*;
import com.offket.taskservice.model.CalendarProvider;
import com.offket.taskservice.model.EntityType;
import com.offket.taskservice.model.TaskPriority;
import com.offket.taskservice.model.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface TaskService {

    TaskResponse create(TaskRequest request);

    TaskResponse update(Long id, TaskUpdateRequest request);

    TaskResponse getById(Long id);

    Page<TaskResponse> list(TaskStatus status, TaskPriority priority,
                           Long assignedToUserId, Long organizationId,
                           Long teamId, String searchTerm, Pageable pageable);

    void delete(Long id);

    TaskResponse complete(Long id);

    TaskResponse cancel(Long id);

    // Task assignment
    TaskResponse assignTask(TaskAssignmentRequest request);

    TaskResponse reassignTask(Long taskId, Long newUserId);

    // Due dates
    List<TaskResponse> getOverdueTasks();

    List<TaskResponse> getTasksDueToday();

    List<TaskResponse> getTasksDueBetween(String startDate, String endDate);

    // Reminders
    void createReminder(TaskReminderRequest request);

    // Calendar sync
    void syncToCalendar(Long taskId, CalendarProvider provider, Long userId);

    void unsyncFromCalendar(Long taskId, CalendarProvider provider);

    // Entity mapping
    TaskResponse createTaskForEntity(EntityType entityType, Long entityId, TaskRequest request);

    List<TaskResponse> getTasksForEntity(EntityType entityType, Long entityId);

    // Statistics
    Long getTaskCount(TaskStatus status);

    Long getActiveTaskCountByUser(Long userId);
}

