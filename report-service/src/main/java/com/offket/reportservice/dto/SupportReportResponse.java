package com.offket.reportservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupportReportResponse {

    private Instant startDate;
    private Instant endDate;
    private Long totalTickets;
    private Long openTickets;
    private Long inProgressTickets;
    private Long resolvedTickets;
    private Long closedTickets;
    private Double averageResolutionTimeHours;
    private Double averageFirstResponseTimeHours;
    private Long slaBreachedTickets;
    private Double slaComplianceRate;
    private Map<String, Long> ticketsByStatus;
    private Map<String, Long> ticketsByPriority;
    private List<TimeSeriesData> ticketVolumeTrend;
    private List<TimeSeriesData> resolutionTimeTrend;
    private List<TopAgent> topAgents;
    private List<TicketSummary> recentTickets;
}

