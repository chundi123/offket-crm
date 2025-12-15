package com.offket.crm.dto;

public class DashboardReportResponse {

    private LeadReportResponse leads;
    private SalesReportResponse sales;
    private TaskReportResponse tasks;
    private TicketReportResponse support;

    public LeadReportResponse getLeads() {
        return leads;
    }

    public void setLeads(LeadReportResponse leads) {
        this.leads = leads;
    }

    public SalesReportResponse getSales() {
        return sales;
    }

    public void setSales(SalesReportResponse sales) {
        this.sales = sales;
    }

    public TaskReportResponse getTasks() {
        return tasks;
    }

    public void setTasks(TaskReportResponse tasks) {
        this.tasks = tasks;
    }

    public TicketReportResponse getSupport() {
        return support;
    }

    public void setSupport(TicketReportResponse support) {
        this.support = support;
    }
}
