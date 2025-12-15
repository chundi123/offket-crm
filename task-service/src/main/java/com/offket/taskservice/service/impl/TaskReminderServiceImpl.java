package com.offket.taskservice.service.impl;

import com.offket.taskservice.dto.TaskReminderRequest;
import com.offket.taskservice.exception.ResourceNotFoundException;
import com.offket.taskservice.model.ReminderStatus;
import com.offket.taskservice.model.Task;
import com.offket.taskservice.model.TaskReminder;
import com.offket.taskservice.model.TaskStatus;
import com.offket.taskservice.repository.TaskReminderRepository;
import com.offket.taskservice.repository.TaskRepository;
import com.offket.taskservice.service.EmailService;
import com.offket.taskservice.service.NotificationService;
import com.offket.taskservice.service.TaskReminderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskReminderServiceImpl implements TaskReminderService {

    private final TaskReminderRepository reminderRepository;
    private final TaskRepository taskRepository;
    private final EmailService emailService;
    private final NotificationService notificationService;

    @Value("${reminders.enabled:true}")
    private boolean remindersEnabled;

    @Value("${reminders.default-reminder-minutes:60}")
    private int defaultReminderMinutes;

    @Override
    @Transactional
    public void createReminder(TaskReminderRequest request) {
        Task task = taskRepository.findById(request.getTaskId())
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + request.getTaskId()));

        TaskReminder reminder = TaskReminder.builder()
                .task(task)
                .reminderTime(request.getReminderTime())
                .reminderType(request.getReminderType() != null ? request.getReminderType() : "EMAIL")
                .status(ReminderStatus.PENDING)
                .build();

        reminderRepository.save(reminder);
        log.info("Created reminder for task {} at {}", task.getId(), request.getReminderTime());
    }

    @Override
    @Transactional
    public void sendReminders() {
        if (!remindersEnabled) {
            return;
        }

        Instant now = Instant.now();
        List<TaskReminder> pendingReminders = reminderRepository.findPendingRemindersDue(now);

        log.info("Processing {} pending reminders", pendingReminders.size());

        for (TaskReminder reminder : pendingReminders) {
            try {
                sendReminderForTask(reminder.getTask());
                reminder.setStatus(ReminderStatus.SENT);
                reminder.setSentAt(Instant.now());
                reminderRepository.save(reminder);
            } catch (Exception e) {
                log.error("Error sending reminder for task {}: {}", 
                        reminder.getTask().getId(), e.getMessage(), e);
                reminder.setStatus(ReminderStatus.FAILED);
                reminder.setErrorMessage(e.getMessage());
                reminder.setRetryCount(reminder.getRetryCount() + 1);
                reminderRepository.save(reminder);
            }
        }
    }

    @Override
    @Transactional
    public void sendReminderForTask(Task task) {
        if (task.getStatus() == TaskStatus.COMPLETED || task.getStatus() == TaskStatus.CANCELLED) {
            log.debug("Skipping reminder for completed/cancelled task {}", task.getId());
            return;
        }

        String subject = "Task Reminder: " + task.getTitle();
        StringBuilder message = new StringBuilder();
        message.append("You have a task reminder:\n\n");
        message.append("Task: ").append(task.getTitle()).append("\n");
        if (task.getDescription() != null) {
            message.append("Description: ").append(task.getDescription()).append("\n");
        }
        if (task.getDueDate() != null) {
            long hoursUntilDue = ChronoUnit.HOURS.between(Instant.now(), task.getDueDate());
            if (hoursUntilDue > 0) {
                message.append("Due in: ").append(hoursUntilDue).append(" hours\n");
            } else {
                message.append("OVERDUE!\n");
            }
        }
        message.append("\nPriority: ").append(task.getPriority()).append("\n");

        // Send email notification
        if (task.getAssignedToUserId() != null) {
            notificationService.notifyTaskReminder(
                    task.getAssignedToUserId(),
                    task.getId(),
                    task.getTitle(),
                    message.toString()
            );
        }

        log.info("Sent reminder for task {}", task.getId());
    }

    @Override
    public List<Task> getTasksNeedingReminders() {
        Instant now = Instant.now();
        Instant reminderWindow = now.plus(defaultReminderMinutes, ChronoUnit.MINUTES);

        return taskRepository.findTasksDueBetween(now, reminderWindow).stream()
                .filter(t -> t.getStatus() != TaskStatus.COMPLETED && 
                            t.getStatus() != TaskStatus.CANCELLED)
                .toList();
    }

    @Override
    @Scheduled(fixedRateString = "${reminders.check-interval-ms:300000}")
    public void processReminders() {
        if (!remindersEnabled) {
            return;
        }
        log.debug("Running scheduled reminder check");
        sendReminders();
    }
}

