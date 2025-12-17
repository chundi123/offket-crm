package com.offket.crm.controller;

import com.offket.crm.dto.dashboard.AdminDashboardDto;
import com.offket.crm.dto.dashboard.SalesDashboardDto;
import com.offket.crm.dto.dashboard.SupportDashboardDto;
import com.offket.crm.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @GetMapping("/admin")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_SUPER_ADMIN')")
    public ResponseEntity<AdminDashboardDto> getAdminDashboard() {
        // Debug: Log current authentication
        org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth != null) {
            org.slf4j.LoggerFactory.getLogger(DashboardController.class)
                .info("Admin dashboard access attempt by user '{}' with authorities: {}", 
                    auth.getName(), auth.getAuthorities());
        }
        AdminDashboardDto response = dashboardService.getAdminDashboard();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/sales")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_SUPER_ADMIN', 'ROLE_SALES', 'ROLE_SALE')")
    public ResponseEntity<SalesDashboardDto> getSalesDashboard() {
        SalesDashboardDto response = dashboardService.getSalesDashboard();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/support")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_SUPER_ADMIN', 'ROLE_SUPPORT')")
    public ResponseEntity<SupportDashboardDto> getSupportDashboard() {
        SupportDashboardDto response = dashboardService.getSupportDashboard();
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/super-admin")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN')")
    public ResponseEntity<com.offket.crm.dto.dashboard.SuperAdminDashboardDto> getSuperAdminDashboard() {
        com.offket.crm.dto.dashboard.SuperAdminDashboardDto response = dashboardService.getSuperAdminDashboard();
        return ResponseEntity.ok(response);
    }
}