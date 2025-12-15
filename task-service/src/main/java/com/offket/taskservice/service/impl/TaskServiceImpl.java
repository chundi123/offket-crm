package com.offket.taskservice.service.impl;

import com.offket.taskservice.dto.*;
import com.offket.taskservice.exception.ResourceNotFoundException;
import com.offket.taskservice.model.*;
import com.offket.taskservice.repository.TaskReminderRepository;
import com.offket.taskservice.repository.TaskRepository;
import com.offket.taskservice.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final TaskReminderRepository reminderRepository;
    private final TaskMapper taskMapper;
    private final NotificationService notificationService;
    private final TaskReminderService reminderService;
    private final CalendarSyncService calendarSyncService;

    @Override
    @Transactional
    public TaskResponse create(TaskRequest request) {
        Task task = taskMapper.toEntity(request);
        
        // Create default reminder if due date is set
        if (request.getDueDate() != null && request.getSyncToCalendar() == null) {
            Instant reminderTime = request.getDueDate().minus(1, ChronoUnit.HOURS);
            if (reminderTime.isAfter(Instant.now())) {
                TaskReminderRequest reminderRequest = TaskReminderRequest.builder()
                        .taskId(null) // Will be set after task is saved
                        .reminderTime(reminderTime)
                        .reminderType("EMAIL")
                        .build();
                // Will be created after task save
            }
        }

        Task saved = taskRepository.save(task);

        // Create default reminder after task is saved
        if (request.getDueDate() != null) {
            Instant reminderTime = request.getDueDate().minus(1, ChronoUnit.HOURS);
            if (reminderTime.isAfter(Instant.now())) {
                TaskReminderRequest reminderRequest = TaskReminderRequest.builder()
                        .taskId(saved.getId())
                        .reminderTime(reminderTime)
                        .reminderType("EMAIL")
                        .build();
                reminderService.createReminder(reminderRequest);
            }
        }

        // Sync to calendar if requested
        if (request.getSyncToCalendar() != null && request.getSyncToCalendar()) {
            CalendarProvider provider = CalendarProvider.GOOGLE; // Default to Google
            calendarSyncService.syncTaskToCalendar(saved, provider, saved.getAssignedToUserId());
        }

        // Notify assigned user
        notificationService.notifyTaskAssigned(saved.getAssignedToUserId(), saved.getId(), saved.getTitle());

        return enrichResponse(taskMapper.toResponse(saved));
    }

    @Override
    @Transactional
    public TaskResponse update(Long id, TaskUpdateRequest request) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));

        Long oldAssignedTo = task.getAssignedToUserId();
        taskMapper.updateEntity(task, request);
        Task saved = taskRepository.save(task);

        // Notify if assignment changed
        if (request.getAssignedToUserId() != null && !request.getAssignedToUserId().equals(oldAssignedTo)) {
            notificationService.notifyTaskAssigned(saved.getAssignedToUserId(), saved.getId(), saved.getTitle());
            
            // Update calendar sync if synced
            if (saved.getIsSyncedToCalendar() != null && saved.getIsSyncedToCalendar()) {
                if (saved.getCalendarProvider() != null) {
                    calendarSyncService.updateCalendarEvent(saved, saved.getCalendarProvider());
                }
            }
        }

        return enrichResponse(taskMapper.toResponse(saved));
    }

    @Override
    public TaskResponse getById(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        return enrichResponse(taskMapper.toResponse(task));
    }

    @Override
    public Page<TaskResponse> list(TaskStatus status, TaskPriority priority,
                                   Long assignedToUserId, Long organizationId,
                                   Long teamId, String searchTerm, Pageable pageable) {
        Page<Task> tasks = taskRepository.searchTasks(
                status, priority, assignedToUserId, organizationId, teamId, searchTerm, pageable);
        return tasks.map(task -> enrichResponse(taskMapper.toResponse(task)));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        
        // Delete calendar sync if exists
        if (task.getIsSyncedToCalendar() != null && task.getIsSyncedToCalendar() && task.getCalendarProvider() != null) {
            calendarSyncService.deleteCalendarEvent(task, task.getCalendarProvider());
        }
        
        taskRepository.delete(task);
    }

    @Override
    @Transactional
    public TaskResponse complete(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));

        task.setStatus(TaskStatus.COMPLETED);
        task.setCompletedAt(Instant.now());
        if (task.getStartDate() != null && task.getEstimatedDurationMinutes() != null) {
            long actualMinutes = ChronoUnit.MINUTES.between(task.getStartDate(), Instant.now());
            task.setActualDurationMinutes((int) actualMinutes);
        }

        Task saved = taskRepository.save(task);

        // Update calendar event
        if (saved.getIsSyncedToCalendar() != null && saved.getIsSyncedToCalendar() && saved.getCalendarProvider() != null) {
            calendarSyncService.updateCalendarEvent(saved, saved.getCalendarProvider());
        }

        return enrichResponse(taskMapper.toResponse(saved));
    }

    @Override
    @Transactional
    public TaskResponse cancel(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));

        task.setStatus(TaskStatus.CANCELLED);
        Task saved = taskRepository.save(task);

        // Delete calendar event if synced
        if (saved.getIsSyncedToCalendar() != null && saved.getIsSyncedToCalendar() && saved.getCalendarProvider() != null) {
            calendarSyncService.deleteCalendarEvent(saved, saved.getCalendarProvider());
        }

        return enrichResponse(taskMapper.toResponse(saved));
    }

    @Override
    @Transactional
    public TaskResponse assignTask(TaskAssignmentRequest request) {
        Task task = taskRepository.findById(request.getTaskId())
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + request.getTaskId()));

        task.setAssignedToUserId(request.getUserId());
        Task saved = taskRepository.save(task);

        notificationService.notifyTaskAssigned(request.getUserId(), saved.getId(), saved.getTitle());

        return enrichResponse(taskMapper.toResponse(saved));
    }

    @Override
    @Transactional
    public TaskResponse reassignTask(Long taskId, Long newUserId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));

        task.setAssignedToUserId(newUserId);
        Task saved = taskRepository.save(task);

        notificationService.notifyTaskAssigned(newUserId, saved.getId(), saved.getTitle());

        return enrichResponse(taskMapper.toResponse(saved));
    }

    @Override
    public List<TaskResponse> getOverdueTasks() {
        List<Task> overdueTasks = taskRepository.findOverdueTasks(Instant.now());
        return overdueTasks.stream()
                .map(task -> enrichResponse(taskMapper.toResponse(task)))
                .collect(Collectors.toList());
    }

    @Override
    public List<TaskResponse> getTasksDueToday() {
        Instant startOfDay = Instant.now().truncatedTo(java.time.temporal.ChronoUnit.DAYS);
        Instant endOfDay = startOfDay.plus(1, ChronoUnit.DAYS);
        List<Task> tasks = taskRepository.findTasksDueBetween(startOfDay, endOfDay);
        return tasks.stream()
                .map(task -> enrichResponse(taskMapper.toResponse(task)))
                .collect(Collectors.toList());
    }

    @Override
    public List<TaskResponse> getTasksDueBetween(String startDate, String endDate) {
        Instant start = Instant.parse(startDate);
        Instant end = Instant.parse(endDate);
        List<Task> tasks = taskRepository.findTasksDueBetween(start, end);
        return tasks.stream()
                .map(task -> enrichResponse(taskMapper.toResponse(task)))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void createReminder(TaskReminderRequest request) {
        reminderService.createReminder(request);
    }

    @Override
    @Transactional
    public void syncToCalendar(Long taskId, CalendarProvider provider, Long userId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));
        calendarSyncService.syncTaskToCalendar(task, provider, userId);
    }

    @Override
    @Transactional
    public void unsyncFromCalendar(Long taskId, CalendarProvider provider) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));
        calendarSyncService.deleteCalendarEvent(task, provider);
    }

    @Override
    @Transactional
    public TaskResponse createTaskForEntity(EntityType entityType, Long entityId, TaskRequest request) {
        request.setRelatedEntityType(entityType);
        request.setRelatedEntityId(entityId);
        return create(request);
    }

    @Override
    public List<TaskResponse> getTasksForEntity(EntityType entityType, Long entityId) {
        List<Task> tasks = taskRepository.findByRelatedEntityTypeAndRelatedEntityId(entityType, entityId);
        return tasks.stream()
                .map(task -> enrichResponse(taskMapper.toResponse(task)))
                .collect(Collectors.toList());
    }

    @Override
    public Long getTaskCount(TaskStatus status) {
        return taskRepository.countByStatus(status);
    }

    @Override
    public Long getActiveTaskCountByUser(Long userId) {
        return taskRepository.countActiveTasksByUser(userId);
    }

    private TaskResponse enrichResponse(TaskResponse response) {
        Long reminderCount = reminderRepository.countByTaskId(response.getId());
        response.setReminderCount(reminderCount);
        return response;
    }
}

