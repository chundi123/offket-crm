package com.offket.crm.serviceimpl;

import com.offket.crm.dto.PageResponse;
import com.offket.crm.dto.task.TaskRequest;
import com.offket.crm.dto.task.TaskResponse;
import com.offket.crm.model.*;
import com.offket.crm.repository.TaskRepository;
import com.offket.crm.repository.UserRepository;
import com.offket.crm.repository.LeadRepository;
import com.offket.crm.repository.DealRepository;
import com.offket.crm.repository.TicketRepository;
import com.offket.crm.service.TaskService;
import com.offket.crm.service.NotificationService;
import com.offket.crm.service.SecurityService;
import com.offket.crm.service.AuditLogService;
import com.offket.crm.util.AuditLogHelper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.access.AccessDeniedException;

import com.offket.crm.exception.ResourceNotFoundException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final LeadRepository leadRepository;
    private final DealRepository dealRepository;
    private final TicketRepository ticketRepository;
    private final NotificationService notificationService;
    private final SecurityService securityService;
    private final AuditLogService auditLogService;

    public TaskServiceImpl(TaskRepository taskRepository,
                          UserRepository userRepository,
                          LeadRepository leadRepository,
                          DealRepository dealRepository,
                          TicketRepository ticketRepository,
                          NotificationService notificationService,
                          SecurityService securityService,
                          AuditLogService auditLogService) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.leadRepository = leadRepository;
        this.dealRepository = dealRepository;
        this.ticketRepository = ticketRepository;
        this.notificationService = notificationService;
        this.securityService = securityService;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<TaskResponse> listTasks(Pageable pageable) {
        User currentUser = securityService.getCurrentUser();
        if (currentUser == null) {
            throw new AccessDeniedException("User not authenticated");
        }
        
        Page<Task> tasks;
        
        try {
            if (securityService.isAdmin(currentUser)) {
                // Admin can see all tasks - @EntityGraph will eagerly load relations
                tasks = taskRepository.findAll(pageable);
            } else {
                // Users can ONLY see tasks they created - @EntityGraph will eagerly load relations
                Long userId = currentUser.getId();
                if (userId == null) {
                    throw new IllegalStateException("User ID is null");
                }
                tasks = taskRepository.findByCreatedBy(userId, pageable);
            }
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(TaskServiceImpl.class)
                .error("Error fetching tasks: {}", e.getMessage(), e);
            throw e;
        }
        
        try {
            List<TaskResponse> taskResponses = tasks.getContent().stream()
                .filter(java.util.Objects::nonNull)
                .map(task -> {
                    try {
                        return TaskResponse.from(task);
                    } catch (Exception e) {
                        org.slf4j.LoggerFactory.getLogger(TaskServiceImpl.class)
                            .error("Error converting task to TaskResponse for task ID {}: {}", 
                                task != null ? task.getId() : "null", e.getMessage(), e);
                        return null;
                    }
                })
                .filter(java.util.Objects::nonNull)
                .collect(java.util.stream.Collectors.toList());
            
            return new PageResponse<TaskResponse>(
                taskResponses,
                tasks.getNumber(),
                tasks.getSize(),
                tasks.getTotalElements(),
                tasks.getTotalPages()
            );
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(TaskServiceImpl.class)
                .error("Error processing tasks response: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public TaskResponse getTask(Long id) {
        securityService.validateTaskAccess(id);
        Task task = getTaskById(id);
        return TaskResponse.from(task);
    }

    @Override
    @Transactional
    public TaskResponse createTask(TaskRequest taskRequest) {
        User currentUser = securityService.getCurrentUser();
        if (currentUser == null) {
            throw new AccessDeniedException("User not authenticated");
        }
        
        Task task = new Task();
        task.setTitle(taskRequest.getTitle());
        task.setDescription(taskRequest.getDescription());
        task.setDueDate(taskRequest.getDueDate());
        
        // Set status - use provided status or default to TODO
        if (taskRequest.getStatus() != null && !taskRequest.getStatus().trim().isEmpty()) {
            try {
                task.setStatus(TaskStatus.valueOf(taskRequest.getStatus().toUpperCase()));
            } catch (IllegalArgumentException e) {
                org.slf4j.LoggerFactory.getLogger(TaskServiceImpl.class)
                    .warn("Invalid task status: {}, defaulting to TODO", taskRequest.getStatus());
                task.setStatus(TaskStatus.TODO);
            }
        } else {
            task.setStatus(TaskStatus.TODO);
        }
        
        // Set assignee - admin can assign to any user in their context, others are assigned to themselves
        User assignee = currentUser; // Default to current user
        if (taskRequest.getAssignedToId() != null && securityService.isAdmin(currentUser)) {
            assignee = userRepository.findById(taskRequest.getAssignedToId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found: " + taskRequest.getAssignedToId()));
            
            // Validate that assignee is in admin's context
            if (!securityService.canAccessAdminContext(assignee.getId())) {
                throw new AccessDeniedException("Cannot assign task to user outside your admin context");
            }
        }
        task.setAssignedTo(assignee);
        
        // Set related entity if provided
        if (taskRequest.getRelatedEntityId() != null && taskRequest.getRelatedEntityType() != null) {
            task.setRelatedEntityId(taskRequest.getRelatedEntityId());
            task.setRelatedEntityType(taskRequest.getRelatedEntityType());
        }
        
        // Set createdBy to track who created the task (for access control)
        task.setCreatedBy(currentUser.getId());
        
        Task saved = taskRepository.save(task);
        
        // Log audit trail
        AuditLogHelper.logCreate("TASK", saved.getId(), saved, auditLogService, securityService);
        
        // Fetch the saved task with assignedTo eagerly loaded to avoid lazy loading issues
        Task taskWithAssignedTo = getTaskById(saved.getId());

        // Notify assigned user
        try {
            if (taskWithAssignedTo.getAssignedTo() != null && taskWithAssignedTo.getAssignedTo().getId() != null) {
                notificationService.notifyTaskAssigned(
                        taskWithAssignedTo.getAssignedTo().getId(),
                        taskWithAssignedTo.getId(),
                        taskWithAssignedTo.getTitle()
                );
            }
        } catch (Exception e) {
            // Log but don't fail task creation if notification fails
            org.slf4j.LoggerFactory.getLogger(TaskServiceImpl.class)
                .warn("Failed to send task assignment notification: {}", e.getMessage());
        }
        
        // Notify all admins if created by sales/support (not admin)
        if (!securityService.isAdmin(currentUser)) {
            String creatorName = currentUser.getUsername() != null ? currentUser.getUsername() : currentUser.getEmail();
            notificationService.notifyAdmins(
                "New Task Created",
                creatorName + " created a new task: " + taskWithAssignedTo.getTitle(),
                "TASK",
                taskWithAssignedTo.getId()
            );
        }
        
        return TaskResponse.from(taskWithAssignedTo);
    }

    @Override
    public TaskResponse updateTask(Long id, TaskRequest taskRequest) {
        securityService.validateTaskAccess(id);
        Task task = getTaskById(id);
        
        User currentUser = securityService.getCurrentUser();
        Long oldAssigneeId = task.getAssignedTo() != null ? task.getAssignedTo().getId() : null;

        // Store old task state for audit logging
        Task oldTask = new Task();
        oldTask.setId(task.getId());
        oldTask.setTitle(task.getTitle());
        oldTask.setDescription(task.getDescription());
        oldTask.setDueDate(task.getDueDate());
        oldTask.setStatus(task.getStatus());
        if (task.getAssignedTo() != null) {
            oldTask.setAssignedTo(task.getAssignedTo());
        }

        task.setTitle(taskRequest.getTitle());
        task.setDescription(taskRequest.getDescription());
        task.setDueDate(taskRequest.getDueDate());
        
        // Update status if provided
        if (taskRequest.getStatus() != null && !taskRequest.getStatus().trim().isEmpty()) {
            try {
                TaskStatus newStatus = TaskStatus.valueOf(taskRequest.getStatus());
                task.setStatus(newStatus);
            } catch (IllegalArgumentException e) {
                // Keep existing status if invalid
                org.slf4j.LoggerFactory.getLogger(TaskServiceImpl.class)
                    .warn("Invalid task status: {}", taskRequest.getStatus());
            }
        }
        
        // Only admin can re-assign tasks
        if (taskRequest.getAssignedToId() != null && securityService.isAdmin(currentUser)) {
            User assignee = userRepository.findById(taskRequest.getAssignedToId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found: " + taskRequest.getAssignedToId()));
            
            // Validate that assignee is in admin's context
            if (!securityService.canAccessAdminContext(assignee.getId())) {
                throw new AccessDeniedException("Cannot assign task to user outside your admin context");
            }
            
            task.setAssignedTo(assignee);
        }
        
        // Update related entity if provided
        if (taskRequest.getRelatedEntityId() != null && taskRequest.getRelatedEntityType() != null) {
            task.setRelatedEntityId(taskRequest.getRelatedEntityId());
            task.setRelatedEntityType(taskRequest.getRelatedEntityType());
        }
        
        Task saved = taskRepository.save(task);

        // Log audit trail
        AuditLogHelper.logUpdate("TASK", saved.getId(), oldTask, saved, auditLogService, securityService);

        // Notify assigned user if changed
        if (saved.getAssignedTo() != null && saved.getAssignedTo().getId() != null &&
            (oldAssigneeId == null || !oldAssigneeId.equals(saved.getAssignedTo().getId()))) {
            notificationService.notifyTaskAssigned(
                    saved.getAssignedTo().getId(),
                    saved.getId(),
                    saved.getTitle()
            );
        }

        return TaskResponse.from(saved);
    }

    @Override
    public void deleteTask(Long id) {
        // Only admin can delete tasks
        User currentUser = securityService.getCurrentUser();
        if (!securityService.isAdmin(currentUser)) {
            throw new AccessDeniedException("Only admin users can delete tasks");
        }
        
        securityService.validateTaskAccess(id);
        Task task = getTaskById(id);
        
        // Log audit trail before deletion
        AuditLogHelper.logDelete("TASK", id, task, auditLogService, securityService);
        
        taskRepository.deleteById(id);
    }

    @Override
    public TaskResponse updateTaskStatus(Long id, TaskStatus status) {
        securityService.validateTaskAccess(id);
        Task task = getTaskById(id);
        
        // Zoho-level operational flow: Validate status transition
        TaskStatus currentStatus = task.getStatus();
        if (!isValidTaskStatusTransition(currentStatus, status)) {
            throw new IllegalStateException(
                String.format("Invalid task status transition from %s to %s", currentStatus, status)
            );
        }
        
        task.setStatus(status);
        Task saved = taskRepository.save(task);
        
        // Zoho-level automation: Trigger workflow actions based on status
        if (TaskStatus.DONE.equals(status)) {
            // Task completed - could trigger: Update related entity, send completion notification, etc.
            if (saved.getAssignedTo() != null && saved.getAssignedTo().getId() != null) {
                notificationService.notifyTaskReminder(saved.getAssignedTo().getId(), saved.getId(), saved.getTitle());
            }
        }
        
        return TaskResponse.from(saved);
    }
    
    @Override
    public TaskResponse assignTaskToUser(Long taskId, Long userId) {
        securityService.validateTaskAccess(taskId);
        
        // Only admin can assign tasks
        User currentUser = securityService.getCurrentUser();
        if (!securityService.isAdmin(currentUser)) {
            throw new AccessDeniedException("Only admin users can assign tasks");
        }
        
        Task task = getTaskById(taskId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        task.setAssignedTo(user);
        Task saved = taskRepository.save(task);

        // 🔔 notify assignee
        notificationService.notifyTaskAssigned(
                user.getId(),
                saved.getId(),
                saved.getTitle()
        );

        return TaskResponse.from(saved);
    }
    
    // Task assignment
    @Override
    public List<Task> getTasksByAssignee(Long userId) {
        return taskRepository.findByAssignedToId(userId);
    }
    
    @Override
    public List<Task> getTasksByOwner(Long ownerId) {
        // This would require adding ownerId field to Task entity
        return taskRepository.findAll();
    }
    
    @Override
    public Map<Long, List<Task>> getTasksGroupedByAssignee() {
        List<Task> allTasks = taskRepository.findAll();
        return allTasks.stream()
                .filter(task -> task.getAssignedTo() != null)
                .collect(Collectors.groupingBy(task -> task.getAssignedTo().getId()));
    }
    
    // Due dates
    @Override
    public List<Task> getOverdueTasks() {
        LocalDateTime now = LocalDateTime.now();
        return taskRepository.findByDueDateBeforeAndStatusNot(now, TaskStatus.DONE);
    }
    
    @Override
    public List<Task> getTasksDueToday() {
        LocalDateTime startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        LocalDateTime endOfDay = startOfDay.plusDays(1);
        return taskRepository.findByDueDateBetween(startOfDay, endOfDay);
    }
    
    @Override
    public List<Task> getTasksByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return taskRepository.findByDueDateBetween(startDate, endDate);
    }
    
    @Override
    public void setTaskDueDate(Long taskId, LocalDateTime dueDate) {
        Task task = getTaskById(taskId);
        task.setDueDate(dueDate);
        taskRepository.save(task);
    }
    
    // Auto reminders
    @Override
    public void sendTaskReminders() {
        List<Task> tasksNeedingReminders = getTasksNeedingReminders();
        for (Task task : tasksNeedingReminders) {
            // Send reminder notification
            if (task.getAssignedTo() != null && task.getAssignedTo().getId() != null) {
                notificationService.notifyTaskReminder(
                        task.getAssignedTo().getId(),
                        task.getId(),
                        task.getTitle()
                );
            }
        }
    }
    
    @Override
    public List<Task> getTasksNeedingReminders() {
        // Get tasks that are due in the next 24 hours and not yet done
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime tomorrow = now.plusDays(1);
        return taskRepository.findByDueDateBetweenAndStatusNot(now, tomorrow, TaskStatus.DONE);
    }
    
    @Override
    public void scheduleTaskReminders() {
        // This would typically be called by a scheduled task
        sendTaskReminders();
    }
    
    // Mapping with Leads, Deals, Tickets
    @Override
    public TaskResponse createTaskForLead(Long leadId, TaskRequest taskRequest) {
        // Verify lead exists
        leadRepository.findById(leadId)
                .orElseThrow(() -> new EntityNotFoundException("Lead not found: " + leadId));
        
        taskRequest.setRelatedEntityId(leadId);
        taskRequest.setRelatedEntityType(EntityType.LEAD);
        return createTask(taskRequest);
    }
    
    @Override
    public TaskResponse createTaskForDeal(Long dealId, TaskRequest taskRequest) {
        // Verify deal exists
        dealRepository.findById(dealId)
                .orElseThrow(() -> new EntityNotFoundException("Deal not found: " + dealId));
        
        taskRequest.setRelatedEntityId(dealId);
        taskRequest.setRelatedEntityType(EntityType.DEAL);
        return createTask(taskRequest);
    }
    
    @Override
    public TaskResponse createTaskForTicket(Long ticketId, TaskRequest taskRequest) {
        // Verify ticket exists
        ticketRepository.findById(ticketId)
                .orElseThrow(() -> new EntityNotFoundException("Ticket not found: " + ticketId));
        
        taskRequest.setRelatedEntityId(ticketId);
        taskRequest.setRelatedEntityType(EntityType.TICKET);
        return createTask(taskRequest);
    }
    
    @Override
    public List<Task> getTasksForEntity(EntityType entityType, Long entityId) {
        return taskRepository.findByRelatedEntityTypeAndRelatedEntityId(entityType, entityId);
    }
    
    @Override
    public List<Task> getTasksForLead(Long leadId) {
        return taskRepository.findByRelatedEntityTypeAndRelatedEntityId(EntityType.LEAD, leadId);
    }
    
    @Override
    public List<Task> getTasksForDeal(Long dealId) {
        return taskRepository.findByRelatedEntityTypeAndRelatedEntityId(EntityType.DEAL, dealId);
    }
    
    @Override
    public List<Task> getTasksForTicket(Long ticketId) {
        return taskRepository.findByRelatedEntityTypeAndRelatedEntityId(EntityType.TICKET, ticketId);
    }
    
    // Additional helper methods
    @Override
    public Map<TaskStatus, Integer> getTaskCountByStatus() {
        List<Task> allTasks = taskRepository.findAll();
        return allTasks.stream()
                .collect(Collectors.groupingBy(
                        Task::getStatus,
                        Collectors.collectingAndThen(Collectors.counting(), Math::toIntExact)
                ));
    }
    
    @Override
    public List<Task> getCompletedTasks() {
        return taskRepository.findByStatus(TaskStatus.DONE);
    }
    
    @Override
    public void bulkUpdateTaskStatus(List<Long> taskIds, TaskStatus status) {
        User currentUser = securityService.getCurrentUser();
        if (!securityService.isAdmin(currentUser)) {
            throw new AccessDeniedException("Only admin users can perform bulk updates");
        }
        
        List<Task> tasks = taskRepository.findAllById(taskIds);
        for (Task task : tasks) {
            task.setStatus(status);
        }
        taskRepository.saveAll(tasks);
    }

    // Helper methods
    private Task getTaskById(Long id) {
        return taskRepository.findByIdWithAssignedTo(id)
                .orElseThrow(() -> new EntityNotFoundException("Task not found: " + id));
    }
    
    /**
     * Zoho-level operational flow: Validate task status transitions
     * Ensures proper workflow: TODO -> IN_PROGRESS -> DONE
     * CANCELLED can happen from any status except DONE
     */
    private boolean isValidTaskStatusTransition(TaskStatus current, TaskStatus newStatus) {
        // Same status is always valid
        if (current == newStatus) {
            return true;
        }
        
        // DONE tasks cannot transition to any other status
        if (current == TaskStatus.DONE) {
            return false; // Once done, cannot change status
        }
        
        // CANCELLED tasks cannot transition to any other status
        if (current == TaskStatus.CANCELLED) {
            return false; // Once cancelled, cannot change status
        }
        
        // Valid transitions
        switch (current) {
            case TODO:
                // TODO can go to IN_PROGRESS, DONE, or CANCELLED
                return newStatus == TaskStatus.IN_PROGRESS || 
                       newStatus == TaskStatus.DONE || 
                       newStatus == TaskStatus.CANCELLED;
            
            case IN_PROGRESS:
                // IN_PROGRESS can go to DONE, CANCELLED, or back to TODO
                return newStatus == TaskStatus.DONE || 
                       newStatus == TaskStatus.CANCELLED || 
                       newStatus == TaskStatus.TODO;
            
            default:
                return false;
        }
    }
}