package com.offket.auditservice.repository;

import com.offket.auditservice.model.DataChangeLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface DataChangeLogRepository extends JpaRepository<DataChangeLog, Long> {

    Page<DataChangeLog> findByEntityTypeAndEntityId(String entityType, Long entityId, Pageable pageable);

    Page<DataChangeLog> findByUserId(Long userId, Pageable pageable);

    Page<DataChangeLog> findByAction(String action, Pageable pageable);

    List<DataChangeLog> findByEntityTypeAndEntityIdOrderByCreatedAtDesc(String entityType, Long entityId);

    @Query("SELECT dcl FROM DataChangeLog dcl WHERE " +
           "(:entityType IS NULL OR dcl.entityType = :entityType) AND " +
           "(:entityId IS NULL OR dcl.entityId = :entityId) AND " +
           "(:userId IS NULL OR dcl.userId = :userId) AND " +
           "(:action IS NULL OR dcl.action = :action) AND " +
           "(:startDate IS NULL OR dcl.createdAt >= :startDate) AND " +
           "(:endDate IS NULL OR dcl.createdAt <= :endDate) AND " +
           "(:organizationId IS NULL OR dcl.organizationId = :organizationId)")
    Page<DataChangeLog> searchDataChangeLogs(
            @Param("entityType") String entityType,
            @Param("entityId") Long entityId,
            @Param("userId") Long userId,
            @Param("action") String action,
            @Param("startDate") Instant startDate,
            @Param("endDate") Instant endDate,
            @Param("organizationId") Long organizationId,
            Pageable pageable
    );

    @Query("SELECT COUNT(dcl) FROM DataChangeLog dcl WHERE dcl.isSensitive = true")
    Long countSensitiveChanges();
}

