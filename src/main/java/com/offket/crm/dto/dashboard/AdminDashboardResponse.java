package com.offket.crm.dto.dashboard;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminDashboardResponse {
    private Long totalUsers;
    private Long totalLeads;
    private Long totalDeals;
    private Long totalTasks;
    private Long totalTickets;
    private Double totalRevenue;
    private List<MonthlyReport> monthlyReports;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MonthlyReport {
        private String month;
        private Long leads;
        private Long deals;
        private Double revenue;
    }
}