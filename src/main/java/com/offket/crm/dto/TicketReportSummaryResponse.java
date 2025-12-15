package com.offket.crm.dto;

import java.util.Map;

public class TicketReportSummaryResponse {

    private long totalTickets;
    private Map<String, Long> byStatus;
    private Map<String, Long> byPriority;
    private Map<String, Long> byAssignee; // key = "userId:name"
    private Double avgResolutionTimeHours; // can be null

    public long getTotalTickets() { return totalTickets; }
    public void setTotalTickets(long totalTickets) { this.totalTickets = totalTickets; }

    public Map<String, Long> getByStatus() { return byStatus; }
    public void setByStatus(Map<String, Long> byStatus) { this.byStatus = byStatus; }

    public Map<String, Long> getByPriority() { return byPriority; }
    public void setByPriority(Map<String, Long> byPriority) { this.byPriority = byPriority; }

    public Map<String, Long> getByAssignee() { return byAssignee; }
    public void setByAssignee(Map<String, Long> byAssignee) { this.byAssignee = byAssignee; }

    public Double getAvgResolutionTimeHours() { return avgResolutionTimeHours; }
    public void setAvgResolutionTimeHours(Double avgResolutionTimeHours) { this.avgResolutionTimeHours = avgResolutionTimeHours; }
}
