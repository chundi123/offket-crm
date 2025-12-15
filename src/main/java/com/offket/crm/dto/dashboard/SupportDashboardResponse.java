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
public class SupportDashboardResponse {
    private Long totalTickets;
    private Long openTickets;
    private Long inProgressTickets;
    private Long resolvedTickets;
    private Long overdueTickets;
    private Double avgResolutionTime;
    private List<TicketSummary> recentTickets;
    private List<CategoryStats> categoryStats;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TicketSummary {
        private Long id;
        private String subject;
        private String status;
        private String priority;
        private String assignedTo;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CategoryStats {
        private String category;
        private Long count;
        private Double avgResponseTime;
    }
}