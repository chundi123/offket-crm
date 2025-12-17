package com.offket.crm.controller;

import com.offket.crm.dto.PageResponse;
import com.offket.crm.dto.task.TaskRequest;
import com.offket.crm.dto.task.TaskResponse;
import com.offket.crm.model.TaskStatus;
import com.offket.crm.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
@PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_SALES', 'ROLE_SALE', 'ROLE_SUPPORT', 'ROLE_SUPER_ADMIN')")
public class TaskController {

    @Autowired
    private TaskService taskService;

    // CREATE
    @PostMapping
    public ResponseEntity<Map<String, Object>> createTask(@Valid @RequestBody TaskRequest request) {
        TaskResponse response = taskService.createTask(request);
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("data", response);
        result.put("message", "Task added successfully");
        return ResponseEntity.status(201).body(result);
    }

    // GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getTaskById(@PathVariable Long id) {
        TaskResponse response = taskService.getTask(id);
        return ResponseEntity.ok(response);
    }

    // GET ALL WITH PAGINATION
    @GetMapping
    public ResponseEntity<PageResponse<TaskResponse>> getAllTasks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortDir) {
        
        Pageable pageable;
        if (sortBy != null && !sortBy.isEmpty()) {
            Sort sort = (sortDir != null && sortDir.equalsIgnoreCase("ASC")) 
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
            pageable = PageRequest.of(page, size, sort);
        } else {
            pageable = PageRequest.of(page, size);
        }
        
        PageResponse<TaskResponse> response = taskService.listTasks(pageable);
        return ResponseEntity.ok(response);
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskRequest request) {
        TaskResponse response = taskService.updateTask(id, request);
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("data", response);
        result.put("message", "Task updated successfully");
        return ResponseEntity.ok(result);
    }

    // DELETE
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_SUPER_ADMIN')")
    public ResponseEntity<Map<String, Object>> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("message", "Task deleted successfully");
        return ResponseEntity.ok(result);
    }

    // ASSIGN TASK TO USER
    @PutMapping("/{taskId}/assign/{userId}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_SUPER_ADMIN')")
    public ResponseEntity<TaskResponse> assignTask(
            @PathVariable Long taskId,
            @PathVariable Long userId) {
        TaskResponse response = taskService.assignTaskToUser(taskId, userId);
        return ResponseEntity.ok(response);
    }

    // UPDATE TASK STATUS
    @PutMapping("/{taskId}/status/{status}")
    public ResponseEntity<TaskResponse> updateTaskStatus(
            @PathVariable Long taskId,
            @PathVariable TaskStatus status) {
        TaskResponse response = taskService.updateTaskStatus(taskId, status);
        return ResponseEntity.ok(response);
    }
}