package com.offket.crm.dto.dashboard;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class SuperAdminDashboardDto {
    // Overall statistics
    private Long totalAdmins;
    private Long totalSalesUsers;
    private Long totalSupportUsers;
    private Long totalUsers;
    
    // Admin statistics (just numbers, no names/details)
    private List<AdminStats> adminStats;
    
    // Storage statistics
    private Long totalStorageUsedMb;
    private Long averageStoragePerAdminMb;
    
    @Data
    public static class AdminStats {
        private Long adminId;
        private String adminUsername;
        private String adminEmail;
        private Long salesCount;
        private Long supportCount;
        private Long totalUsersUnderAdmin;
        private Long storageUsedMb;
        private LocalDateTime createdAt;
        private LocalDateTime lastActiveAt;
        private Long activeTimeInDays; // Days since account creation
        private Boolean isActive;
        private Boolean paused; // Whether admin is paused (subscription expired)
    }
}

