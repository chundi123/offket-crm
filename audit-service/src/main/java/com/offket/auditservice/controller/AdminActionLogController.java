package com.offket.auditservice.controller;

import com.offket.auditservice.dto.AdminActionLogRequest;
import com.offket.auditservice.dto.AdminActionLogResponse;
import com.offket.auditservice.service.AdminActionLogService;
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

@Tag(name = "Admin Action Logs", description = "Admin action tracking APIs")
@RestController
@RequestMapping("/api/audit/admin-actions")
@RequiredArgsConstructor
public class AdminActionLogController {

    private final AdminActionLogService adminActionLogService;

    @Operation(summary = "Log admin action")
    @PostMapping
    public ResponseEntity<AdminActionLogResponse> logAdminAction(@RequestBody AdminActionLogRequest request) {
        AdminActionLogResponse response = adminActionLogService.logAdminAction(request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get admin action log by ID")
    @GetMapping("/{id}")
    public ResponseEntity<AdminActionLogResponse> getAdminActionLog(@PathVariable Long id) {
        AdminActionLogResponse response = adminActionLogService.getAdminActionLog(id);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get admin actions")
    @GetMapping
    public ResponseEntity<Page<AdminActionLogResponse>> getAdminActions(
            @RequestParam(required = false) Long adminUserId,
            @RequestParam(required = false) String actionType,
            @RequestParam(required = false) String targetEntityType,
            @RequestParam(required = false) Long targetEntityId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate,
            @RequestParam(required = false) Long organizationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<AdminActionLogResponse> response = adminActionLogService.getAdminActions(
                adminUserId, actionType, targetEntityType, targetEntityId, startDate, endDate, organizationId, pageable);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get critical actions")
    @GetMapping("/critical")
    public ResponseEntity<List<AdminActionLogResponse>> getCriticalActions() {
        List<AdminActionLogResponse> response = adminActionLogService.getCriticalActions();
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get pending approvals")
    @GetMapping("/pending-approvals")
    public ResponseEntity<List<AdminActionLogResponse>> getPendingApprovals() {
        List<AdminActionLogResponse> response = adminActionLogService.getPendingApprovals();
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Approve admin action")
    @PostMapping("/{id}/approve")
    public ResponseEntity<AdminActionLogResponse> approveAction(
            @PathVariable Long id,
            @RequestParam Long approvedBy) {
        AdminActionLogResponse response = adminActionLogService.approveAction(id, approvedBy);
        return ResponseEntity.ok(response);
    }
}

