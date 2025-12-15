package com.offket.crm.service;

import com.offket.crm.model.Ticket;
import java.util.List;

public interface TicketAutomationService {
    
    /**
     * Automatically escalate tickets based on priority and time thresholds
     * @param ticket the ticket to check for escalation
     */
    void autoEscalateTicket(Ticket ticket);
    
    /**
     * Process ticket escalations for all open tickets
     */
    void processTicketEscalations();
    
    /**
     * Get tickets that need escalation
     * @return List of tickets that may need escalation
     */
    List<Ticket> getTicketsNeedingEscalation();
    
    /**
     * Check if a ticket should be escalated based on SLA deadlines
     * @param ticket the ticket to check
     * @return true if ticket should be escalated
     */
    boolean shouldEscalateTicket(Ticket ticket);
}