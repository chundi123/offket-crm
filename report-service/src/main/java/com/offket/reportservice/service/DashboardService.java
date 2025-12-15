package com.offket.reportservice.service;

import com.offket.reportservice.dto.DashboardRequest;
import com.offket.reportservice.dto.DashboardResponse;
import com.offket.reportservice.dto.WidgetRequest;
import com.offket.reportservice.dto.WidgetResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface DashboardService {
    DashboardResponse createDashboard(DashboardRequest request);
    DashboardResponse updateDashboard(Long id, DashboardRequest request);
    DashboardResponse getDashboard(Long id);
    Page<DashboardResponse> getAllDashboards(Long userId, Long organizationId, Boolean isPublic, Pageable pageable);
    void deleteDashboard(Long id);
    WidgetResponse addWidget(Long dashboardId, WidgetRequest request);
    WidgetResponse updateWidget(Long dashboardId, Long widgetId, WidgetRequest request);
    void deleteWidget(Long dashboardId, Long widgetId);
    DashboardResponse refreshDashboard(Long id);
    List<WidgetResponse> refreshWidgets(Long dashboardId);
}

