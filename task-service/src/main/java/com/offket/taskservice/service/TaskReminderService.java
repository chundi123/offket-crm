package com.offket.taskservice.service;

import com.offket.taskservice.dto.TaskReminderRequest;
import com.offket.taskservice.model.Task;

import java.util.List;

public interface TaskReminderService {

    void createReminder(TaskReminderRequest request);

    void sendReminders();

    void sendReminderForTask(Task task);

    List<Task> getTasksNeedingReminders();

    void processReminders();
}

