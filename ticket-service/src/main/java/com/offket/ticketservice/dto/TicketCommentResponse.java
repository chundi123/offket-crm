package com.offket.ticketservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketCommentResponse {

    private Long id;
    private Long ticketId;
    private String ticketNumber;
    private String comment;
    private Long commentBy;
    private Boolean isInternal;
    private Instant commentTimestamp;
    private Instant createdAt;
    private Instant updatedAt;
}

