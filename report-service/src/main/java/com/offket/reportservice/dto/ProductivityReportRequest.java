package com.offket.reportservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductivityReportRequest {

    private Instant startDate;
    private Instant endDate;
    private Long userId;
    private Long teamId;
    private Long organizationId;
    private List<String> taskStatuses;
    private Boolean includeTimeTracking;
    private Boolean includeActivityMetrics;
    private String groupBy;
}

