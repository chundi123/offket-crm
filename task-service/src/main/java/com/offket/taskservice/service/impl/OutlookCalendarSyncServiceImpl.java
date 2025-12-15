package com.offket.taskservice.service.impl;

import com.azure.identity.ClientSecretCredential;
import com.azure.identity.ClientSecretCredentialBuilder;
import com.microsoft.graph.authentication.TokenCredentialAuthProvider;
import com.microsoft.graph.models.Event;
import com.microsoft.graph.models.DateTimeTimeZone;
import com.microsoft.graph.requests.GraphServiceClient;
import com.offket.taskservice.model.CalendarProvider;
import com.offket.taskservice.model.CalendarSync;
import com.offket.taskservice.model.Task;
import com.offket.taskservice.repository.CalendarSyncRepository;
import com.offket.taskservice.service.CalendarSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class OutlookCalendarSyncServiceImpl implements CalendarSyncService {

    private final CalendarSyncRepository calendarSyncRepository;

    @Value("${calendar.outlook.enabled:false}")
    private boolean outlookCalendarEnabled;

    @Value("${calendar.outlook.client-id:}")
    private String clientId;

    @Value("${calendar.outlook.client-secret:}")
    private String clientSecret;

    @Value("${calendar.outlook.tenant-id:}")
    private String tenantId;

    @Override
    @Transactional
    public void syncTaskToCalendar(Task task, CalendarProvider provider, Long userId) {
        if (!outlookCalendarEnabled || provider != CalendarProvider.OUTLOOK) {
            log.warn("Outlook Calendar sync is not enabled or wrong provider");
            return;
        }

        try {
            GraphServiceClient<?> graphClient = getGraphClient();
            Event event = createEventFromTask(task);
            Event createdEvent = graphClient.me().calendar().events()
                    .buildRequest()
                    .post(event);

            CalendarSync sync = CalendarSync.builder()
                    .task(task)
                    .provider(CalendarProvider.OUTLOOK)
                    .userId(userId)
                    .calendarEventId(createdEvent.id)
                    .calendarId("calendar")
                    .syncStatus("SYNCED")
                    .lastSyncAt(Instant.now())
                    .build();

            calendarSyncRepository.save(sync);

            task.setCalendarEventId(createdEvent.id);
            task.setCalendarProvider(CalendarProvider.OUTLOOK);
            task.setIsSyncedToCalendar(true);

            log.info("Synced task {} to Outlook Calendar with event ID {}", task.getId(), createdEvent.id);
        } catch (Exception e) {
            log.error("Error syncing task to Outlook Calendar: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to sync task to Outlook Calendar", e);
        }
    }

    @Override
    @Transactional
    public void updateCalendarEvent(Task task, CalendarProvider provider) {
        Optional<CalendarSync> syncOpt = calendarSyncRepository.findByTaskIdAndProvider(task.getId(), provider);
        if (syncOpt.isEmpty()) {
            return;
        }

        CalendarSync sync = syncOpt.get();
        try {
            GraphServiceClient<?> graphClient = getGraphClient();
            Event event = createEventFromTask(task);

            graphClient.me().calendar().events(sync.getCalendarEventId())
                    .buildRequest()
                    .patch(event);

            sync.setLastSyncAt(Instant.now());
            calendarSyncRepository.save(sync);

            log.info("Updated Outlook calendar event for task {}", task.getId());
        } catch (Exception e) {
            log.error("Error updating Outlook calendar event: {}", e.getMessage(), e);
            sync.setSyncStatus("FAILED");
            sync.setErrorMessage(e.getMessage());
            calendarSyncRepository.save(sync);
        }
    }

    @Override
    @Transactional
    public void deleteCalendarEvent(Task task, CalendarProvider provider) {
        Optional<CalendarSync> syncOpt = calendarSyncRepository.findByTaskIdAndProvider(task.getId(), provider);
        if (syncOpt.isEmpty()) {
            return;
        }

        CalendarSync sync = syncOpt.get();
        try {
            GraphServiceClient<?> graphClient = getGraphClient();
            graphClient.me().calendar().events(sync.getCalendarEventId())
                    .buildRequest()
                    .delete();

            calendarSyncRepository.delete(sync);
            task.setIsSyncedToCalendar(false);
            task.setCalendarEventId(null);

            log.info("Deleted Outlook calendar event for task {}", task.getId());
        } catch (Exception e) {
            log.error("Error deleting Outlook calendar event: {}", e.getMessage(), e);
        }
    }

    @Override
    public void syncAllUserTasks(Long userId, CalendarProvider provider) {
        log.info("Syncing all tasks for user {} to Outlook", userId);
    }

    @Override
    public String getAuthorizationUrl(CalendarProvider provider, Long userId) {
        // Generate OAuth2 authorization URL for Outlook
        return String.format(
                "https://login.microsoftonline.com/%s/oauth2/v2.0/authorize?client_id=%s&response_type=code&redirect_uri=%s&scope=Calendars.ReadWrite",
                tenantId, clientId, "http://localhost:8087/oauth2/callback/outlook"
        );
    }

    @Override
    public void handleOAuthCallback(CalendarProvider provider, String code, Long userId) {
        log.info("Handling OAuth callback for Outlook");
    }

    private GraphServiceClient<?> getGraphClient() {
        ClientSecretCredential credential = new ClientSecretCredentialBuilder()
                .clientId(clientId)
                .clientSecret(clientSecret)
                .tenantId(tenantId)
                .build();

        TokenCredentialAuthProvider authProvider = new TokenCredentialAuthProvider(
                Collections.singletonList("https://graph.microsoft.com/.default"),
                credential);

        return GraphServiceClient.builder()
                .authenticationProvider(authProvider)
                .buildClient();
    }

    private Event createEventFromTask(Task task) {
        Event event = new Event();
        event.subject = task.getTitle();
        event.body = new com.microsoft.graph.models.ItemBody();
        event.body.content = task.getDescription();
        event.body.contentType = com.microsoft.graph.models.BodyType.TEXT;

        if (task.getStartDate() != null) {
            DateTimeTimeZone start = new DateTimeTimeZone();
            ZonedDateTime zonedStart = ZonedDateTime.ofInstant(task.getStartDate(), ZoneId.systemDefault());
            start.dateTime = zonedStart.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
            start.timeZone = zonedStart.getZone().getId();
            event.start = start;
        }

        if (task.getDueDate() != null) {
            DateTimeTimeZone end = new DateTimeTimeZone();
            ZonedDateTime zonedEnd = ZonedDateTime.ofInstant(task.getDueDate(), ZoneId.systemDefault());
            end.dateTime = zonedEnd.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
            end.timeZone = zonedEnd.getZone().getId();
            event.end = end;
        }

        return event;
    }
}

