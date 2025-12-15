package com.offket.auditservice.controller;

import com.offket.auditservice.dto.AuditLogRequest;
import com.offket.auditservice.dto.AuditLogResponse;
import com.offket.auditservice.dto.AuditLogSearchRequest;
import com.offket.auditservice.service.AuditLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Audit Logs", description = "General audit log APIs")
@RestController
@RequestMapping("/api/audit-logs")
@RequiredArgsConstructor
public class AuditLogController {

    private final AuditLogService auditLogService;

    @Operation(summary = "Create audit log")
    @PostMapping
    public ResponseEntity<AuditLogResponse> createAuditLog(@RequestBody AuditLogRequest request) {
        AuditLogResponse response = auditLogService.createAuditLog(request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get audit log by ID")
    @GetMapping("/{id}")
    public ResponseEntity<AuditLogResponse> getAuditLog(@PathVariable Long id) {
        AuditLogResponse response = auditLogService.getAuditLog(id);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Search audit logs")
    @PostMapping("/search")
    public ResponseEntity<Page<AuditLogResponse>> searchAuditLogs(@RequestBody AuditLogSearchRequest request) {
        Page<AuditLogResponse> response = auditLogService.searchAuditLogs(request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Delete old audit logs")
    @DeleteMapping("/cleanup")
    public ResponseEntity<Void> deleteOldLogs(@RequestParam int retentionDays) {
        auditLogService.deleteOldLogs(retentionDays);
        return ResponseEntity.ok().build();
    }
}

