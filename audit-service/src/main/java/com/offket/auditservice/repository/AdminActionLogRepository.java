package com.offket.auditservice.repository;

import com.offket.auditservice.model.AdminActionLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface AdminActionLogRepository extends JpaRepository<AdminActionLog, Long> {

    Page<AdminActionLog> findByAdminUserId(Long adminUserId, Pageable pageable);

    Page<AdminActionLog> findByActionType(String actionType, Pageable pageable);

    Page<AdminActionLog> findByTargetEntityTypeAndTargetEntityId(String targetEntityType, Long targetEntityId, Pageable pageable);

    @Query("SELECT aal FROM AdminActionLog aal WHERE aal.isCritical = true")
    List<AdminActionLog> findCriticalActions();

    @Query("SELECT aal FROM AdminActionLog aal WHERE aal.requiresApproval = true AND aal.approvedAt IS NULL")
    List<AdminActionLog> findPendingApprovals();

    @Query("SELECT aal FROM AdminActionLog aal WHERE " +
           "(:adminUserId IS NULL OR aal.adminUserId = :adminUserId) AND " +
           "(:actionType IS NULL OR aal.actionType = :actionType) AND " +
           "(:targetEntityType IS NULL OR aal.targetEntityType = :targetEntityType) AND " +
           "(:targetEntityId IS NULL OR aal.targetEntityId = :targetEntityId) AND " +
           "(:startDate IS NULL OR aal.createdAt >= :startDate) AND " +
           "(:endDate IS NULL OR aal.createdAt <= :endDate) AND " +
           "(:organizationId IS NULL OR aal.organizationId = :organizationId)")
    Page<AdminActionLog> searchAdminActions(
            @Param("adminUserId") Long adminUserId,
            @Param("actionType") String actionType,
            @Param("targetEntityType") String targetEntityType,
            @Param("targetEntityId") Long targetEntityId,
            @Param("startDate") Instant startDate,
            @Param("endDate") Instant endDate,
            @Param("organizationId") Long organizationId,
            Pageable pageable
    );
}

