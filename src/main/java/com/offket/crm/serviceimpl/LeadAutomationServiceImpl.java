package com.offket.crm.serviceimpl;

import com.offket.crm.model.Lead;
import com.offket.crm.model.LeadStatus;
import com.offket.crm.model.User;
import com.offket.crm.repository.LeadRepository;
import com.offket.crm.repository.UserRepository;
import com.offket.crm.service.LeadAutomationService;
import com.offket.crm.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class LeadAutomationServiceImpl implements LeadAutomationService {

    @Autowired
    private LeadRepository leadRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NotificationService notificationService;

    /**
     * Automatically assign a lead to a sales representative based on various criteria
     * @param lead the lead to assign
     */
    @Override
    public void autoAssignLead(Lead lead) {
        // If lead is already assigned, don't auto-assign
        if (lead.getAssignedTo() != null) {
            return;
        }

        // Get the best sales rep for this lead
        Long bestSalesRepId = getBestSalesRepForLead(lead);
        
        if (bestSalesRepId != null) {
            User salesRep = userRepository.findById(bestSalesRepId).orElse(null);
            if (salesRep != null) {
                lead.setAssignedTo(salesRep);
                lead.setStatus(LeadStatus.CONTACTED); // Update status to contacted
                leadRepository.save(lead);
                
                // Notify the assigned sales rep
                notificationService.notifyLeadAssigned(salesRep.getId(), lead.getId(), lead.getTitle());
            }
        }
    }

    /**
     * Process lead assignments for all unassigned leads
     * Runs every hour
     */
    @Override
    @Scheduled(cron = "0 0 * * * ?") // Every hour
    public void processLeadAssignments() {
        List<Lead> unassignedLeads = getUnassignedLeads();
        
        for (Lead lead : unassignedLeads) {
            autoAssignLead(lead);
        }
    }

    /**
     * Get the best sales representative to assign a lead to based on workload and expertise
     * @param lead the lead to assign
     * @return User ID of the sales rep to assign to
     */
    @Override
    public Long getBestSalesRepForLead(Lead lead) {
        // Get all sales representatives
        List<User> salesReps = userRepository.findUsersByRoleName("SALE");
        
        if (salesReps.isEmpty()) {
            return null;
        }

        // Count leads assigned to each sales rep
        Map<Long, Long> leadCounts = leadRepository.countLeadsByAssignedTo()
                .stream()
                .collect(Collectors.toMap(
                    objArr -> ((Number) objArr[0]).longValue(), 
                    objArr -> ((Number) objArr[1]).longValue()
                ));

        // Find sales rep with minimum leads
        return salesReps.stream()
                .min((rep1, rep2) -> {
                    long count1 = leadCounts.getOrDefault(rep1.getId(), 0L);
                    long count2 = leadCounts.getOrDefault(rep2.getId(), 0L);
                    return Long.compare(count1, count2);
                })
                .map(User::getId)
                .orElse(null);
    }

    /**
     * Get leads that need auto-assignment
     * @return List of unassigned leads
     */
    @Override
    public List<Lead> getUnassignedLeads() {
        return leadRepository.findByAssignedToIsNull();
    }
}