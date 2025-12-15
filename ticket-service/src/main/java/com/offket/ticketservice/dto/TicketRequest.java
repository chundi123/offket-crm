package com.offket.ticketservice.dto;

import com.offket.ticketservice.model.TicketPriority;
import com.offket.ticketservice.model.TicketStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketRequest {

    @NotBlank(message = "Subject is required")
    @Size(max = 255, message = "Subject must not exceed 255 characters")
    private String subject;

    private String description;

    private TicketStatus status;

    private TicketPriority priority;

    @NotNull(message = "Assigned user ID is required")
    private Long assignedToUserId;

    private Long customerId;

    private Long contactId;

    private Long queueId;

    private Instant dueDate;

    private Long dealId;

    private Long organizationId;

    private Long teamId;

    private Integer slaHours; // SLA deadline in hours from creation
}

