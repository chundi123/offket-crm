package com.offket.crm.service;

import org.springframework.scheduling.annotation.Scheduled;

public interface TaskReminderService {
    
    /**
     * Send reminders for tasks that are due soon
     */
    void sendTaskReminders();
    
    /**
     * Scheduled method to run task reminders every hour
     */
    @Scheduled(cron = "0 0 * * * *") // Run at the start of every hour
    void scheduleTaskReminders();
}