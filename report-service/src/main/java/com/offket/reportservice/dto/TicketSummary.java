package com.offket.reportservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketSummary {
    private Long id;
    private String ticketNumber;
    private String subject;
    private String status;
    private String priority;
    private Long assignedToUserId;
    private String assignedToUserName;
    private Instant createdAt;
    private Instant resolvedAt;
    private Long resolutionTimeHours;
}

