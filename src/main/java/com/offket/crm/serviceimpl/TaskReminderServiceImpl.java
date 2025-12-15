package com.offket.crm.serviceimpl;

import com.offket.crm.model.Task;
import com.offket.crm.service.NotificationService;
import com.offket.crm.service.TaskReminderService;
import com.offket.crm.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskReminderServiceImpl implements TaskReminderService {

    @Autowired
    private TaskService taskService;

    @Autowired
    private NotificationService notificationService;

    @Override
    public void sendTaskReminders() {
        List<Task> tasksNeedingReminders = taskService.getTasksNeedingReminders();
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
    public void scheduleTaskReminders() {
        sendTaskReminders();
    }
}