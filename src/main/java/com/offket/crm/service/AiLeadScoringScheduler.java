package com.offket.crm.service;

import com.offket.crm.model.Lead;
import com.offket.crm.repository.LeadRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AiLeadScoringScheduler {

    @Autowired
    private LeadRepository leadRepository;

    @Autowired
    private AiLeadScoringService aiLeadScoringService;

    /**
     * Recalculate lead scores for recently updated leads every hour
     */
    @Scheduled(fixedRate = 3600000) // Run every hour
    @Transactional
    public void recalculateRecentLeadScores() {
        // Get leads updated in the last 24 hours
        LocalDateTime twentyFourHoursAgo = LocalDateTime.now().minusHours(24);
        
        List<Lead> recentLeads = leadRepository.findByUpdatedAtAfter(twentyFourHoursAgo);
        
        for (Lead lead : recentLeads) {
            try {
                aiLeadScoringService.updateLeadScore(lead);
            } catch (Exception e) {
                // Log error but continue processing other leads
                System.err.println("Error scoring lead " + lead.getId() + ": " + e.getMessage());
            }
        }
    }
}