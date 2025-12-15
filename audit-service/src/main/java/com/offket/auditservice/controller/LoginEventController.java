package com.offket.auditservice.controller;

import com.offket.auditservice.dto.LoginEventRequest;
import com.offket.auditservice.dto.LoginEventResponse;
import com.offket.auditservice.service.LoginEventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@Tag(name = "Login Events", description = "Login tracking APIs")
@RestController
@RequestMapping("/api/audit/login-events")
@RequiredArgsConstructor
public class LoginEventController {

    private final LoginEventService loginEventService;

    @Operation(summary = "Log login event")
    @PostMapping
    public ResponseEntity<LoginEventResponse> logLoginEvent(@RequestBody LoginEventRequest request) {
        LoginEventResponse response = loginEventService.logLoginEvent(request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get login event by ID")
    @GetMapping("/{id}")
    public ResponseEntity<LoginEventResponse> getLoginEvent(@PathVariable Long id) {
        LoginEventResponse response = loginEventService.getLoginEvent(id);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get login events")
    @GetMapping
    public ResponseEntity<Page<LoginEventResponse>> getLoginEvents(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate,
            @RequestParam(required = false) Long organizationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<LoginEventResponse> response = loginEventService.getLoginEvents(userId, status, startDate, endDate, organizationId, pageable);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get recent failed logins")
    @GetMapping("/failed/{userId}")
    public ResponseEntity<List<LoginEventResponse>> getRecentFailedLogins(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "24") int hours) {
        List<LoginEventResponse> response = loginEventService.getRecentFailedLogins(userId, hours);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get suspicious logins")
    @GetMapping("/suspicious")
    public ResponseEntity<List<LoginEventResponse>> getSuspiciousLogins() {
        List<LoginEventResponse> response = loginEventService.getSuspiciousLogins();
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Update logout time")
    @PutMapping("/logout/{sessionId}")
    public ResponseEntity<Void> updateLogoutTime(
            @PathVariable String sessionId,
            @RequestParam Long durationSeconds) {
        loginEventService.updateLogoutTime(sessionId, durationSeconds);
        return ResponseEntity.ok().build();
    }
}

