package com.offket.reportservice.repository;

import com.offket.reportservice.model.Report;
import com.offket.reportservice.model.ReportType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface ReportRepository extends JpaRepository<Report, Long> {

    Page<Report> findByUserId(Long userId, Pageable pageable);

    Page<Report> findByOrganizationId(Long organizationId, Pageable pageable);

    Page<Report> findByReportType(ReportType reportType, Pageable pageable);

    List<Report> findByIsScheduledTrue();

    @Query("SELECT r FROM Report r WHERE r.nextRunAt <= :now AND r.isScheduled = true")
    List<Report> findScheduledReportsDue(@Param("now") Instant now);

    @Query("SELECT r FROM Report r WHERE " +
           "(:reportType IS NULL OR r.reportType = :reportType) AND " +
           "(:userId IS NULL OR r.userId = :userId) AND " +
           "(:organizationId IS NULL OR r.organizationId = :organizationId)")
    Page<Report> searchReports(
            @Param("reportType") ReportType reportType,
            @Param("userId") Long userId,
            @Param("organizationId") Long organizationId,
            Pageable pageable
    );
}

