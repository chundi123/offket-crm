package com.offket.taskservice.service;

public interface NotificationService {
    void notifyTaskReminder(Long userId, Long taskId, String taskTitle, String message);
    void notifyTaskAssigned(Long userId, Long taskId, String taskTitle);
    void notifyTaskOverdue(Long userId, Long taskId, String taskTitle);
}

