package com.offket.crm.serviceimpl;

import com.offket.crm.dto.PageResponse;
import com.offket.crm.model.AuditLog;
import com.offket.crm.repository.AuditLogRepository;
import com.offket.crm.service.AuditLogService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogServiceImpl(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Override
    public void logUserAction(Long userId, String username, String action, String entityType,
                             Long entityId, String oldValue, String newValue,
                             String ipAddress, String userAgent, String sessionId) {
        AuditLog auditLog = AuditLog.builder()
                .userId(userId)
                .username(username)
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .oldValue(oldValue)
                .newValue(newValue)
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .sessionId(sessionId)
                .timestamp(LocalDateTime.now())
                .build();

        auditLogRepository.save(auditLog);
    }

    @Override
    public PageResponse<AuditLog> getUserActions(Long userId, Pageable pageable) {
        Page<AuditLog> auditLogs = auditLogRepository.findByUserId(userId, pageable);
        return new PageResponse<>(
                auditLogs.getContent(),
                auditLogs.getNumber(),
                auditLogs.getSize(),
                auditLogs.getTotalElements(),
                auditLogs.getTotalPages()
        );
    }

    @Override
    public PageResponse<AuditLog> getActionsByType(String action, Pageable pageable) {
        Page<AuditLog> auditLogs = auditLogRepository.findByAction(action, pageable);
        return new PageResponse<>(
                auditLogs.getContent(),
                auditLogs.getNumber(),
                auditLogs.getSize(),
                auditLogs.getTotalElements(),
                auditLogs.getTotalPages()
        );
    }

    @Override
    public List<AuditLog> getUserActionsByType(Long userId, String action) {
        return auditLogRepository.findByUserIdAndAction(userId, action);
    }

    @Override
    public void logUserLogin(Long userId, String username, String ipAddress,
                            String userAgent, String sessionId) {
        logUserAction(userId, username, "LOGIN", "USER", userId, null, "User logged in",
                ipAddress, userAgent, sessionId);
    }

    @Override
    public void logUserLogout(Long userId, String username, String ipAddress,
                             String userAgent, String sessionId) {
        logUserAction(userId, username, "LOGOUT", "USER", userId, "User logged in", null,
                ipAddress, userAgent, sessionId);
    }

    @Override
    public PageResponse<AuditLog> getUserLoginHistory(Long userId, Pageable pageable) {
        Page<AuditLog> loginLogs = auditLogRepository.findByUserIdAndAction(userId, "LOGIN", pageable);
        return new PageResponse<>(
                loginLogs.getContent(),
                loginLogs.getNumber(),
                loginLogs.getSize(),
                loginLogs.getTotalElements(),
                loginLogs.getTotalPages()
        );
    }

    @Override
    public List<AuditLog> getUserLoginLogoutEvents(Long userId) {
        // Create a custom query to get both LOGIN and LOGOUT events
        return auditLogRepository.findByUserId(userId).stream()
                .filter(log -> "LOGIN".equals(log.getAction()) || "LOGOUT".equals(log.getAction()))
                .sorted((a, b) -> b.getTimestamp().compareTo(a.getTimestamp()))
                .limit(100)
                .collect(Collectors.toList());
    }

    @Override
    public void logEntityChange(String entityType, Long entityId, String fieldName,
                               String oldValue, String newValue, Long userId, String username) {
        logUserAction(userId, username, "UPDATE", entityType, entityId,
                fieldName + ": " + oldValue, fieldName + ": " + newValue,
                null, null, null);
    }

    @Override
    public PageResponse<AuditLog> getEntityChangeHistory(String entityType, Long entityId, Pageable pageable) {
        Page<AuditLog> auditLogs = auditLogRepository.findByEntityTypeAndEntityId(entityType, entityId, pageable);
        return new PageResponse<>(
                auditLogs.getContent(),
                auditLogs.getNumber(),
                auditLogs.getSize(),
                auditLogs.getTotalElements(),
                auditLogs.getTotalPages()
        );
    }

    @Override
    public List<AuditLog> getLatestEntityChanges(String entityType, Long entityId, int limit) {
        List<AuditLog> changes = auditLogRepository.findLatestChangesForEntity(entityType, entityId);
        return changes.size() > limit ? changes.subList(0, limit) : changes;
    }

    @Override
    public PageResponse<AuditLog> getAuditLogsByEntityType(String entityType, Pageable pageable) {
        Page<AuditLog> auditLogs = auditLogRepository.findByEntityType(entityType, pageable);
        return new PageResponse<>(
                auditLogs.getContent(),
                auditLogs.getNumber(),
                auditLogs.getSize(),
                auditLogs.getTotalElements(),
                auditLogs.getTotalPages()
        );
    }

    /**
     * CRITICAL FIX: Database-level pagination
     * Previous implementation loaded ALL records into memory, causing OutOfMemoryError
     * Now uses proper database pagination for production safety
     */
    @Override
    @Transactional(readOnly = true)
    public PageResponse<AuditLog> getAuditLogsByDateRange(LocalDateTime startDate,
                                                         LocalDateTime endDate, Pageable pageable) {
        // Use paginated query to prevent loading all records into memory
        Page<AuditLog> auditLogs = auditLogRepository.findByTimestampBetween(startDate, endDate, pageable);
        return new PageResponse<>(
                auditLogs.getContent(),
                auditLogs.getNumber(),
                auditLogs.getSize(),
                auditLogs.getTotalElements(),
                auditLogs.getTotalPages()
        );
    }

    @Override
    public AuditLog createAuditLog(AuditLog auditLog) {
        return auditLogRepository.save(auditLog);
    }

    @Override
    public AuditLog getAuditLogById(Long id) {
        return auditLogRepository.findById(id).orElse(null);
    }

    @Override
    public PageResponse<AuditLog> getAllAuditLogs(Pageable pageable) {
        Page<AuditLog> auditLogs = auditLogRepository.findAll(pageable);
        return new PageResponse<>(
                auditLogs.getContent(),
                auditLogs.getNumber(),
                auditLogs.getSize(),
                auditLogs.getTotalElements(),
                auditLogs.getTotalPages()
        );
    }
}