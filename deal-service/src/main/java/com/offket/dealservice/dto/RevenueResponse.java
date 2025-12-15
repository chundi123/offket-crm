package com.offket.dealservice.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class RevenueResponse {
    private Long id;
    private Long dealId;
    private BigDecimal amount;
    private String currency;
    private LocalDate recognizedDate;
    private String note;
    private Instant createdAt;
    private Instant updatedAt;
}

