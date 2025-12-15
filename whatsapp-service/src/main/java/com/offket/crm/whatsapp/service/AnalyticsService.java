package com.offket.crm.whatsapp.service;

import com.offket.crm.whatsapp.dto.AnalyticsResponseDto;
import com.offket.crm.whatsapp.model.WhatsappAnalytics;

import java.time.LocalDate;
import java.util.List;

public interface AnalyticsService {
    void updateDailyAnalytics(LocalDate date, Long organizationId);
    AnalyticsResponseDto getAnalytics(LocalDate startDate, LocalDate endDate, Long organizationId);
    AnalyticsResponseDto getAnalyticsSummary(Long organizationId);
    List<WhatsappAnalytics> getAnalyticsByDateRange(LocalDate startDate, LocalDate endDate, Long organizationId);
}

