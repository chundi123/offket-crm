package com.offket.ticketservice.dto;

import com.offket.ticketservice.model.SLAState;
import com.offket.ticketservice.model.TicketPriority;
import com.offket.ticketservice.model.TicketStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketResponse {

    private Long id;
    private String ticketNumber;
    private String subject;
    private String description;
    private TicketStatus status;
    private TicketPriority priority;
    private Long customerId;
    private Long contactId;
    private Long assignedToUserId;
    private Long queueId;
    private Instant dueDate;
    private Instant slaDeadline;
    private SLAState slaState;
    private Instant firstResponseAt;
    private Instant resolvedAt;
    private Instant closedAt;
    private Long dealId;
    private Long organizationId;
    private Long teamId;
    private Long createdBy;
    private Boolean escalated;
    private Integer escalationCount;
    private Long escalatedToUserId;
    private Instant createdAt;
    private Instant updatedAt;
    
    // Computed fields
    private Long remainingSlaMinutes;
    private Long commentCount;
    private Long updateCount;
}

