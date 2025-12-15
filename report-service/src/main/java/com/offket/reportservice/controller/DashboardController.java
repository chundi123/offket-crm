package com.offket.reportservice.controller;

import com.offket.reportservice.dto.*;
import com.offket.reportservice.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Dashboards", description = "BI Dashboard management APIs")
@RestController
@RequestMapping("/api/dashboards")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @Operation(summary = "Create a new dashboard")
    @PostMapping
    public ResponseEntity<DashboardResponse> createDashboard(@RequestBody DashboardRequest request) {
        DashboardResponse response = dashboardService.createDashboard(request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Update a dashboard")
    @PutMapping("/{id}")
    public ResponseEntity<DashboardResponse> updateDashboard(
            @PathVariable Long id,
            @RequestBody DashboardRequest request) {
        DashboardResponse response = dashboardService.updateDashboard(id, request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get a dashboard by ID")
    @GetMapping("/{id}")
    public ResponseEntity<DashboardResponse> getDashboard(@PathVariable Long id) {
        DashboardResponse response = dashboardService.getDashboard(id);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get all dashboards")
    @GetMapping
    public ResponseEntity<Page<DashboardResponse>> getAllDashboards(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long organizationId,
            @RequestParam(required = false) Boolean isPublic,
            Pageable pageable) {
        Page<DashboardResponse> dashboards = dashboardService.getAllDashboards(userId, organizationId, isPublic, pageable);
        return ResponseEntity.ok(dashboards);
    }

    @Operation(summary = "Delete a dashboard")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDashboard(@PathVariable Long id) {
        dashboardService.deleteDashboard(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Add a widget to a dashboard")
    @PostMapping("/{dashboardId}/widgets")
    public ResponseEntity<WidgetResponse> addWidget(
            @PathVariable Long dashboardId,
            @RequestBody WidgetRequest request) {
        WidgetResponse response = dashboardService.addWidget(dashboardId, request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Update a widget")
    @PutMapping("/{dashboardId}/widgets/{widgetId}")
    public ResponseEntity<WidgetResponse> updateWidget(
            @PathVariable Long dashboardId,
            @PathVariable Long widgetId,
            @RequestBody WidgetRequest request) {
        WidgetResponse response = dashboardService.updateWidget(dashboardId, widgetId, request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Delete a widget")
    @DeleteMapping("/{dashboardId}/widgets/{widgetId}")
    public ResponseEntity<Void> deleteWidget(
            @PathVariable Long dashboardId,
            @PathVariable Long widgetId) {
        dashboardService.deleteWidget(dashboardId, widgetId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Refresh dashboard data")
    @PostMapping("/{id}/refresh")
    public ResponseEntity<DashboardResponse> refreshDashboard(@PathVariable Long id) {
        DashboardResponse response = dashboardService.refreshDashboard(id);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Refresh widgets data")
    @PostMapping("/{dashboardId}/widgets/refresh")
    public ResponseEntity<List<WidgetResponse>> refreshWidgets(@PathVariable Long dashboardId) {
        List<WidgetResponse> widgets = dashboardService.refreshWidgets(dashboardId);
        return ResponseEntity.ok(widgets);
    }
}

