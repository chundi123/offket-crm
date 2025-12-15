package com.offket.crm.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false, exclude = {"assignedTo"})
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "tasks")
@ToString(exclude = {"assignedTo"})
public class Task extends BaseEntity {

    @Column(nullable = false)
    private String title;

    @Column(length = 1000)
    private String description;

    private LocalDateTime dueDate;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private TaskStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to_id", nullable = false)
    private User assignedTo;

    @Column(name = "related_entity_id")
    private Long relatedEntityId;

    @Enumerated(EnumType.STRING)
    @Column(name = "related_entity_type")
    private EntityType relatedEntityType;

    @Column(name = "owner_id")
    private Long ownerId;

    @Column(name = "organization_id")
    private Long organizationId;

    @Column(name = "team_id")
    private Long teamId;

    @Enumerated(EnumType.STRING)
    private Visibility visibility = Visibility.PRIVATE;

    @Column(name = "shared_with")
    private String sharedWith; // JSON array of user IDs
    
    // Getter methods for compatibility
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public LocalDateTime getDueDate() { return dueDate; }
    public TaskStatus getStatus() { return status; }
    public User getAssignedTo() { return assignedTo; }
    public TicketPriority getPriority() { return TicketPriority.MEDIUM; }
    public Long getRelatedEntityId() { return relatedEntityId; }
    public EntityType getRelatedEntityType() { return relatedEntityType; }
    public Long getOwnerId() { return ownerId; }
}