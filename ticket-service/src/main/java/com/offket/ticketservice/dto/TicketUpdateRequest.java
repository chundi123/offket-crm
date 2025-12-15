package com.offket.ticketservice.dto;

import com.offket.ticketservice.model.TicketPriority;
import com.offket.ticketservice.model.TicketStatus;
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
public class TicketUpdateRequest {

    @Size(max = 255, message = "Subject must not exceed 255 characters")
    private String subject;

    private String description;

    private TicketStatus status;

    private TicketPriority priority;

    private Long assignedToUserId;

    private Long queueId;

    private Instant dueDate;

    private Integer slaHours;
}

