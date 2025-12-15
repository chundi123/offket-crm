package com.offket.dealservice.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RevenueRequest {
    @NotNull
    private BigDecimal amount;
    private String currency = "USD";
    @NotNull
    private LocalDate recognizedDate;
    private String note;
}

