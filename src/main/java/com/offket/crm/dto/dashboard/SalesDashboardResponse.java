package com.offket.crm.dto.dashboard;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalesDashboardResponse {
    private Long totalLeads;
    private Long convertedLeads;
    private Long totalDeals;
    private BigDecimal totalRevenue;
    private Long overdueTasks;
    private List<DealSummary> topDeals;
    private List<MonthlyPerformance> monthlyPerformance;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DealSummary {
        private Long id;
        private String title;
        private BigDecimal amount;
        private String stage;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MonthlyPerformance {
        private String month;
        private Long leads;
        private Long conversions;
        private BigDecimal revenue;
    }
}