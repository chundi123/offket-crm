package com.offket.ticketservice.model;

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
@Table(name = "tickets", indexes = {
    @Index(name = "idx_tickets_number", columnList = "ticketNumber"),
    @Index(name = "idx_tickets_status", columnList = "status"),
    @Index(name = "idx_tickets_priority", columnList = "priority"),
    @Index(name = "idx_tickets_assigned", columnList = "assignedToUserId"),
    @Index(name = "idx_tickets_customer", columnList = "customerId"),
    @Index(name = "idx_tickets_sla_deadline", columnList = "slaDeadline"),
    @Index(name = "idx_tickets_sla_state", columnList = "slaState"),
    @Index(name = "idx_tickets_org", columnList = "organizationId"),
    @Index(name = "idx_tickets_team", columnList = "teamId")
})
public class Ticket extends BaseEntity {

    @Column(name = "ticket_number", unique = true, nullable = false, length = 50)
    private String ticketNumber;

    @Column(nullable = false)
    private String subject;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private TicketStatus status = TicketStatus.OPEN;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private TicketPriority priority = TicketPriority.MEDIUM;

    @Column(name = "customer_id")
    private Long customerId;

    @Column(name = "contact_id")
    private Long contactId;

    @Column(name = "assigned_to_user_id", nullable = false)
    private Long assignedToUserId;

    @Column(name = "queue_id")
    private Long queueId;

    @Column(name = "due_date")
    private Instant dueDate;

    @Column(name = "sla_deadline")
    private Instant slaDeadline;

    @Enumerated(EnumType.STRING)
    @Column(name = "sla_state")
    @Builder.Default
    private SLAState slaState = SLAState.ACTIVE;

    @Column(name = "first_response_at")
    private Instant firstResponseAt;

    @Column(name = "resolved_at")
    private Instant resolvedAt;

    @Column(name = "closed_at")
    private Instant closedAt;

    @Column(name = "deal_id")
    private Long dealId;

    @Column(name = "organization_id")
    private Long organizationId;

    @Column(name = "team_id")
    private Long teamId;

    @Column(name = "created_by")
    private Long createdBy;

    @Column(name = "escalated")
    @Builder.Default
    private Boolean escalated = false;

    @Column(name = "escalation_count")
    @Builder.Default
    private Integer escalationCount = 0;

    @Column(name = "escalated_to_user_id")
    private Long escalatedToUserId;

    @OneToMany(mappedBy = "ticket", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<TicketUpdate> updates = new ArrayList<>();

    @OneToMany(mappedBy = "ticket", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<TicketComment> comments = new ArrayList<>();
}

