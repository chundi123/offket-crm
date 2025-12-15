package com.offket.crm.serviceimpl;

import com.offket.crm.model.Deal;
import com.offket.crm.model.DealPipelineStage;
import com.offket.crm.model.DealStage;
import com.offket.crm.repository.DealRepository;
import com.offket.crm.service.DealAutomationService;
import com.offket.crm.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DealAutomationServiceImpl implements DealAutomationService {

    @Autowired
    private DealRepository dealRepository;

    @Autowired
    private NotificationService notificationService;

    /**
     * Automate deal stage based on various criteria
     *
     * @param deal the deal to automate
     */
    @Override
    public void automateDealStage(Deal deal) {
        // If deal is already closed, don't automate
        if (DealStage.CLOSED_WON.equals(deal.getStage()) || DealStage.CLOSED_LOST.equals(deal.getStage())) {
            return;
        }

        // If deal has a pipeline stage with high win probability (>90%), move to CLOSED_WON
        DealPipelineStage pipelineStage = deal.getPipelineStage();
        if (pipelineStage != null && pipelineStage.getWinProbability() != null
                && pipelineStage.getWinProbability().compareTo(java.math.BigDecimal.valueOf(90)) >= 0) {
            deal.setStage(DealStage.CLOSED_WON);
            dealRepository.save(deal);
            notificationService.notifyDealWon(deal.getId(), deal.getTitle());
            return;
        }

        // If deal hasn't been updated in 30 days, send reminder notification
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        if (deal.getUpdatedAt() != null && deal.getUpdatedAt().isBefore(thirtyDaysAgo)) {
            notificationService.notifyDealStale(deal.getId(), deal.getTitle());
        }
    }

    /**
     * Process deal stage transitions for all open deals
     * Runs daily at midnight
     */
    @Override
    @Scheduled(cron = "0 0 0 * * ?")
    public void processDealStageTransitions() {
        // Get all open deals
        List<Deal> openDeals = dealRepository.findByStageNotIn(List.of(DealStage.CLOSED_WON, DealStage.CLOSED_LOST));

        // Process automation for each deal
        for (Deal deal : openDeals) {
            automateDealStage(deal);
        }
    }
    
    @Override
    public void sendRemindersForStaleDeals() {
        List<Deal> staleDeads = getStaleDeals(30); // Deals not updated in 30 days
        for (Deal deal : staleDeads) {
            notificationService.notifyDealStale(deal.getId(), deal.getTitle());
        }
    }
    
    @Override
    public List<Deal> getStaleDeals(int daysThreshold) {
        LocalDateTime thresholdDate = LocalDateTime.now().minusDays(daysThreshold);
        List<Deal> allDeals = dealRepository.findAll();
        
        return allDeals.stream()
                .filter(deal -> deal.getUpdatedAt() != null && deal.getUpdatedAt().isBefore(thresholdDate))
                .filter(deal -> !DealStage.CLOSED_WON.equals(deal.getStage()) && 
                               !DealStage.CLOSED_LOST.equals(deal.getStage()))
                .collect(Collectors.toList());
    }
    
    /**
     * Send follow-up reminders for deals
     * Runs daily at 10 AM
     */
    @Override
    @Scheduled(cron = "0 0 10 * * ?") // Daily at 10 AM
    public void sendFollowUpReminders() {
        List<Deal> dealsNeedingFollowUp = dealRepository.findByStageInAndUpdatedAtBefore(
            List.of(DealStage.PROSPECTING, DealStage.QUALIFICATION, DealStage.NEEDS_ANALYSIS, 
                    DealStage.VALUE_PROPOSITION, DealStage.PROPOSAL, DealStage.NEGOTIATION),
            LocalDateTime.now().minusDays(7) // Deals not updated in a week
        );
        
        for (Deal deal : dealsNeedingFollowUp) {
            if (deal.getOwner() != null) {
                notificationService.notifyDealFollowUp(
                    deal.getOwner().getId(), 
                    deal.getId(), 
                    deal.getTitle()
                );
            }
        }
    }
}