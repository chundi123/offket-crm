package com.offket.crm.serviceimpl;

import com.offket.crm.dto.PageResponse;
import com.offket.crm.model.AuditLog;
import com.offket.crm.model.User;
import com.offket.crm.repository.AuditLogRepository;
import com.offket.crm.repository.UserRepository;
import com.offket.crm.service.AuditLogService;
import com.offket.crm.service.SecurityService;
import com.offket.crm.service.WebSocketNotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final SecurityService securityService;
    private final UserRepository userRepository;
    
    @Autowired(required = false)
    private WebSocketNotificationService webSocketNotificationService;

    public AuditLogServiceImpl(AuditLogRepository auditLogRepository, 
                               SecurityService securityService,
                               UserRepository userRepository) {
        this.auditLogRepository = auditLogRepository;
        this.securityService = securityService;
        this.userRepository = userRepository;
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

        AuditLog saved = auditLogRepository.save(auditLog);
        
        // Send real-time WebSocket notification for new audit log
        if (webSocketNotificationService != null) {
            try {
                webSocketNotificationService.broadcastAuditLog(saved);
            } catch (Exception e) {
                // Ignore WebSocket errors - audit logging should not fail
                org.slf4j.LoggerFactory.getLogger(AuditLogServiceImpl.class)
                    .debug("Could not send WebSocket notification for audit log: {}", e.getMessage());
            }
        }
    }

    @Override
    public PageResponse<AuditLog> getUserActions(Long userId, Pageable pageable) {
        // Validate admin context access
        User currentUser = securityService.getCurrentUser();
        Long adminContextId = securityService.getAdminContextId(currentUser);
        
        // Check if viewing own actions or if user is in admin's context
        if (!userId.equals(currentUser.getId())) {
            if (adminContextId == null) {
                // SUPER_ADMIN can view any user's actions
            } else {
                // Regular ADMIN can only view actions of users in their context
                User targetUser = userRepository.findById(userId)
                    .orElseThrow(() -> new org.springframework.security.access.AccessDeniedException("User not found"));
                Long targetUserAdminId = securityService.getAdminContextId(targetUser);
                if (!adminContextId.equals(targetUserAdminId)) {
                    throw new AccessDeniedException(
                        "Cannot view audit logs for user outside your admin context");
                }
            }
        }
        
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
        // Filter by admin context
        java.util.List<Long> adminContextUserIds = securityService.getAdminContextUserIds();
        Page<AuditLog> auditLogs;
        
        if (adminContextUserIds.isEmpty()) {
            // SUPER_ADMIN - can see all audit logs
            auditLogs = auditLogRepository.findByAction(action, pageable);
        } else {
            // Regular ADMIN - see only audit logs from their admin context
            auditLogs = auditLogRepository.findByAdminContextUserIdsAndAction(adminContextUserIds, action, pageable);
        }
        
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
        // Validate admin context access (same as getUserActions)
        User currentUser = securityService.getCurrentUser();
        Long adminContextId = securityService.getAdminContextId(currentUser);
        
        if (!userId.equals(currentUser.getId())) {
            if (adminContextId != null) {
                User targetUser = userRepository.findById(userId)
                    .orElseThrow(() -> new AccessDeniedException("User not found"));
                Long targetUserAdminId = securityService.getAdminContextId(targetUser);
                if (!adminContextId.equals(targetUserAdminId)) {
                    throw new AccessDeniedException(
                        "Cannot view login history for user outside your admin context");
                }
            }
        }
        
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
        // Filter by admin context - only show changes made by users in admin context
        java.util.List<Long> adminContextUserIds = securityService.getAdminContextUserIds();
        Page<AuditLog> auditLogs;
        
        if (adminContextUserIds.isEmpty()) {
            // SUPER_ADMIN - can see all entity changes
            auditLogs = auditLogRepository.findByEntityTypeAndEntityId(entityType, entityId, pageable);
        } else {
            // Regular ADMIN - filter to only show changes by users in their context
            Page<AuditLog> allChanges = auditLogRepository.findByEntityTypeAndEntityId(entityType, entityId, pageable);
            // Filter in memory (could be optimized with a query)
            List<AuditLog> filteredChanges = allChanges.getContent().stream()
                .filter(log -> log.getUserId() != null && adminContextUserIds.contains(log.getUserId()))
                .collect(java.util.stream.Collectors.toList());
            
            // Create a custom page response
            int start = (int) pageable.getOffset();
            int end = Math.min(start + pageable.getPageSize(), filteredChanges.size());
            List<AuditLog> paginatedChanges = start < filteredChanges.size() ? 
                filteredChanges.subList(start, end) : java.util.Collections.emptyList();
            
            return new PageResponse<>(
                paginatedChanges,
                pageable.getPageNumber(),
                pageable.getPageSize(),
                (long) filteredChanges.size(),
                (int) Math.ceil((double) filteredChanges.size() / pageable.getPageSize())
            );
        }
        
        // SUPER_ADMIN path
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
        // Filter by admin context
        java.util.List<Long> adminContextUserIds = securityService.getAdminContextUserIds();
        Page<AuditLog> auditLogs;
        
        if (adminContextUserIds.isEmpty()) {
            // SUPER_ADMIN - can see all audit logs
            auditLogs = auditLogRepository.findByEntityType(entityType, pageable);
        } else {
            // Regular ADMIN - see only audit logs from their admin context
            auditLogs = auditLogRepository.findByAdminContextUserIdsAndEntityType(adminContextUserIds, entityType, pageable);
        }
        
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
        // Filter by admin context
        java.util.List<Long> adminContextUserIds = securityService.getAdminContextUserIds();
        Page<AuditLog> auditLogs;
        
        if (adminContextUserIds.isEmpty()) {
            // SUPER_ADMIN - can see all audit logs
            auditLogs = auditLogRepository.findByTimestampBetween(startDate, endDate, pageable);
        } else {
            // Regular ADMIN - see only audit logs from their admin context
            auditLogs = auditLogRepository.findByAdminContextUserIdsAndDateRange(adminContextUserIds, startDate, endDate, pageable);
        }
        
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
        // Filter by admin context
        java.util.List<Long> adminContextUserIds = securityService.getAdminContextUserIds();
        Page<AuditLog> auditLogs;
        
        if (adminContextUserIds.isEmpty()) {
            // SUPER_ADMIN - can see all audit logs
            auditLogs = auditLogRepository.findAll(pageable);
        } else {
            // Regular ADMIN - see only audit logs from their admin context
            auditLogs = auditLogRepository.findByAdminContextUserIds(adminContextUserIds, pageable);
        }
        
        return new PageResponse<>(
                auditLogs.getContent(),
                auditLogs.getNumber(),
                auditLogs.getSize(),
                auditLogs.getTotalElements(),
                auditLogs.getTotalPages()
        );
    }
}