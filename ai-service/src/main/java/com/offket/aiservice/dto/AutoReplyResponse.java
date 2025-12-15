package com.offket.aiservice.dto;

import com.offket.aiservice.model.AutoReplyStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AutoReplyResponse {
    private Long id;
    private Long ticketId;
    private String originalMessage;
    private String generatedReply;
    private AutoReplyStatus status;
    private Double confidenceScore;
    private String tone;
    private String modelVersion;
    private Boolean userApproved;
    private Instant approvedAt;
    private Instant sentAt;
    private Instant createdAt;
}

