package com.offket.crm.service;

import com.offket.crm.model.Lead;
import java.util.List;

public interface LeadAutomationService {
    
    /**
     * Automatically assign a lead to a sales representative based on various criteria
     * @param lead the lead to assign
     */
    void autoAssignLead(Lead lead);
    
    /**
     * Process lead assignments for all unassigned leads
     */
    void processLeadAssignments();
    
    /**
     * Get the best sales representative to assign a lead to based on workload and expertise
     * @return User ID of the sales rep to assign to
     */
    Long getBestSalesRepForLead(Lead lead);
    
    /**
     * Get leads that need auto-assignment
     * @return List of unassigned leads
     */
    List<Lead> getUnassignedLeads();
}