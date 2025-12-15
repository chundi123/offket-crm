package com.offket.taskservice.service.impl;

import com.offket.taskservice.service.EmailService;
import com.offket.taskservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final EmailService emailService;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Override
    public void notifyTaskReminder(Long userId, Long taskId, String taskTitle, String message) {
        String subject = "Task Reminder: " + taskTitle;
        emailService.sendTaskEmail(String.valueOf(userId), subject, message);

        // Publish to Kafka for in-app notifications
        Map<String, Object> event = new HashMap<>();
        event.put("eventType", "task.reminder");
        event.put("userId", userId);
        event.put("taskId", taskId);
        event.put("taskTitle", taskTitle);
        kafkaTemplate.send("crm.tasks.events", event.toString());
    }

    @Override
    public void notifyTaskAssigned(Long userId, Long taskId, String taskTitle) {
        String subject = "New Task Assigned: " + taskTitle;
        String message = "A new task has been assigned to you: " + taskTitle;
        emailService.sendTaskEmail(String.valueOf(userId), subject, message);

        Map<String, Object> event = new HashMap<>();
        event.put("eventType", "task.assigned");
        event.put("userId", userId);
        event.put("taskId", taskId);
        event.put("taskTitle", taskTitle);
        kafkaTemplate.send("crm.tasks.events", event.toString());
    }

    @Override
    public void notifyTaskOverdue(Long userId, Long taskId, String taskTitle) {
        String subject = "Overdue Task: " + taskTitle;
        String message = "The following task is overdue: " + taskTitle;
        emailService.sendTaskEmail(String.valueOf(userId), subject, message);

        Map<String, Object> event = new HashMap<>();
        event.put("eventType", "task.overdue");
        event.put("userId", userId);
        event.put("taskId", taskId);
        event.put("taskTitle", taskTitle);
        kafkaTemplate.send("crm.tasks.events", event.toString());
    }
}

