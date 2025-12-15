package com.offket.dealservice.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DealResponse {
    private Long id;
    private String name;
    private String accountName;
    private BigDecimal amount;
    private String currency;
    private Long stageId;
    private String stageName;
    private int stageOrder;
    private Long ownerUserId;
    private LocalDate expectedCloseDate;
    private String forecastCategory;
    private BigDecimal aiCloseProbability;
    private String aiReason;
    private Instant createdAt;
    private Instant updatedAt;
}

