package com.offket.crm.dto.dashboard;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
public class SalesDashboardDto {
    // Lead metrics
    private Long totalLeads;
    private Long convertedLeads;
    
    // Deal metrics
    private Long totalDeals;
    private Long wonDeals;
    private Long lostDeals;
    private Long newDeals;
    private Long negotiationDeals;
    private BigDecimal totalRevenue;
    
    // Task metrics
    private Long totalTasks;
    private Long completedTasks;
    
    // Sales funnel data
    private List<Map<String, Object>> funnelData; // [{"stage": "New", "count": 45}, ...]
    
    // Hot leads (AI score > threshold)
    private List<Map<String, Object>> hotLeads; // [{"id": 123, "name": "Acme", "aiScore": 87, ...}, ...]
    
    // Revenue forecast
    private List<Map<String, Object>> revenueForecast; // [{"month": "Jan", "forecasted": 120000, "actual": 115000}, ...]
    
    // Recent activities
    private List<Map<String, Object>> recentActivities;
    
    // Tasks due
    private List<Map<String, Object>> tasksDue;
}