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
public class SalesReportRequest {

    private Instant startDate;
    private Instant endDate;
    private Long userId;
    private Long teamId;
    private Long organizationId;
    private List<String> dealStages;
    private List<String> dealStatuses;
    private Boolean includeForecast;
    private Boolean includePipeline;
    private String groupBy; // DAY, WEEK, MONTH, QUARTER, YEAR
}

