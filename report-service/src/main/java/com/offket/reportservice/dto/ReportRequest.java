package com.offket.reportservice.dto;

import com.offket.reportservice.model.ReportType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportRequest {

    @NotNull(message = "Report type is required")
    private ReportType reportType;

    @NotBlank(message = "Name is required")
    private String name;

    private String description;

    private Long userId;

    private Long organizationId;

    private Long teamId;

    private Instant startDate;

    private Instant endDate;

    private Map<String, Object> filters; // Filters for the report

    private Boolean isScheduled;

    private String scheduleCron;
}

