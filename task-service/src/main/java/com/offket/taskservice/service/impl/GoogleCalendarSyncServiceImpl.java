package com.offket.taskservice.service.impl;

import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp;
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.store.FileDataStoreFactory;
import com.google.api.services.calendar.Calendar;
import com.google.api.services.calendar.CalendarScopes;
import com.google.api.services.calendar.model.Event;
import com.google.api.services.calendar.model.EventDateTime;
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

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.security.GeneralSecurityException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class GoogleCalendarSyncServiceImpl implements CalendarSyncService {

    private static final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();
    private static final List<String> SCOPES = Collections.singletonList(CalendarScopes.CALENDAR);
    private static final String TOKENS_DIRECTORY_PATH = "tokens";

    private final CalendarSyncRepository calendarSyncRepository;

    @Value("${calendar.google.enabled:false}")
    private boolean googleCalendarEnabled;

    @Value("${calendar.google.client-id:}")
    private String clientId;

    @Value("${calendar.google.client-secret:}")
    private String clientSecret;

    @Value("${calendar.google.redirect-uri:}")
    private String redirectUri;

    @Override
    @Transactional
    public void syncTaskToCalendar(Task task, CalendarProvider provider, Long userId) {
        if (!googleCalendarEnabled || provider != CalendarProvider.GOOGLE) {
            log.warn("Google Calendar sync is not enabled or wrong provider");
            return;
        }

        try {
            Calendar service = getCalendarService(userId);
            Event event = createEventFromTask(task);
            Event createdEvent = service.events().insert("primary", event).execute();

            CalendarSync sync = CalendarSync.builder()
                    .task(task)
                    .provider(CalendarProvider.GOOGLE)
                    .userId(userId)
                    .calendarEventId(createdEvent.getId())
                    .calendarId("primary")
                    .syncStatus("SYNCED")
                    .lastSyncAt(Instant.now())
                    .build();

            calendarSyncRepository.save(sync);

            task.setCalendarEventId(createdEvent.getId());
            task.setCalendarProvider(CalendarProvider.GOOGLE);
            task.setIsSyncedToCalendar(true);

            log.info("Synced task {} to Google Calendar with event ID {}", task.getId(), createdEvent.getId());
        } catch (Exception e) {
            log.error("Error syncing task to Google Calendar: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to sync task to Google Calendar", e);
        }
    }

    @Override
    @Transactional
    public void updateCalendarEvent(Task task, CalendarProvider provider) {
        Optional<CalendarSync> syncOpt = calendarSyncRepository.findByTaskIdAndProvider(task.getId(), provider);
        if (syncOpt.isEmpty()) {
            log.warn("No calendar sync found for task {} and provider {}", task.getId(), provider);
            return;
        }

        CalendarSync sync = syncOpt.get();
        try {
            Calendar service = getCalendarService(sync.getUserId());
            Event event = createEventFromTask(task);
            event.setId(sync.getCalendarEventId());

            service.events().update(sync.getCalendarId(), sync.getCalendarEventId(), event).execute();
            sync.setLastSyncAt(Instant.now());
            calendarSyncRepository.save(sync);

            log.info("Updated calendar event for task {}", task.getId());
        } catch (Exception e) {
            log.error("Error updating calendar event: {}", e.getMessage(), e);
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
            Calendar service = getCalendarService(sync.getUserId());
            service.events().delete(sync.getCalendarId(), sync.getCalendarEventId()).execute();
            calendarSyncRepository.delete(sync);

            task.setIsSyncedToCalendar(false);
            task.setCalendarEventId(null);

            log.info("Deleted calendar event for task {}", task.getId());
        } catch (Exception e) {
            log.error("Error deleting calendar event: {}", e.getMessage(), e);
        }
    }

    @Override
    public void syncAllUserTasks(Long userId, CalendarProvider provider) {
        // Implementation for syncing all user tasks
        log.info("Syncing all tasks for user {} to {}", userId, provider);
    }

    @Override
    public String getAuthorizationUrl(CalendarProvider provider, Long userId) {
        if (provider != CalendarProvider.GOOGLE) {
            throw new UnsupportedOperationException("Only Google Calendar is supported");
        }

        try {
            GoogleAuthorizationCodeFlow flow = getFlow();
            return flow.newAuthorizationUrl().setRedirectUri(redirectUri).build();
        } catch (Exception e) {
            log.error("Error generating authorization URL: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to generate authorization URL", e);
        }
    }

    @Override
    public void handleOAuthCallback(CalendarProvider provider, String code, Long userId) {
        // Handle OAuth callback and store credentials
        log.info("Handling OAuth callback for user {} and provider {}", userId, provider);
    }

    private Calendar getCalendarService(Long userId) throws IOException, GeneralSecurityException {
        final NetHttpTransport HTTP_TRANSPORT = GoogleNetHttpTransport.newTrustedTransport();
        Credential credential = getCredentials(HTTP_TRANSPORT, userId);
        return new Calendar.Builder(HTTP_TRANSPORT, JSON_FACTORY, credential)
                .setApplicationName("Offket CRM")
                .build();
    }

    private Event createEventFromTask(Task task) {
        Event event = new Event();
        event.setSummary(task.getTitle());
        event.setDescription(task.getDescription());

        if (task.getStartDate() != null) {
            ZonedDateTime start = ZonedDateTime.ofInstant(task.getStartDate(), ZoneId.systemDefault());
            EventDateTime startDateTime = new EventDateTime()
                    .setDateTime(new com.google.api.client.util.DateTime(start.toInstant().toEpochMilli()))
                    .setTimeZone(start.getZone().getId());
            event.setStart(startDateTime);
        }

        if (task.getDueDate() != null) {
            ZonedDateTime end = ZonedDateTime.ofInstant(task.getDueDate(), ZoneId.systemDefault());
            EventDateTime endDateTime = new EventDateTime()
                    .setDateTime(new com.google.api.client.util.DateTime(end.toInstant().toEpochMilli()))
                    .setTimeZone(end.getZone().getId());
            event.setEnd(endDateTime);
        }

        return event;
    }

    private Credential getCredentials(final NetHttpTransport HTTP_TRANSPORT, Long userId)
            throws IOException, GeneralSecurityException {
        GoogleAuthorizationCodeFlow flow = getFlow();
        LocalServerReceiver receiver = new LocalServerReceiver.Builder().setPort(8888).build();
        return new AuthorizationCodeInstalledApp(flow, receiver)
                .authorize(String.valueOf(userId));
    }

    private GoogleAuthorizationCodeFlow getFlow() throws IOException, GeneralSecurityException {
        InputStream in = GoogleCalendarSyncServiceImpl.class.getResourceAsStream("/credentials.json");
        if (in == null) {
            throw new FileNotFoundException("Resource not found: /credentials.json");
        }
        GoogleClientSecrets clientSecrets = GoogleClientSecrets.load(JSON_FACTORY, new InputStreamReader(in));

        return new GoogleAuthorizationCodeFlow.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                JSON_FACTORY,
                clientSecrets,
                SCOPES)
                .setDataStoreFactory(new FileDataStoreFactory(new java.io.File(TOKENS_DIRECTORY_PATH)))
                .setAccessType("offline")
                .build();
    }
}

