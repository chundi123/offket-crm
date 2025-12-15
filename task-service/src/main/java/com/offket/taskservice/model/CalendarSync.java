package com.offket.taskservice.model;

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
@Table(name = "calendar_syncs", indexes = {
    @Index(name = "idx_syncs_task", columnList = "task_id"),
    @Index(name = "idx_syncs_provider", columnList = "provider"),
    @Index(name = "idx_syncs_user", columnList = "userId"),
    @Index(name = "idx_syncs_event_id", columnList = "calendarEventId")
})
public class CalendarSync extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id", nullable = false)
    private Task task;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CalendarProvider provider;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "calendar_event_id", nullable = false)
    private String calendarEventId;

    @Column(name = "calendar_id")
    private String calendarId; // Calendar ID (e.g., primary, specific calendar)

    @Column(name = "sync_status", nullable = false)
    @Builder.Default
    private String syncStatus = "SYNCED"; // SYNCED, FAILED, PENDING

    @Column(name = "last_sync_at")
    private Instant lastSyncAt;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(columnDefinition = "JSON")
    private String metadata; // Additional sync metadata
}

