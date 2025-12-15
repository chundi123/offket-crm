package com.offket.crm.dto.dashboard;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
public class SupportDashboardDto {
    // User's ticket metrics
    private Long assignedTickets;
    private Long openTickets;
    private Long inProgressTickets;
    private Long resolvedTickets;
    private Long closedTickets;
    
    // Overall ticket metrics
    private Long totalTickets;
    private Long totalOpenTickets;
    private Long totalInProgressTickets;
    private Long totalResolvedTickets;
    private Long totalClosedTickets;
    
    // SLA metrics
    private BigDecimal averageResponseTime; // in hours
    private BigDecimal slaCompliance; // percentage
    private Long breachedTickets;
    private List<Map<String, Object>> slaBreachWarnings; // Tickets approaching SLA
    
    // Ticket queue
    private List<Map<String, Object>> ticketQueue; // Unassigned tickets
    
    // Response time averages
    private List<Map<String, Object>> responseTimeAverages; // By priority
    
    // Recent activities
    private List<Map<String, Object>> recentActivities;
}