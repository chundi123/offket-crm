package com.offket.ticketservice.dto;

import com.offket.ticketservice.model.TicketPriority;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EscalationRuleRequest {

    @NotNull(message = "Priority is required")
    private TicketPriority priority;

    @NotNull(message = "Escalation after minutes is required")
    @Positive(message = "Escalation after minutes must be positive")
    private Integer escalationAfterMinutes;

    private Long escalateToUserId;

    private Long escalateToQueueId;

    private Boolean increasePriority;

    private Long organizationId;
}

