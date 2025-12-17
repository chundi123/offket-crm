package com.offket.crm.repository;

import com.offket.crm.model.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    
    Page<AuditLog> findByUserId(Long userId, Pageable pageable);
    
    List<AuditLog> findByUserId(Long userId);
    
    Page<AuditLog> findByAction(String action, Pageable pageable);
    
    Page<AuditLog> findByEntityType(String entityType, Pageable pageable);
    
    List<AuditLog> findByEntityTypeAndEntityId(String entityType, Long entityId);
    
    Page<AuditLog> findByEntityTypeAndEntityId(String entityType, Long entityId, Pageable pageable);
    
    @Query("SELECT a FROM AuditLog a WHERE a.timestamp BETWEEN :startDate AND :endDate")
    List<AuditLog> findByTimestampBetween(@Param("startDate") LocalDateTime startDate, 
                                         @Param("endDate") LocalDateTime endDate);
    
    // CRITICAL FIX: Paginated version to prevent loading all records into memory
    @Query("SELECT a FROM AuditLog a WHERE a.timestamp BETWEEN :startDate AND :endDate ORDER BY a.timestamp DESC")
    Page<AuditLog> findByTimestampBetween(@Param("startDate") LocalDateTime startDate, 
                                         @Param("endDate") LocalDateTime endDate, 
                                         Pageable pageable);
    
    @Query("SELECT a FROM AuditLog a WHERE a.userId = :userId AND a.action = :action")
    List<AuditLog> findByUserIdAndAction(@Param("userId") Long userId, @Param("action") String action);
    
    @Query("SELECT a FROM AuditLog a WHERE a.userId = :userId AND a.action = :action")
    Page<AuditLog> findByUserIdAndAction(@Param("userId") Long userId, @Param("action") String action, Pageable pageable);
    
    // Admin context filtering methods
    @Query("SELECT a FROM AuditLog a WHERE a.userId IN :userIds ORDER BY a.timestamp DESC")
    Page<AuditLog> findByAdminContextUserIds(@Param("userIds") java.util.List<Long> userIds, Pageable pageable);
    
    @Query("SELECT a FROM AuditLog a WHERE a.userId IN :userIds AND a.action = :action ORDER BY a.timestamp DESC")
    Page<AuditLog> findByAdminContextUserIdsAndAction(@Param("userIds") java.util.List<Long> userIds, @Param("action") String action, Pageable pageable);
    
    @Query("SELECT a FROM AuditLog a WHERE a.userId IN :userIds AND a.entityType = :entityType ORDER BY a.timestamp DESC")
    Page<AuditLog> findByAdminContextUserIdsAndEntityType(@Param("userIds") java.util.List<Long> userIds, @Param("entityType") String entityType, Pageable pageable);
    
    @Query("SELECT a FROM AuditLog a WHERE a.userId IN :userIds AND a.timestamp BETWEEN :startDate AND :endDate ORDER BY a.timestamp DESC")
    Page<AuditLog> findByAdminContextUserIdsAndDateRange(@Param("userIds") java.util.List<Long> userIds, 
                                                          @Param("startDate") LocalDateTime startDate, 
                                                          @Param("endDate") LocalDateTime endDate, 
                                                          Pageable pageable);
    
    @Query("SELECT a FROM AuditLog a WHERE a.entityType = :entityType AND a.entityId = :entityId ORDER BY a.timestamp DESC")
    List<AuditLog> findLatestChangesForEntity(@Param("entityType") String entityType, 
                                            @Param("entityId") Long entityId);
    
    @Query("SELECT COUNT(DISTINCT a.userId) FROM AuditLog a WHERE a.action = :action AND a.timestamp >= :timestamp")
    Long countDistinctUsersByActionAndTimestampAfter(@Param("action") String action, 
                                                      @Param("timestamp") LocalDateTime timestamp);
}