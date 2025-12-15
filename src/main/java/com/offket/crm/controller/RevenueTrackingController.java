package com.offket.crm.controller;

import com.offket.crm.service.RevenueTrackingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/revenue")
@PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_SALES', 'ROLE_SALE', 'ROLE_SUPER_ADMIN')")
public class RevenueTrackingController {

    @Autowired
    private RevenueTrackingService revenueTrackingService;

    @GetMapping("/total")
    public ResponseEntity<BigDecimal> getTotalRevenue() {
        BigDecimal revenue = revenueTrackingService.getTotalRevenue();
        return ResponseEntity.ok(revenue);
    }

    @GetMapping("/period")
    public ResponseEntity<BigDecimal> getRevenueByPeriod(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        BigDecimal revenue = revenueTrackingService.getRevenueByPeriod(startDate, endDate);
        return ResponseEntity.ok(revenue);
    }

    @GetMapping("/by-stage")
    public ResponseEntity<Map<String, BigDecimal>> getRevenueByStage() {
        Map<String, BigDecimal> revenueByStage = revenueTrackingService.getRevenueByStage();
        return ResponseEntity.ok(revenueByStage);
    }

    @GetMapping("/by-owner")
    public ResponseEntity<Map<String, BigDecimal>> getRevenueByOwner() {
        Map<String, BigDecimal> revenueByOwner = revenueTrackingService.getRevenueByOwner();
        return ResponseEntity.ok(revenueByOwner);
    }

    @GetMapping("/forecast")
    public ResponseEntity<Map<LocalDate, BigDecimal>> getRevenueForecast(
            @RequestParam(defaultValue = "12") int months) {
        Map<LocalDate, BigDecimal> forecast = revenueTrackingService.getRevenueForecast(months);
        return ResponseEntity.ok(forecast);
    }
}