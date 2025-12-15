package com.offket.ticketservice.dto;

import com.offket.ticketservice.model.TicketPriority;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EscalationRuleResponse {

    private Long id;
    private TicketPriority priority;
    private Integer escalationAfterMinutes;
    private Long escalateToUserId;
    private Long escalateToQueueId;
    private Boolean increasePriority;
    private Boolean isActive;
    private Long organizationId;
    private Instant createdAt;
    private Instant updatedAt;
}

