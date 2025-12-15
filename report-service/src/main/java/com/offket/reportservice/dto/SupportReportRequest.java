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
public class SupportReportRequest {

    private Instant startDate;
    private Instant endDate;
    private Long userId;
    private Long teamId;
    private Long organizationId;
    private List<String> ticketStatuses;
    private List<String> ticketPriorities;
    private Boolean includeSlaMetrics;
    private Boolean includeResolutionTime;
    private String groupBy;
}

