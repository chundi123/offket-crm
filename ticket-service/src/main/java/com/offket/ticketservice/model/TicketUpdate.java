package com.offket.ticketservice.model;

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
@Table(name = "ticket_updates", indexes = {
    @Index(name = "idx_updates_ticket", columnList = "ticket_id"),
    @Index(name = "idx_updates_created", columnList = "created_at")
})
public class TicketUpdate extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id", nullable = false)
    private Ticket ticket;

    @Column(nullable = false)
    private String field;

    @Column(name = "old_value", columnDefinition = "TEXT")
    private String oldValue;

    @Column(name = "new_value", columnDefinition = "TEXT")
    private String newValue;

    @Column(name = "updated_by")
    private Long updatedBy;

    @Column(name = "update_timestamp", nullable = false)
    private Instant updateTimestamp;
}

