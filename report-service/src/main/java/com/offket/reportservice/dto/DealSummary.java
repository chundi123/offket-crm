package com.offket.reportservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DealSummary {
    private Long id;
    private String title;
    private BigDecimal amount;
    private String stage;
    private String status;
    private Long ownerId;
    private String ownerName;
    private Instant createdAt;
    private Instant expectedCloseDate;
}

