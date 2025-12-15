package com.offket.crm.dto;

public class SummaryReport {
    private long totalLeads;
    private long totalContacts;
    private long totalDeals;
    private long totalTasks;
    private long totalTickets;

    // ✅ No-arg constructor (required for Jackson)
    public SummaryReport() {}

    // ✅ All-args constructor
    public SummaryReport(long totalLeads, long totalContacts, long totalDeals, long totalTasks, long totalTickets) {
        this.totalLeads = totalLeads;
        this.totalContacts = totalContacts;
        this.totalDeals = totalDeals;
        this.totalTasks = totalTasks;
        this.totalTickets = totalTickets;
    }

    // ✅ Getters
    public long getTotalLeads() { return totalLeads; }
    public long getTotalContacts() { return totalContacts; }
    public long getTotalDeals() { return totalDeals; }
    public long getTotalTasks() { return totalTasks; }
    public long getTotalTickets() { return totalTickets; }

    // ✅ Optional: Setters (if you want mutability)
    public void setTotalLeads(long totalLeads) { this.totalLeads = totalLeads; }
    public void setTotalContacts(long totalContacts) { this.totalContacts = totalContacts; }
    public void setTotalDeals(long totalDeals) { this.totalDeals = totalDeals; }
    public void setTotalTasks(long totalTasks) { this.totalTasks = totalTasks; }
    public void setTotalTickets(long totalTickets) { this.totalTickets = totalTickets; }
}