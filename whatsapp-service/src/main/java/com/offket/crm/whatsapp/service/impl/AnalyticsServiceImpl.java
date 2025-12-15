package com.offket.crm.whatsapp.service.impl;

import com.offket.crm.whatsapp.dto.AnalyticsResponseDto;
import com.offket.crm.whatsapp.dto.DailyAnalyticsDto;
import com.offket.crm.whatsapp.model.WhatsappAnalytics;
import com.offket.crm.whatsapp.model.WhatsappMessageDelivery;
import com.offket.crm.whatsapp.repository.WhatsappAnalyticsRepository;
import com.offket.crm.whatsapp.repository.WhatsappMessageDeliveryRepository;
import com.offket.crm.whatsapp.service.AnalyticsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AnalyticsServiceImpl implements AnalyticsService {

    private static final Logger logger = LoggerFactory.getLogger(AnalyticsServiceImpl.class);

    private final WhatsappAnalyticsRepository analyticsRepository;
    private final WhatsappMessageDeliveryRepository deliveryRepository;

    public AnalyticsServiceImpl(
            WhatsappAnalyticsRepository analyticsRepository,
            WhatsappMessageDeliveryRepository deliveryRepository) {
        this.analyticsRepository = analyticsRepository;
        this.deliveryRepository = deliveryRepository;
    }

    @Override
    @Transactional
    public void updateDailyAnalytics(LocalDate date, Long organizationId) {
        logger.info("Updating daily analytics for date: {}, organization: {}", date, organizationId);

        WhatsappAnalytics analytics = analyticsRepository
                .findByDateAndOrganizationId(date, organizationId)
                .orElseGet(() -> {
                    WhatsappAnalytics newAnalytics = new WhatsappAnalytics();
                    newAnalytics.setDate(date);
                    newAnalytics.setOrganizationId(organizationId);
                    return newAnalytics;
                });

        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(23, 59, 59);

        // Count messages by status
        long sent = deliveryRepository.countByStatusAndTimestampAfter(
                WhatsappMessageDelivery.DeliveryStatus.SENT, startOfDay);
        long delivered = deliveryRepository.countByStatusAndTimestampAfter(
                WhatsappMessageDelivery.DeliveryStatus.DELIVERED, startOfDay);
        long read = deliveryRepository.countByStatusAndTimestampAfter(
                WhatsappMessageDelivery.DeliveryStatus.READ, startOfDay);
        long failed = deliveryRepository.countByStatusAndTimestampAfter(
                WhatsappMessageDelivery.DeliveryStatus.FAILED, startOfDay);
        long rejected = deliveryRepository.countByStatusAndTimestampAfter(
                WhatsappMessageDelivery.DeliveryStatus.REJECTED, startOfDay);

        analytics.setMessagesSent((int) sent);
        analytics.setMessagesDelivered((int) delivered);
        analytics.setMessagesRead((int) read);
        analytics.setMessagesFailed((int) failed);
        analytics.setMessagesRejected((int) rejected);

        // Calculate rates
        if (sent > 0) {
            analytics.setDeliveryRate(BigDecimal.valueOf((double) delivered / sent * 100)
                    .setScale(2, RoundingMode.HALF_UP));
            analytics.setReadRate(BigDecimal.valueOf((double) read / sent * 100)
                    .setScale(2, RoundingMode.HALF_UP));
        }

        analyticsRepository.save(analytics);
        logger.info("Updated daily analytics for date: {}", date);
    }

    @Override
    public AnalyticsResponseDto getAnalytics(LocalDate startDate, LocalDate endDate, Long organizationId) {
        List<WhatsappAnalytics> analyticsList = analyticsRepository
                .findByOrganizationIdAndDateBetween(organizationId, startDate, endDate);

        AnalyticsResponseDto response = new AnalyticsResponseDto();
        response.setStartDate(startDate);
        response.setEndDate(endDate);
        response.setOrganizationId(organizationId);

        // Aggregate statistics
        int totalSent = analyticsList.stream().mapToInt(WhatsappAnalytics::getMessagesSent).sum();
        int totalDelivered = analyticsList.stream().mapToInt(WhatsappAnalytics::getMessagesDelivered).sum();
        int totalRead = analyticsList.stream().mapToInt(WhatsappAnalytics::getMessagesRead).sum();
        int totalFailed = analyticsList.stream().mapToInt(WhatsappAnalytics::getMessagesFailed).sum();
        int totalRejected = analyticsList.stream().mapToInt(WhatsappAnalytics::getMessagesRejected).sum();

        response.setTotalMessagesSent(totalSent);
        response.setTotalMessagesDelivered(totalDelivered);
        response.setTotalMessagesRead(totalRead);
        response.setTotalMessagesFailed(totalFailed);
        response.setTotalMessagesRejected(totalRejected);

        // Calculate rates
        if (totalSent > 0) {
            response.setDeliveryRate(BigDecimal.valueOf((double) totalDelivered / totalSent * 100)
                    .setScale(2, RoundingMode.HALF_UP));
            response.setReadRate(BigDecimal.valueOf((double) totalRead / totalSent * 100)
                    .setScale(2, RoundingMode.HALF_UP));
        }

        // Daily breakdown
        List<DailyAnalyticsDto> dailyBreakdown = analyticsList.stream()
                .map(this::mapToDailyAnalytics)
                .collect(Collectors.toList());
        response.setDailyBreakdown(dailyBreakdown);

        return response;
    }

    @Override
    public AnalyticsResponseDto getAnalyticsSummary(Long organizationId) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(30); // Last 30 days
        return getAnalytics(startDate, endDate, organizationId);
    }

    @Override
    public List<WhatsappAnalytics> getAnalyticsByDateRange(LocalDate startDate, LocalDate endDate, Long organizationId) {
        return analyticsRepository.findByOrganizationIdAndDateBetween(organizationId, startDate, endDate);
    }

    private DailyAnalyticsDto mapToDailyAnalytics(WhatsappAnalytics analytics) {
        DailyAnalyticsDto dto = new DailyAnalyticsDto();
        dto.setDate(analytics.getDate());
        dto.setMessagesSent(analytics.getMessagesSent());
        dto.setMessagesDelivered(analytics.getMessagesDelivered());
        dto.setMessagesRead(analytics.getMessagesRead());
        dto.setDeliveryRate(analytics.getDeliveryRate());
        dto.setReadRate(analytics.getReadRate());
        return dto;
    }
}

