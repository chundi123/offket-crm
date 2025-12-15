package com.offket.auditservice.repository;

import com.offket.auditservice.model.LoginEvent;
import com.offket.auditservice.model.LoginStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface LoginEventRepository extends JpaRepository<LoginEvent, Long> {

    Page<LoginEvent> findByUserId(Long userId, Pageable pageable);

    Page<LoginEvent> findByStatus(LoginStatus status, Pageable pageable);

    Page<LoginEvent> findByIpAddress(String ipAddress, Pageable pageable);

    List<LoginEvent> findByUserIdOrderByCreatedAtDesc(Long userId);

    java.util.Optional<LoginEvent> findBySessionId(String sessionId);

    @Query("SELECT le FROM LoginEvent le WHERE le.userId = :userId AND le.status = 'FAILED' AND le.createdAt >= :since")
    List<LoginEvent> findRecentFailedLogins(@Param("userId") Long userId, @Param("since") Instant since);

    @Query("SELECT le FROM LoginEvent le WHERE le.isSuspicious = true")
    List<LoginEvent> findSuspiciousLogins();

    @Query("SELECT le FROM LoginEvent le WHERE " +
           "(:userId IS NULL OR le.userId = :userId) AND " +
           "(:status IS NULL OR le.status = :status) AND " +
           "(:startDate IS NULL OR le.createdAt >= :startDate) AND " +
           "(:endDate IS NULL OR le.createdAt <= :endDate) AND " +
           "(:organizationId IS NULL OR le.organizationId = :organizationId)")
    Page<LoginEvent> searchLoginEvents(
            @Param("userId") Long userId,
            @Param("status") LoginStatus status,
            @Param("startDate") Instant startDate,
            @Param("endDate") Instant endDate,
            @Param("organizationId") Long organizationId,
            Pageable pageable
    );
}

