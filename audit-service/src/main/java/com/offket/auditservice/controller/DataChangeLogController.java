package com.offket.auditservice.controller;

import com.offket.auditservice.dto.DataChangeLogRequest;
import com.offket.auditservice.dto.DataChangeLogResponse;
import com.offket.auditservice.service.DataChangeLogService;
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

@Tag(name = "Data Change Logs", description = "Data change tracking APIs")
@RestController
@RequestMapping("/api/audit/data-changes")
@RequiredArgsConstructor
public class DataChangeLogController {

    private final DataChangeLogService dataChangeLogService;

    @Operation(summary = "Log data change")
    @PostMapping
    public ResponseEntity<DataChangeLogResponse> logDataChange(@RequestBody DataChangeLogRequest request) {
        DataChangeLogResponse response = dataChangeLogService.logDataChange(request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get data change log by ID")
    @GetMapping("/{id}")
    public ResponseEntity<DataChangeLogResponse> getDataChangeLog(@PathVariable Long id) {
        DataChangeLogResponse response = dataChangeLogService.getDataChangeLog(id);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get data change logs")
    @GetMapping
    public ResponseEntity<Page<DataChangeLogResponse>> getDataChangeLogs(
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) Long entityId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate,
            @RequestParam(required = false) Long organizationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<DataChangeLogResponse> response = dataChangeLogService.getDataChangeLogs(
                entityType, entityId, userId, action, startDate, endDate, organizationId, pageable);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get entity change history")
    @GetMapping("/history/{entityType}/{entityId}")
    public ResponseEntity<List<DataChangeLogResponse>> getEntityChangeHistory(
            @PathVariable String entityType,
            @PathVariable Long entityId) {
        List<DataChangeLogResponse> response = dataChangeLogService.getEntityChangeHistory(entityType, entityId);
        return ResponseEntity.ok(response);
    }
}

