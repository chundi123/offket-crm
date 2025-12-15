package com.offket.taskservice.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "tasks", indexes = {
    @Index(name = "idx_tasks_assigned", columnList = "assignedToUserId"),
    @Index(name = "idx_tasks_status", columnList = "status"),
    @Index(name = "idx_tasks_priority", columnList = "priority"),
    @Index(name = "idx_tasks_due_date", columnList = "dueDate"),
    @Index(name = "idx_tasks_owner", columnList = "ownerId"),
    @Index(name = "idx_tasks_related", columnList = "relatedEntityType,relatedEntityId"),
    @Index(name = "idx_tasks_org", columnList = "organizationId"),
    @Index(name = "idx_tasks_team", columnList = "teamId")
})
public class Task extends BaseEntity {

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private TaskStatus status = TaskStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private TaskPriority priority = TaskPriority.MEDIUM;

    @Column(name = "due_date")
    private Instant dueDate;

    @Column(name = "start_date")
    private Instant startDate;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "assigned_to_user_id", nullable = false)
    private Long assignedToUserId;

    @Column(name = "owner_id")
    private Long ownerId;

    @Enumerated(EnumType.STRING)
    @Column(name = "related_entity_type")
    private EntityType relatedEntityType;

    @Column(name = "related_entity_id")
    private Long relatedEntityId;

    @Column(name = "organization_id")
    private Long organizationId;

    @Column(name = "team_id")
    private Long teamId;

    @Column(name = "created_by")
    private Long createdBy;

    @Column(name = "estimated_duration_minutes")
    private Integer estimatedDurationMinutes;

    @Column(name = "actual_duration_minutes")
    private Integer actualDurationMinutes;

    @Column(name = "is_recurring")
    @Builder.Default
    private Boolean isRecurring = false;

    @Column(name = "recurrence_pattern", columnDefinition = "TEXT")
    private String recurrencePattern; // JSON for recurrence rules

    @Column(name = "calendar_event_id")
    private String calendarEventId; // External calendar event ID

    @Column(name = "calendar_provider")
    @Enumerated(EnumType.STRING)
    private CalendarProvider calendarProvider;

    @Column(name = "is_synced_to_calendar")
    @Builder.Default
    private Boolean isSyncedToCalendar = false;

    @OneToMany(mappedBy = "task", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<TaskReminder> reminders = new ArrayList<>();

    @OneToMany(mappedBy = "task", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CalendarSync> calendarSyncs = new ArrayList<>();
}

