package com.offket.crm.dto.dashboard;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Map;

@Data
public class AdminDashboardDto {
    // User metrics
    private Long totalUsers;
    private Long activeUsers;
    private Long activeUsersToday; // Users who logged in today
    
    // Lead metrics
    private Long totalLeads;
    private Long convertedLeads;
    
    // Deal metrics
    private Long totalDeals;
    private Long wonDeals;
    private Long lostDeals;
    private BigDecimal totalRevenue;
    private BigDecimal monthlyRecurringRevenue; // MRR
    
    // Task metrics
    private Long totalTasks;
    private Long completedTasks;
    
    // Contact metrics
    private Long totalContacts;
    
    // Ticket metrics
    private Long totalTickets;
    private Long openTickets;
    private Long inProgressTickets;
    private Long resolvedTickets;
    private Long closedTickets;
    
    // WhatsApp metrics
    private Long dailyWhatsAppMessages; // Messages sent today
    
    // System health
    private Map<String, String> systemHealth; // e.g., {"database": "operational", "kafka": "operational"}
    
    // Pending approvals
    private Long pendingTemplateApprovals;
    private Long pendingUserApprovals;
    
    // Registered users under this admin
    private Long registeredSalesUsers;
    private Long registeredSupportUsers;
    private Long totalRegisteredUsers;
    private java.util.List<RegisteredUserInfo> registeredUsers;
    
    @Data
    public static class RegisteredUserInfo {
        private Long id;
        private String username;
        private String email;
        private String role;
        private Boolean active;
        private java.time.LocalDateTime createdAt;
    }
}