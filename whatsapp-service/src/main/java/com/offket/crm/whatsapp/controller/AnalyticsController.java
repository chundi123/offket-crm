package com.offket.crm.whatsapp.controller;

import com.offket.crm.whatsapp.dto.AnalyticsResponseDto;
import com.offket.crm.whatsapp.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/whatsapp/analytics")
@Tag(name = "WhatsApp Analytics", description = "Endpoints for WhatsApp analytics and reporting")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping
    @Operation(summary = "Get analytics for a date range")
    public ResponseEntity<AnalyticsResponseDto> getAnalytics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Long organizationId) {
        AnalyticsResponseDto response = analyticsService.getAnalytics(startDate, endDate, organizationId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/summary")
    @Operation(summary = "Get analytics summary (last 30 days)")
    public ResponseEntity<AnalyticsResponseDto> getAnalyticsSummary(
            @RequestParam(required = false) Long organizationId) {
        AnalyticsResponseDto response = analyticsService.getAnalyticsSummary(organizationId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/update")
    @Operation(summary = "Update daily analytics")
    public ResponseEntity<Void> updateDailyAnalytics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) Long organizationId) {
        analyticsService.updateDailyAnalytics(date, organizationId);
        return ResponseEntity.ok().build();
    }
}

