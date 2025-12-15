package com.offket.dealservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DealUpdateRequest {

    @NotBlank
    @Size(max = 256)
    private String name;

    @Size(max = 256)
    private String accountName;

    @NotNull
    private BigDecimal amount;

    @Size(max = 8)
    private String currency = "USD";

    @NotNull
    private Long stageId;

    private Long ownerUserId;

    private LocalDate expectedCloseDate;

    @Size(max = 32)
    private String forecastCategory; // PIPELINE|BEST_CASE|COMMIT|CLOSED
}

