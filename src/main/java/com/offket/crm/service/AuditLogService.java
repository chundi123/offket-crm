package com.offket.crm.service;

import com.offket.crm.dto.PageResponse;
import com.offket.crm.model.AuditLog;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface AuditLogService {
    
    // User actions tracking
    void logUserAction(Long userId, String username, String action, String entityType, 
                      Long entityId, String oldValue, String newValue, 
                      String ipAddress, String userAgent, String sessionId);
    
    PageResponse<AuditLog> getUserActions(Long userId, Pageable pageable);
    
    PageResponse<AuditLog> getActionsByType(String action, Pageable pageable);
    
    List<AuditLog> getUserActionsByType(Long userId, String action);
    
    // Login history
    void logUserLogin(Long userId, String username, String ipAddress, 
                     String userAgent, String sessionId);
    
    void logUserLogout(Long userId, String username, String ipAddress, 
                      String userAgent, String sessionId);
    
    PageResponse<AuditLog> getUserLoginHistory(Long userId, Pageable pageable);
    
    List<AuditLog> getUserLoginLogoutEvents(Long userId);
    
    // Entity change history APIs
    void logEntityChange(String entityType, Long entityId, String fieldName, 
                        String oldValue, String newValue, Long userId, String username);
    
    PageResponse<AuditLog> getEntityChangeHistory(String entityType, Long entityId, Pageable pageable);
    
    List<AuditLog> getLatestEntityChanges(String entityType, Long entityId, int limit);
    
    PageResponse<AuditLog> getAuditLogsByEntityType(String entityType, Pageable pageable);
    
    PageResponse<AuditLog> getAuditLogsByDateRange(LocalDateTime startDate, 
                                                  LocalDateTime endDate, Pageable pageable);
    
    // General audit log operations
    AuditLog createAuditLog(AuditLog auditLog);
    
    AuditLog getAuditLogById(Long id);
    
    PageResponse<AuditLog> getAllAuditLogs(Pageable pageable);
}