package com.offket.aiservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AutoReplyRequest {
    private Long ticketId;
    private String originalMessage;
    private String tone; // professional, friendly, formal, etc.
    private Integer maxLength;
    private Boolean includeContext;
}

