package com.offket.ticketservice.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Duration;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "escalation_rules", indexes = {
    @Index(name = "idx_escalation_priority", columnList = "priority"),
    @Index(name = "idx_escalation_active", columnList = "isActive")
})
public class EscalationRule extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TicketPriority priority;

    @Column(name = "escalation_after_minutes", nullable = false)
    private Integer escalationAfterMinutes;

    @Column(name = "escalate_to_user_id")
    private Long escalateToUserId;

    @Column(name = "escalate_to_queue_id")
    private Long escalateToQueueId;

    @Column(name = "increase_priority")
    @Builder.Default
    private Boolean increasePriority = true;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "organization_id")
    private Long organizationId;
}

