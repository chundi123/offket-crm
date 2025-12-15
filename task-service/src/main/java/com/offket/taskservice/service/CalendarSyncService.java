package com.offket.taskservice.service;

import com.offket.taskservice.model.CalendarProvider;
import com.offket.taskservice.model.Task;

public interface CalendarSyncService {

    void syncTaskToCalendar(Task task, CalendarProvider provider, Long userId);

    void updateCalendarEvent(Task task, CalendarProvider provider);

    void deleteCalendarEvent(Task task, CalendarProvider provider);

    void syncAllUserTasks(Long userId, CalendarProvider provider);

    String getAuthorizationUrl(CalendarProvider provider, Long userId);

    void handleOAuthCallback(CalendarProvider provider, String code, Long userId);
}

