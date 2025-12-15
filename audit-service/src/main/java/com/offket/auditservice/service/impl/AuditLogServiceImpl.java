package com.offket.auditservice.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.offket.auditservice.dto.AuditLogRequest;
import com.offket.auditservice.dto.AuditLogResponse;
import com.offket.auditservice.dto.AuditLogSearchRequest;
import com.offket.auditservice.model.AuditLog;
import com.offket.auditservice.repository.AuditLogRepository;
import com.offket.auditservice.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public AuditLogResponse createAuditLog(AuditLogRequest request) {
        log.debug("Creating audit log: type={}, action={}, userId={}", request.getLogType(), request.getAction(), request.getUserId());

        AuditLog auditLog = AuditLog.builder()
                .logType(request.getLogType())
                .logLevel(request.getLogLevel() != null ? request.getLogLevel() : com.offket.auditservice.model.AuditLogLevel.INFO)
                .userId(request.getUserId())
                .username(request.getUsername())
                .userEmail(request.getUserEmail())
                .entityType(request.getEntityType())
                .entityId(request.getEntityId())
                .action(request.getAction())
                .description(request.getDescription())
                .ipAddress(request.getIpAddress())
                .userAgent(request.getUserAgent())
                .requestId(request.getRequestId())
                .sessionId(request.getSessionId())
                .organizationId(request.getOrganizationId())
                .isSensitive(request.getIsSensitive() != null ? request.getIsSensitive() : false)
                .build();

        // Serialize old/new values and metadata
        if (request.getOldValues() != null) {
            try {
                auditLog.setOldValues(objectMapper.writeValueAsString(request.getOldValues()));
            } catch (Exception e) {
                log.error("Error serializing old values", e);
            }
        }

        if (request.getNewValues() != null) {
            try {
                auditLog.setNewValues(objectMapper.writeValueAsString(request.getNewValues()));
            } catch (Exception e) {
                log.error("Error serializing new values", e);
            }
        }

        if (request.getMetadata() != null) {
            try {
                auditLog.setMetadata(objectMapper.writeValueAsString(request.getMetadata()));
            } catch (Exception e) {
                log.error("Error serializing metadata", e);
            }
        }

        auditLog = auditLogRepository.save(auditLog);

        return mapToResponse(auditLog);
    }

    @Override
    public AuditLogResponse getAuditLog(Long id) {
        AuditLog auditLog = auditLogRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Audit log not found: " + id));
        return mapToResponse(auditLog);
    }

    @Override
    public Page<AuditLogResponse> searchAuditLogs(AuditLogSearchRequest request) {
        int page = request.getPage() != null ? request.getPage() : 0;
        int size = request.getSize() != null ? request.getSize() : 20;
        String sortBy = request.getSortBy() != null ? request.getSortBy() : "createdAt";
        Sort.Direction direction = "ASC".equalsIgnoreCase(request.getSortDirection()) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

        Page<AuditLog> logs = auditLogRepository.searchAuditLogs(
                request.getLogType(),
                request.getLogLevel(),
                request.getUserId(),
                request.getEntityType(),
                request.getEntityId(),
                request.getStartDate(),
                request.getEndDate(),
                request.getOrganizationId(),
                pageable
        );

        return logs.map(this::mapToResponse);
    }

    @Override
    @Transactional
    @Scheduled(cron = "0 0 2 * * ?") // Run daily at 2 AM
    public void deleteOldLogs(int retentionDays) {
        Instant cutoffDate = Instant.now().minusSeconds(retentionDays * 24 * 60 * 60);
        log.info("Deleting audit logs older than {} days (before {})", retentionDays, cutoffDate);
        // In production, implement soft delete or archive instead of hard delete
        // For now, this is a placeholder
    }

    private AuditLogResponse mapToResponse(AuditLog auditLog) {
        Map<String, Object> oldValues = null;
        if (auditLog.getOldValues() != null) {
            try {
                oldValues = objectMapper.readValue(auditLog.getOldValues(), new TypeReference<Map<String, Object>>() {});
            } catch (Exception e) {
                log.error("Error parsing old values", e);
            }
        }

        Map<String, Object> newValues = null;
        if (auditLog.getNewValues() != null) {
            try {
                newValues = objectMapper.readValue(auditLog.getNewValues(), new TypeReference<Map<String, Object>>() {});
            } catch (Exception e) {
                log.error("Error parsing new values", e);
            }
        }

        Map<String, Object> metadata = null;
        if (auditLog.getMetadata() != null) {
            try {
                metadata = objectMapper.readValue(auditLog.getMetadata(), new TypeReference<Map<String, Object>>() {});
            } catch (Exception e) {
                log.error("Error parsing metadata", e);
            }
        }

        return AuditLogResponse.builder()
                .id(auditLog.getId())
                .logType(auditLog.getLogType())
                .logLevel(auditLog.getLogLevel())
                .userId(auditLog.getUserId())
                .username(auditLog.getUsername())
                .userEmail(auditLog.getUserEmail())
                .entityType(auditLog.getEntityType())
                .entityId(auditLog.getEntityId())
                .action(auditLog.getAction())
                .description(auditLog.getDescription())
                .oldValues(oldValues)
                .newValues(newValues)
                .ipAddress(auditLog.getIpAddress())
                .userAgent(auditLog.getUserAgent())
                .requestId(auditLog.getRequestId())
                .sessionId(auditLog.getSessionId())
                .organizationId(auditLog.getOrganizationId())
                .metadata(metadata)
                .isSensitive(auditLog.getIsSensitive())
                .createdAt(auditLog.getCreatedAt())
                .build();
    }
}

