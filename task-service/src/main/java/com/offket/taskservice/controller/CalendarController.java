package com.offket.taskservice.controller;

import com.offket.taskservice.model.CalendarProvider;
import com.offket.taskservice.service.CalendarSyncService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/calendar")
@RequiredArgsConstructor
public class CalendarController {

    private final CalendarSyncService calendarSyncService;

    @GetMapping("/auth-url/{provider}")
    public ResponseEntity<String> getAuthorizationUrl(
            @PathVariable CalendarProvider provider,
            @RequestParam Long userId) {
        String url = calendarSyncService.getAuthorizationUrl(provider, userId);
        return ResponseEntity.ok(url);
    }

    @GetMapping("/callback/{provider}")
    public ResponseEntity<Void> handleOAuthCallback(
            @PathVariable CalendarProvider provider,
            @RequestParam String code,
            @RequestParam Long userId) {
        calendarSyncService.handleOAuthCallback(provider, code, userId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/sync-all/{provider}")
    public ResponseEntity<Void> syncAllUserTasks(
            @PathVariable CalendarProvider provider,
            @RequestParam Long userId) {
        calendarSyncService.syncAllUserTasks(userId, provider);
        return ResponseEntity.ok().build();
    }
}

