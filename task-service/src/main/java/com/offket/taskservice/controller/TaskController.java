package com.offket.taskservice.controller;

import com.offket.taskservice.dto.*;
import com.offket.taskservice.model.CalendarProvider;
import com.offket.taskservice.model.EntityType;
import com.offket.taskservice.model.TaskPriority;
import com.offket.taskservice.model.TaskStatus;
import com.offket.taskservice.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    public ResponseEntity<TaskResponse> create(@Valid @RequestBody TaskRequest request) {
        return ResponseEntity.status(201).body(taskService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody TaskUpdateRequest request) {
        return ResponseEntity.ok(taskService.update(id, request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(taskService.getById(id));
    }

    @GetMapping
    public ResponseEntity<Page<TaskResponse>> list(
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) TaskPriority priority,
            @RequestParam(required = false) Long assignedToUserId,
            @RequestParam(required = false) Long organizationId,
            @RequestParam(required = false) Long teamId,
            @RequestParam(required = false) String searchTerm,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") Sort.Direction sortDir) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDir, sortBy));
        Page<TaskResponse> tasks = taskService.list(
                status, priority, assignedToUserId, organizationId, teamId, searchTerm, pageable);
        return ResponseEntity.ok(tasks);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        taskService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/complete")
    public ResponseEntity<TaskResponse> complete(@PathVariable Long id) {
        return ResponseEntity.ok(taskService.complete(id));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<TaskResponse> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(taskService.cancel(id));
    }

    @PostMapping("/assign")
    public ResponseEntity<TaskResponse> assignTask(@Valid @RequestBody TaskAssignmentRequest request) {
        return ResponseEntity.ok(taskService.assignTask(request));
    }

    @PutMapping("/{id}/reassign/{userId}")
    public ResponseEntity<TaskResponse> reassignTask(
            @PathVariable Long id,
            @PathVariable Long userId) {
        return ResponseEntity.ok(taskService.reassignTask(id, userId));
    }

    @GetMapping("/overdue")
    public ResponseEntity<List<TaskResponse>> getOverdueTasks() {
        return ResponseEntity.ok(taskService.getOverdueTasks());
    }

    @GetMapping("/due-today")
    public ResponseEntity<List<TaskResponse>> getTasksDueToday() {
        return ResponseEntity.ok(taskService.getTasksDueToday());
    }

    @GetMapping("/due-between")
    public ResponseEntity<List<TaskResponse>> getTasksDueBetween(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        return ResponseEntity.ok(taskService.getTasksDueBetween(startDate, endDate));
    }

    @PostMapping("/reminders")
    public ResponseEntity<Void> createReminder(@Valid @RequestBody TaskReminderRequest request) {
        taskService.createReminder(request);
        return ResponseEntity.status(201).build();
    }

    @PutMapping("/{id}/sync-calendar")
    public ResponseEntity<Void> syncToCalendar(
            @PathVariable Long id,
            @RequestParam CalendarProvider provider,
            @RequestParam Long userId) {
        taskService.syncToCalendar(id, provider, userId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}/unsync-calendar")
    public ResponseEntity<Void> unsyncFromCalendar(
            @PathVariable Long id,
            @RequestParam CalendarProvider provider) {
        taskService.unsyncFromCalendar(id, provider);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/for-entity/{entityType}/{entityId}")
    public ResponseEntity<TaskResponse> createTaskForEntity(
            @PathVariable EntityType entityType,
            @PathVariable Long entityId,
            @Valid @RequestBody TaskRequest request) {
        return ResponseEntity.status(201).body(taskService.createTaskForEntity(entityType, entityId, request));
    }

    @GetMapping("/for-entity/{entityType}/{entityId}")
    public ResponseEntity<List<TaskResponse>> getTasksForEntity(
            @PathVariable EntityType entityType,
            @PathVariable Long entityId) {
        return ResponseEntity.ok(taskService.getTasksForEntity(entityType, entityId));
    }

    @GetMapping("/stats/count")
    public ResponseEntity<Long> getTaskCount(@RequestParam(required = false) TaskStatus status) {
        Long count = status != null 
                ? taskService.getTaskCount(status)
                : taskService.getTaskCount(TaskStatus.PENDING);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/stats/active/{userId}")
    public ResponseEntity<Long> getActiveTaskCountByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(taskService.getActiveTaskCountByUser(userId));
    }
}

