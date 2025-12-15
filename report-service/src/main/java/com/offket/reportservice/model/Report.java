package com.offket.reportservice.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "reports", indexes = {
    @Index(name = "idx_reports_type", columnList = "reportType"),
    @Index(name = "idx_reports_user", columnList = "userId"),
    @Index(name = "idx_reports_created", columnList = "createdAt")
})
public class Report extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @Column(name = "report_type", nullable = false)
    private ReportType reportType;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "organization_id")
    private Long organizationId;

    @Column(name = "team_id")
    private Long teamId;

    @Column(name = "start_date")
    private Instant startDate;

    @Column(name = "end_date")
    private Instant endDate;

    @Column(columnDefinition = "JSON")
    private String filters; // JSON filters

    @Column(columnDefinition = "JSON")
    private String data; // Cached report data

    @Column(name = "is_scheduled")
    @Builder.Default
    private Boolean isScheduled = false;

    @Column(name = "schedule_cron")
    private String scheduleCron; // Cron expression for scheduling

    @Column(name = "last_run_at")
    private Instant lastRunAt;

    @Column(name = "next_run_at")
    private Instant nextRunAt;
}

