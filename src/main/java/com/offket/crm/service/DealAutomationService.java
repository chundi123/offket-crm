package com.offket.crm.service;

import com.offket.crm.model.Deal;

import java.util.List;

public interface DealAutomationService {
    void automateDealStage(Deal deal);
    void processDealStageTransitions();
    
    // Additional automation methods
    void sendRemindersForStaleDeals();
    List<Deal> getStaleDeals(int daysThreshold);
    
    // Follow-up automation
    void sendFollowUpReminders();
}