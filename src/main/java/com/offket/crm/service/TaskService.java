package com.offket.crm.service;

import com.offket.crm.dto.PageResponse;
import com.offket.crm.dto.task.TaskRequest;
import com.offket.crm.dto.task.TaskResponse;
import com.offket.crm.model.Task;
import com.offket.crm.model.TaskStatus;
import com.offket.crm.model.EntityType;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface TaskService {
    PageResponse<TaskResponse> listTasks(Pageable pageable);
    TaskResponse getTask(Long id);
    TaskResponse createTask(TaskRequest taskRequest);
    TaskResponse updateTask(Long id, TaskRequest taskRequest);
    void deleteTask(Long id);
    TaskResponse updateTaskStatus(Long id, TaskStatus status);
    TaskResponse assignTaskToUser(Long taskId, Long userId);
    
    // Task assignment
    List<Task> getTasksByAssignee(Long userId);
    List<Task> getTasksByOwner(Long ownerId);
    Map<Long, List<Task>> getTasksGroupedByAssignee();
    
    // Due dates
    List<Task> getOverdueTasks();
    List<Task> getTasksDueToday();
    List<Task> getTasksByDateRange(LocalDateTime startDate, LocalDateTime endDate);
    void setTaskDueDate(Long taskId, LocalDateTime dueDate);
    
    // Auto reminders
    void sendTaskReminders();
    List<Task> getTasksNeedingReminders();
    void scheduleTaskReminders();
    
    // Mapping with Leads, Deals, Tickets
    TaskResponse createTaskForLead(Long leadId, TaskRequest taskRequest);
    TaskResponse createTaskForDeal(Long dealId, TaskRequest taskRequest);
    TaskResponse createTaskForTicket(Long ticketId, TaskRequest taskRequest);
    List<Task> getTasksForEntity(EntityType entityType, Long entityId);
    List<Task> getTasksForLead(Long leadId);
    List<Task> getTasksForDeal(Long dealId);
    List<Task> getTasksForTicket(Long ticketId);
    
    // Additional helper methods
    Map<TaskStatus, Integer> getTaskCountByStatus();
    List<Task> getCompletedTasks();
    void bulkUpdateTaskStatus(List<Long> taskIds, TaskStatus status);
}