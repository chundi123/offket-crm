package com.offket.crm.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

public interface RevenueTrackingService {
    BigDecimal getTotalRevenue();
    BigDecimal getRevenueByPeriod(LocalDate startDate, LocalDate endDate);
    Map<String, BigDecimal> getRevenueByStage();
    Map<String, BigDecimal> getRevenueByOwner();
    Map<LocalDate, BigDecimal> getRevenueForecast(int months);
    
    // Additional revenue tracking methods
    BigDecimal getExpectedRevenue();
    Map<String, Object> getRevenueMetrics();
    void generateRevenueReport();
}