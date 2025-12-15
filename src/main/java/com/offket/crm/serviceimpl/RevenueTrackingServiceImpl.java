package com.offket.crm.serviceimpl;

import com.offket.crm.model.Deal;
import com.offket.crm.model.DealStage;
import com.offket.crm.repository.DealRepository;
import com.offket.crm.service.RevenueTrackingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class RevenueTrackingServiceImpl implements RevenueTrackingService {

    @Autowired
    private DealRepository dealRepository;

    @Override
    public BigDecimal getTotalRevenue() {
        List<Deal> wonDeals = dealRepository.findByStage(DealStage.CLOSED_WON);
        return wonDeals.stream()
                .map(Deal::getAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public BigDecimal getRevenueByPeriod(LocalDate startDate, LocalDate endDate) {
        List<Deal> deals = dealRepository.findByStageAndCreatedAtBetween(
                DealStage.CLOSED_WON, 
                startDate.atStartOfDay(), 
                endDate.atStartOfDay().plusDays(1).minusSeconds(1));
        
        return deals.stream()
                .map(Deal::getAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public Map<String, BigDecimal> getRevenueByStage() {
        List<Deal> wonDeals = dealRepository.findByStage(DealStage.CLOSED_WON);
        
        return wonDeals.stream()
                .collect(Collectors.groupingBy(
                        deal -> deal.getPipelineStage() != null ? deal.getPipelineStage().getName() : "Unknown",
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                Deal::getAmount,
                                BigDecimal::add)));
    }

    @Override
    public Map<String, BigDecimal> getRevenueByOwner() {
        List<Deal> wonDeals = dealRepository.findByStage(DealStage.CLOSED_WON);
        
        return wonDeals.stream()
                .filter(deal -> deal.getOwner() != null)
                .collect(Collectors.groupingBy(
                        deal -> deal.getOwner().getUsername(),
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                Deal::getAmount,
                                BigDecimal::add)));
    }

    @Override
    public Map<LocalDate, BigDecimal> getRevenueForecast(int months) {
        Map<LocalDate, BigDecimal> forecast = new HashMap<>();
        LocalDate currentDate = LocalDate.now();
        
        // Initialize forecast with zeros
        for (int i = 0; i < months; i++) {
            LocalDate month = currentDate.plusMonths(i);
            forecast.put(month.withDayOfMonth(1), BigDecimal.ZERO);
        }
        
        // Get all deals with AI probabilities
        List<Deal> openDeals = dealRepository.findByStageNotIn(
                List.of(DealStage.CLOSED_WON, DealStage.CLOSED_LOST));
        
        // Calculate weighted forecast
        for (Deal deal : openDeals) {
            if (deal.getAmount() != null && deal.getAiDealProbability() != null 
                    && deal.getAiDealProbability().getProbability() != null) {
                
                BigDecimal probability = deal.getAiDealProbability().getProbability().divide(BigDecimal.valueOf(100));
                BigDecimal weightedValue = deal.getAmount().multiply(probability);
                
                // Add to current month's forecast
                LocalDate monthKey = currentDate.withDayOfMonth(1);
                BigDecimal currentValue = forecast.getOrDefault(monthKey, BigDecimal.ZERO);
                forecast.put(monthKey, currentValue.add(weightedValue));
            }
        }
        
        return forecast;
    }
    
    @Override
    public BigDecimal getExpectedRevenue() {
        List<Deal> openDeals = dealRepository.findByStageNotIn(
                List.of(DealStage.CLOSED_WON, DealStage.CLOSED_LOST));
        
        return openDeals.stream()
                .filter(deal -> deal.getAmount() != null && deal.getAiDealProbability() != null 
                        && deal.getAiDealProbability().getProbability() != null)
                .map(deal -> {
                    BigDecimal probability = deal.getAiDealProbability().getProbability().divide(BigDecimal.valueOf(100));
                    return deal.getAmount().multiply(probability);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    @Override
    public Map<String, Object> getRevenueMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("totalRevenue", getTotalRevenue());
        metrics.put("expectedRevenue", getExpectedRevenue());
        metrics.put("revenueByStage", getRevenueByStage());
        metrics.put("revenueByOwner", getRevenueByOwner());
        return metrics;
    }
    
    @Override
    public void generateRevenueReport() {
        // In a full implementation, this would generate and save a detailed revenue report
        // For now, we'll just acknowledge that this would be implemented
    }
}