package com.offket.crm.controller;

import com.offket.crm.dto.PageResponse;
import com.offket.crm.dto.audit.AuditLogResponse;
import com.offket.crm.model.AuditLog;
import com.offket.crm.service.AuditLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/audit-logs")
public class AuditLogController {

    @Autowired
    private AuditLogService auditLogService;

    @GetMapping
    public ResponseEntity<PageResponse<AuditLogResponse>> getAllAuditLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "timestamp") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        PageResponse<AuditLog> auditLogs = auditLogService.getAllAuditLogs(pageable);
        List<AuditLogResponse> responses = auditLogs.getContent().stream()
                .map(AuditLogResponse::from)
                .collect(Collectors.toList());
        
        PageResponse<AuditLogResponse> response = new PageResponse<>(
                responses,
                auditLogs.getPage(),
                auditLogs.getSize(),
                auditLogs.getTotalElements(),
                auditLogs.getTotalPages()
        );
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AuditLogResponse> getAuditLogById(@PathVariable Long id) {
        AuditLog auditLog = auditLogService.getAuditLogById(id);
        if (auditLog == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(AuditLogResponse.from(auditLog));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<PageResponse<AuditLogResponse>> getUserActions(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("timestamp").descending());
        PageResponse<AuditLog> auditLogs = auditLogService.getUserActions(userId, pageable);
        
        List<AuditLogResponse> responses = auditLogs.getContent().stream()
                .map(AuditLogResponse::from)
                .collect(Collectors.toList());
        
        PageResponse<AuditLogResponse> response = new PageResponse<>(
                responses,
                auditLogs.getPage(),
                auditLogs.getSize(),
                auditLogs.getTotalElements(),
                auditLogs.getTotalPages()
        );
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}/logins")
    public ResponseEntity<PageResponse<AuditLogResponse>> getUserLoginHistory(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("timestamp").descending());
        PageResponse<AuditLog> auditLogs = auditLogService.getUserLoginHistory(userId, pageable);
        
        List<AuditLogResponse> responses = auditLogs.getContent().stream()
                .map(AuditLogResponse::from)
                .collect(Collectors.toList());
        
        PageResponse<AuditLogResponse> response = new PageResponse<>(
                responses,
                auditLogs.getPage(),
                auditLogs.getSize(),
                auditLogs.getTotalElements(),
                auditLogs.getTotalPages()
        );
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}/all-logins")
    public ResponseEntity<List<AuditLogResponse>> getAllUserLoginLogoutEvents(@PathVariable Long userId) {
        List<AuditLog> auditLogs = auditLogService.getUserLoginLogoutEvents(userId);
        List<AuditLogResponse> responses = auditLogs.stream()
                .map(AuditLogResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/entity/{entityType}/{entityId}")
    public ResponseEntity<PageResponse<AuditLogResponse>> getEntityChangeHistory(
            @PathVariable String entityType,
            @PathVariable Long entityId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("timestamp").descending());
        PageResponse<AuditLog> auditLogs = auditLogService.getEntityChangeHistory(entityType, entityId, pageable);
        
        List<AuditLogResponse> responses = auditLogs.getContent().stream()
                .map(AuditLogResponse::from)
                .collect(Collectors.toList());
        
        PageResponse<AuditLogResponse> response = new PageResponse<>(
                responses,
                auditLogs.getPage(),
                auditLogs.getSize(),
                auditLogs.getTotalElements(),
                auditLogs.getTotalPages()
        );
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/actions/{action}")
    public ResponseEntity<PageResponse<AuditLogResponse>> getActionsByType(
            @PathVariable String action,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("timestamp").descending());
        PageResponse<AuditLog> auditLogs = auditLogService.getActionsByType(action, pageable);
        
        List<AuditLogResponse> responses = auditLogs.getContent().stream()
                .map(AuditLogResponse::from)
                .collect(Collectors.toList());
        
        PageResponse<AuditLogResponse> response = new PageResponse<>(
                responses,
                auditLogs.getPage(),
                auditLogs.getSize(),
                auditLogs.getTotalElements(),
                auditLogs.getTotalPages()
        );
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/entities/{entityType}")
    public ResponseEntity<PageResponse<AuditLogResponse>> getAuditLogsByEntityType(
            @PathVariable String entityType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("timestamp").descending());
        PageResponse<AuditLog> auditLogs = auditLogService.getAuditLogsByEntityType(entityType, pageable);
        
        List<AuditLogResponse> responses = auditLogs.getContent().stream()
                .map(AuditLogResponse::from)
                .collect(Collectors.toList());
        
        PageResponse<AuditLogResponse> response = new PageResponse<>(
                responses,
                auditLogs.getPage(),
                auditLogs.getSize(),
                auditLogs.getTotalElements(),
                auditLogs.getTotalPages()
        );
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/date-range")
    public ResponseEntity<PageResponse<AuditLogResponse>> getAuditLogsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("timestamp").descending());
        PageResponse<AuditLog> auditLogs = auditLogService.getAuditLogsByDateRange(startDate, endDate, pageable);
        
        List<AuditLogResponse> responses = auditLogs.getContent().stream()
                .map(AuditLogResponse::from)
                .collect(Collectors.toList());
        
        PageResponse<AuditLogResponse> response = new PageResponse<>(
                responses,
                auditLogs.getPage(),
                auditLogs.getSize(),
                auditLogs.getTotalElements(),
                auditLogs.getTotalPages()
        );
        
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<AuditLogResponse> createAuditLog(@RequestBody AuditLog auditLog) {
        AuditLog created = auditLogService.createAuditLog(auditLog);
        return ResponseEntity.ok(AuditLogResponse.from(created));
    }
}