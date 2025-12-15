package com.offket.crm.dto;

import java.util.Map;

public class LeadReportSummaryResponse {

    private long totalLeads;
    private Map<String, Long> byStatus;
    private Map<String, Long> bySource;
    private Map<String, Long> byOwner; // key = "userId:name"

    public long getTotalLeads() { return totalLeads; }
    public void setTotalLeads(long totalLeads) { this.totalLeads = totalLeads; }

    public Map<String, Long> getByStatus() { return byStatus; }
    public void setByStatus(Map<String, Long> byStatus) { this.byStatus = byStatus; }

    public Map<String, Long> getBySource() { return bySource; }
    public void setBySource(Map<String, Long> bySource) { this.bySource = bySource; }

    public Map<String, Long> getByOwner() { return byOwner; }
    public void setByOwner(Map<String, Long> byOwner) { this.byOwner = byOwner; }
}
