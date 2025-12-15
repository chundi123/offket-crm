package com.offket.auditservice.repository;

import com.offket.auditservice.model.AuditLog;
import com.offket.auditservice.model.AuditLogLevel;
import com.offket.auditservice.model.AuditLogType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    Page<AuditLog> findByLogType(AuditLogType logType, Pageable pageable);

    Page<AuditLog> findByLogLevel(AuditLogLevel logLevel, Pageable pageable);

    Page<AuditLog> findByUserId(Long userId, Pageable pageable);

    Page<AuditLog> findByEntityTypeAndEntityId(String entityType, Long entityId, Pageable pageable);

    Page<AuditLog> findByOrganizationId(Long organizationId, Pageable pageable);

    @Query("SELECT al FROM AuditLog al WHERE " +
           "(:logType IS NULL OR al.logType = :logType) AND " +
           "(:logLevel IS NULL OR al.logLevel = :logLevel) AND " +
           "(:userId IS NULL OR al.userId = :userId) AND " +
           "(:entityType IS NULL OR al.entityType = :entityType) AND " +
           "(:entityId IS NULL OR al.entityId = :entityId) AND " +
           "(:startDate IS NULL OR al.createdAt >= :startDate) AND " +
           "(:endDate IS NULL OR al.createdAt <= :endDate) AND " +
           "(:organizationId IS NULL OR al.organizationId = :organizationId)")
    Page<AuditLog> searchAuditLogs(
            @Param("logType") AuditLogType logType,
            @Param("logLevel") AuditLogLevel logLevel,
            @Param("userId") Long userId,
            @Param("entityType") String entityType,
            @Param("entityId") Long entityId,
            @Param("startDate") Instant startDate,
            @Param("endDate") Instant endDate,
            @Param("organizationId") Long organizationId,
            Pageable pageable
    );

    @Query("SELECT al FROM AuditLog al WHERE al.createdAt >= :startDate AND al.createdAt <= :endDate")
    List<AuditLog> findByDateRange(@Param("startDate") Instant startDate, @Param("endDate") Instant endDate);

    @Query("SELECT COUNT(al) FROM AuditLog al WHERE al.isSensitive = true")
    Long countSensitiveLogs();
}

