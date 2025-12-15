package com.offket.crm.service;

import com.offket.crm.model.Lead;
import com.offket.crm.model.Deal;
import com.offket.crm.model.Ticket;
import java.util.List;

public interface FollowUpAutomationService {
    
    /**
     * Send follow-up reminders for leads
     */
    void sendLeadFollowUpReminders();
    
    /**
     * Send follow-up reminders for deals
     */
    void sendDealFollowUpReminders();
    
    /**
     * Send follow-up reminders for tickets
     */
    void sendTicketFollowUpReminders();
    
    /**
     * Get leads that need follow-up
     * @return List of leads needing follow-up
     */
    List<Lead> getLeadsNeedingFollowUp();
    
    /**
     * Get deals that need follow-up
     * @return List of deals needing follow-up
     */
    List<Deal> getDealsNeedingFollowUp();
    
    /**
     * Get tickets that need follow-up
     * @return List of tickets needing follow-up
     */
    List<Ticket> getTicketsNeedingFollowUp();
    
    /**
     * Check if a lead needs follow-up
     * @param lead the lead to check
     * @return true if lead needs follow-up
     */
    boolean shouldFollowUpLead(Lead lead);
    
    /**
     * Check if a deal needs follow-up
     * @param deal the deal to check
     * @return true if deal needs follow-up
     */
    boolean shouldFollowUpDeal(Deal deal);
    
    /**
     * Check if a ticket needs follow-up
     * @param ticket the ticket to check
     * @return true if ticket needs follow-up
     */
    boolean shouldFollowUpTicket(Ticket ticket);
}