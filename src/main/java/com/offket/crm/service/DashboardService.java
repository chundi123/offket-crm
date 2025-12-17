package com.offket.crm.service;

import com.offket.crm.dto.dashboard.AdminDashboardDto;
import com.offket.crm.dto.dashboard.SalesDashboardDto;
import com.offket.crm.dto.dashboard.SupportDashboardDto;

public interface DashboardService {
    
    /**
     * Get admin dashboard data
     */
    AdminDashboardDto getAdminDashboard();
    
    /**
     * Get sales dashboard data for the current user
     */
    SalesDashboardDto getSalesDashboard();
    
    /**
     * Get support dashboard data for the current user
     */
    SupportDashboardDto getSupportDashboard();
    
    /**
     * Get super admin dashboard data (only for SUPER_ADMIN role)
     */
    com.offket.crm.dto.dashboard.SuperAdminDashboardDto getSuperAdminDashboard();
}