package com.offket.reportservice.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.offket.reportservice.dto.*;
import com.offket.reportservice.model.Dashboard;
import com.offket.reportservice.model.DashboardWidget;
import com.offket.reportservice.model.WidgetType;
import com.offket.reportservice.repository.DashboardRepository;
import com.offket.reportservice.repository.DashboardWidgetRepository;
import com.offket.reportservice.service.DashboardService;
import com.offket.reportservice.service.SalesReportService;
import com.offket.reportservice.service.SupportReportService;
import com.offket.reportservice.service.FinanceReportService;
import com.offket.reportservice.service.ProductivityReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final DashboardRepository dashboardRepository;
    private final DashboardWidgetRepository widgetRepository;
    private final ObjectMapper objectMapper;
    private final SalesReportService salesReportService;
    private final SupportReportService supportReportService;
    private final FinanceReportService financeReportService;
    private final ProductivityReportService productivityReportService;

    @Override
    @Transactional
    public DashboardResponse createDashboard(DashboardRequest request) {
        Dashboard dashboard = Dashboard.builder()
                .name(request.getName())
                .description(request.getDescription())
                .userId(request.getUserId())
                .organizationId(request.getOrganizationId())
                .teamId(request.getTeamId())
                .isPublic(request.getIsPublic() != null ? request.getIsPublic() : false)
                .isDefault(request.getIsDefault() != null ? request.getIsDefault() : false)
                .build();

        if (request.getLayout() != null) {
            try {
                dashboard.setLayout(objectMapper.writeValueAsString(request.getLayout()));
            } catch (Exception e) {
                log.error("Error setting layout", e);
            }
        }

        dashboard = dashboardRepository.save(dashboard);

        // Add widgets if provided
        if (request.getWidgets() != null && !request.getWidgets().isEmpty()) {
            for (WidgetRequest widgetRequest : request.getWidgets()) {
                addWidget(dashboard.getId(), widgetRequest);
            }
        }

        return mapToResponse(dashboard);
    }

    @Override
    @Transactional
    public DashboardResponse updateDashboard(Long id, DashboardRequest request) {
        Dashboard dashboard = dashboardRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dashboard not found"));

        dashboard.setName(request.getName());
        dashboard.setDescription(request.getDescription());
        if (request.getIsPublic() != null) {
            dashboard.setIsPublic(request.getIsPublic());
        }
        if (request.getIsDefault() != null) {
            dashboard.setIsDefault(request.getIsDefault());
        }
        if (request.getLayout() != null) {
            try {
                dashboard.setLayout(objectMapper.writeValueAsString(request.getLayout()));
            } catch (Exception e) {
                log.error("Error updating layout", e);
            }
        }

        dashboard = dashboardRepository.save(dashboard);
        return mapToResponse(dashboard);
    }

    @Override
    public DashboardResponse getDashboard(Long id) {
        Dashboard dashboard = dashboardRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dashboard not found"));
        return mapToResponse(dashboard);
    }

    @Override
    public Page<DashboardResponse> getAllDashboards(Long userId, Long organizationId, Boolean isPublic, Pageable pageable) {
        return dashboardRepository.searchDashboards(userId, organizationId, isPublic, pageable)
                .map(this::mapToResponse);
    }

    @Override
    @Transactional
    public void deleteDashboard(Long id) {
        dashboardRepository.deleteById(id);
    }

    @Override
    @Transactional
    public WidgetResponse addWidget(Long dashboardId, WidgetRequest request) {
        Dashboard dashboard = dashboardRepository.findById(dashboardId)
                .orElseThrow(() -> new RuntimeException("Dashboard not found"));

        DashboardWidget widget = DashboardWidget.builder()
                .dashboard(dashboard)
                .widgetType(request.getWidgetType())
                .title(request.getTitle())
                .dataSource(request.getDataSource())
                .xPosition(request.getXPosition())
                .yPosition(request.getYPosition())
                .width(request.getWidth())
                .height(request.getHeight())
                .isVisible(request.getIsVisible() != null ? request.getIsVisible() : true)
                .refreshIntervalSeconds(request.getRefreshIntervalSeconds())
                .build();

        if (request.getConfig() != null) {
            try {
                widget.setConfig(objectMapper.writeValueAsString(request.getConfig()));
            } catch (Exception e) {
                log.error("Error setting widget config", e);
            }
        }

        // Fetch initial data
        refreshWidgetData(widget);

        widget = widgetRepository.save(widget);
        return mapToWidgetResponse(widget);
    }

    @Override
    @Transactional
    public WidgetResponse updateWidget(Long dashboardId, Long widgetId, WidgetRequest request) {
        DashboardWidget widget = widgetRepository.findById(widgetId)
                .orElseThrow(() -> new RuntimeException("Widget not found"));

        if (!widget.getDashboard().getId().equals(dashboardId)) {
            throw new RuntimeException("Widget does not belong to dashboard");
        }

        widget.setWidgetType(request.getWidgetType());
        widget.setTitle(request.getTitle());
        widget.setDataSource(request.getDataSource());
        if (request.getXPosition() != null) widget.setXPosition(request.getXPosition());
        if (request.getYPosition() != null) widget.setYPosition(request.getYPosition());
        if (request.getWidth() != null) widget.setWidth(request.getWidth());
        if (request.getHeight() != null) widget.setHeight(request.getHeight());
        if (request.getIsVisible() != null) widget.setIsVisible(request.getIsVisible());
        if (request.getRefreshIntervalSeconds() != null) widget.setRefreshIntervalSeconds(request.getRefreshIntervalSeconds());

        if (request.getConfig() != null) {
            try {
                widget.setConfig(objectMapper.writeValueAsString(request.getConfig()));
            } catch (Exception e) {
                log.error("Error updating widget config", e);
            }
        }

        // Refresh data if data source changed
        if (!widget.getDataSource().equals(request.getDataSource())) {
            refreshWidgetData(widget);
        }

        widget = widgetRepository.save(widget);
        return mapToWidgetResponse(widget);
    }

    @Override
    @Transactional
    public void deleteWidget(Long dashboardId, Long widgetId) {
        DashboardWidget widget = widgetRepository.findById(widgetId)
                .orElseThrow(() -> new RuntimeException("Widget not found"));

        if (!widget.getDashboard().getId().equals(dashboardId)) {
            throw new RuntimeException("Widget does not belong to dashboard");
        }

        widgetRepository.delete(widget);
    }

    @Override
    @Transactional
    public DashboardResponse refreshDashboard(Long id) {
        Dashboard dashboard = dashboardRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dashboard not found"));

        List<DashboardWidget> widgets = widgetRepository.findByDashboardIdOrderByYPositionAscXPositionAsc(id);
        for (DashboardWidget widget : widgets) {
            refreshWidgetData(widget);
            widgetRepository.save(widget);
        }

        return mapToResponse(dashboard);
    }

    @Override
    public List<WidgetResponse> refreshWidgets(Long dashboardId) {
        List<DashboardWidget> widgets = widgetRepository.findByDashboardIdOrderByYPositionAscXPositionAsc(dashboardId);
        List<WidgetResponse> responses = new ArrayList<>();

        for (DashboardWidget widget : widgets) {
            refreshWidgetData(widget);
            widget = widgetRepository.save(widget);
            responses.add(mapToWidgetResponse(widget));
        }

        return responses;
    }

    private void refreshWidgetData(DashboardWidget widget) {
        try {
            Map<String, Object> data = fetchWidgetData(widget.getDataSource(), widget.getConfig());
            widget.setData(objectMapper.writeValueAsString(data));
        } catch (Exception e) {
            log.error("Error refreshing widget data for widget {}", widget.getId(), e);
        }
    }

    private Map<String, Object> fetchWidgetData(String dataSource, String configJson) {
        Map<String, Object> config = new HashMap<>();
        if (configJson != null) {
            try {
                config = objectMapper.readValue(configJson, new TypeReference<Map<String, Object>>() {});
            } catch (Exception e) {
                log.error("Error parsing widget config", e);
            }
        }

        Instant endDate = Instant.now();
        Instant startDate = endDate.minus(30, java.time.temporal.ChronoUnit.DAYS);

        // Fetch data based on data source
        switch (dataSource.toUpperCase()) {
            case "SALES_REVENUE":
            case "SALES_PIPELINE":
            case "SALES_CONVERSION":
                SalesReportRequest salesRequest = SalesReportRequest.builder()
                        .startDate(startDate)
                        .endDate(endDate)
                        .build();
                SalesReportResponse salesReport = salesReportService.generateSalesReport(salesRequest);
                return convertToWidgetData(salesReport, dataSource);

            case "SUPPORT_TICKETS":
            case "SUPPORT_SLA":
            case "SUPPORT_RESOLUTION":
                SupportReportRequest supportRequest = SupportReportRequest.builder()
                        .startDate(startDate)
                        .endDate(endDate)
                        .build();
                SupportReportResponse supportReport = supportReportService.generateSupportReport(supportRequest);
                return convertToWidgetData(supportReport, dataSource);

            case "FINANCE_REVENUE":
            case "FINANCE_PROFIT":
                FinanceReportRequest financeRequest = FinanceReportRequest.builder()
                        .startDate(startDate)
                        .endDate(endDate)
                        .build();
                FinanceReportResponse financeReport = financeReportService.generateFinanceReport(financeRequest);
                return convertToWidgetData(financeReport, dataSource);

            case "PRODUCTIVITY_TASKS":
            case "PRODUCTIVITY_COMPLETION":
                ProductivityReportRequest productivityRequest = ProductivityReportRequest.builder()
                        .startDate(startDate)
                        .endDate(endDate)
                        .build();
                ProductivityReportResponse productivityReport = productivityReportService.generateProductivityReport(productivityRequest);
                return convertToWidgetData(productivityReport, dataSource);

            default:
                return Map.of("error", "Unknown data source: " + dataSource);
        }
    }

    private Map<String, Object> convertToWidgetData(Object report, String dataSource) {
        Map<String, Object> data = new HashMap<>();
        try {
            String json = objectMapper.writeValueAsString(report);
            data = objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
        } catch (Exception e) {
            log.error("Error converting report to widget data", e);
        }
        return data;
    }

    private DashboardResponse mapToResponse(Dashboard dashboard) {
        List<WidgetResponse> widgets = widgetRepository
                .findByDashboardIdOrderByYPositionAscXPositionAsc(dashboard.getId())
                .stream()
                .map(this::mapToWidgetResponse)
                .collect(Collectors.toList());

        Map<String, Object> layout = null;
        if (dashboard.getLayout() != null) {
            try {
                layout = objectMapper.readValue(dashboard.getLayout(), new TypeReference<Map<String, Object>>() {});
            } catch (Exception e) {
                log.error("Error parsing layout", e);
            }
        }

        return DashboardResponse.builder()
                .id(dashboard.getId())
                .name(dashboard.getName())
                .description(dashboard.getDescription())
                .userId(dashboard.getUserId())
                .organizationId(dashboard.getOrganizationId())
                .teamId(dashboard.getTeamId())
                .isPublic(dashboard.getIsPublic())
                .isDefault(dashboard.getIsDefault())
                .layout(dashboard.getLayout())
                .widgets(widgets)
                .createdAt(dashboard.getCreatedAt())
                .updatedAt(dashboard.getUpdatedAt())
                .build();
    }

    private WidgetResponse mapToWidgetResponse(DashboardWidget widget) {
        Map<String, Object> config = null;
        if (widget.getConfig() != null) {
            try {
                config = objectMapper.readValue(widget.getConfig(), new TypeReference<Map<String, Object>>() {});
            } catch (Exception e) {
                log.error("Error parsing widget config", e);
            }
        }

        Map<String, Object> data = null;
        if (widget.getData() != null) {
            try {
                data = objectMapper.readValue(widget.getData(), new TypeReference<Map<String, Object>>() {});
            } catch (Exception e) {
                log.error("Error parsing widget data", e);
            }
        }

        return WidgetResponse.builder()
                .id(widget.getId())
                .dashboardId(widget.getDashboard().getId())
                .widgetType(widget.getWidgetType())
                .title(widget.getTitle())
                .dataSource(widget.getDataSource())
                .xPosition(widget.getXPosition())
                .yPosition(widget.getYPosition())
                .width(widget.getWidth())
                .height(widget.getHeight())
                .config(config)
                .data(data)
                .refreshIntervalSeconds(widget.getRefreshIntervalSeconds())
                .isVisible(widget.getIsVisible())
                .createdAt(widget.getCreatedAt())
                .updatedAt(widget.getUpdatedAt())
                .build();
    }
}

