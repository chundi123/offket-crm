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
@Table(name = "ticket_comments", indexes = {
    @Index(name = "idx_comments_ticket", columnList = "ticket_id"),
    @Index(name = "idx_comments_created", columnList = "created_at")
})
public class TicketComment extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id", nullable = false)
    private Ticket ticket;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String comment;

    @Column(name = "comment_by")
    private Long commentBy;

    @Column(name = "is_internal")
    @Builder.Default
    private Boolean isInternal = false;

    @Column(name = "comment_timestamp", nullable = false)
    private Instant commentTimestamp;
}

