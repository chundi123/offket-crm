package com.offket.crm.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false, exclude = {"assignedTo", "customer", "contact", "deal"})
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "tickets")
@ToString(exclude = {"assignedTo", "customer", "contact", "deal"})
public class Ticket extends BaseEntity {

    @Column(name = "ticket_number", unique = true, nullable = false, length = 50)
    private String ticketNumber;

    @Column(nullable = false)
    private String subject;

    @Column(length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    private TicketStatus status;

    @Enumerated(EnumType.STRING)
    private TicketPriority priority;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Contact customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to_id", nullable = false)
    private User assignedTo;

    @Column(name = "queue_id")
    private Long queueId;

    @Column(name = "due_date")
    private LocalDateTime dueDate;

    @Column(name = "sla_deadline")
    private LocalDateTime slaDeadline;

    @Enumerated(EnumType.STRING)
    @Column(name = "sla_state")
    private SLAState slaState = SLAState.ACTIVE;

    @ManyToOne
    @JoinColumn(name = "contact_id")
    private Contact contact;

    @ManyToOne
    @JoinColumn(name = "deal_id")
    private Deal deal;

    @Column(name = "organization_id")
    private Long organizationId;

    @Column(name = "team_id")
    private Long teamId;

    @Enumerated(EnumType.STRING)
    private Visibility visibility = Visibility.PRIVATE;

    @Column(name = "shared_with")
    private String sharedWith; // JSON array of user IDs
    
    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;
    
    @Column(name = "closed_at")
    private LocalDateTime closedAt;

    // Getter methods for compatibility
    public String getSubject() { return subject; }
    public String getDescription() { return description; }
    public TicketStatus getStatus() { return status; }
    public TicketPriority getPriority() { return priority; }
    public Contact getCustomer() { return customer; }
    public User getAssignedTo() { return assignedTo; }
    public LocalDateTime getDueDate() { return dueDate; }
    public LocalDateTime getSlaDeadline() { return slaDeadline; }
    public SLAState getSlaState() { return slaState; }
    public Contact getContact() { return contact; }
    public Deal getDeal() { return deal; }
    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public LocalDateTime getClosedAt() { return closedAt; }
}