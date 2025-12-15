package com.offket.crm.serviceimpl;

import com.offket.crm.model.Lead;
import com.offket.crm.model.LeadStatus;
import com.offket.crm.model.Deal;
import com.offket.crm.model.DealStage;
import com.offket.crm.model.Ticket;
import com.offket.crm.model.TicketStatus;
import com.offket.crm.repository.LeadRepository;
import com.offket.crm.repository.DealRepository;
import com.offket.crm.repository.TicketRepository;
import com.offket.crm.service.FollowUpAutomationService;
import com.offket.crm.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FollowUpAutomationServiceImpl implements FollowUpAutomationService {

    @Autowired
    private LeadRepository leadRepository;

    @Autowired
    private DealRepository dealRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private NotificationService notificationService;

    /**
     * Send follow-up reminders for leads
     * Runs daily at 9 AM
     */
    @Override
    @Scheduled(cron = "0 0 9 * * ?") // Daily at 9 AM
    public void sendLeadFollowUpReminders() {
        List<Lead> leadsNeedingFollowUp = getLeadsNeedingFollowUp();
        
        for (Lead lead : leadsNeedingFollowUp) {
            if (lead.getAssignedTo() != null) {
                notificationService.notifyLeadFollowUp(
                    lead.getAssignedTo().getId(), 
                    lead.getId(), 
                    lead.getTitle()
                );
            }
        }
    }

    /**
     * Send follow-up reminders for deals
     * Runs daily at 10 AM
     */
    @Override
    @Scheduled(cron = "0 0 10 * * ?") // Daily at 10 AM
    public void sendDealFollowUpReminders() {
        List<Deal> dealsNeedingFollowUp = getDealsNeedingFollowUp();
        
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

    /**
     * Send follow-up reminders for tickets
     * Runs daily at 11 AM
     */
    @Override
    @Scheduled(cron = "0 0 11 * * ?") // Daily at 11 AM
    public void sendTicketFollowUpReminders() {
        List<Ticket> ticketsNeedingFollowUp = getTicketsNeedingFollowUp();
        
        for (Ticket ticket : ticketsNeedingFollowUp) {
            if (ticket.getAssignedTo() != null) {
                notificationService.notifyTicketFollowUp(
                    ticket.getAssignedTo().getId(), 
                    ticket.getId(), 
                    ticket.getSubject()
                );
            }
        }
    }

    /**
     * Get leads that need follow-up
     * @return List of leads needing follow-up
     */
    @Override
    public List<Lead> getLeadsNeedingFollowUp() {
        // Get leads that are in certain statuses and haven't been updated recently
        LocalDateTime oneWeekAgo = LocalDateTime.now().minusDays(7);
        return leadRepository.findByStatusInAndUpdatedAtBefore(
            List.of(LeadStatus.NEW, LeadStatus.CONTACTED, LeadStatus.QUALIFIED),
            oneWeekAgo
        );
    }

    /**
     * Get deals that need follow-up
     * @return List of deals needing follow-up
     */
    @Override
    public List<Deal> getDealsNeedingFollowUp() {
        // Get deals that are in active stages and haven't been updated recently
        LocalDateTime oneWeekAgo = LocalDateTime.now().minusDays(7);
        return dealRepository.findByStageInAndUpdatedAtBefore(
            List.of(DealStage.PROSPECTING, DealStage.QUALIFICATION, DealStage.NEEDS_ANALYSIS, 
                    DealStage.VALUE_PROPOSITION, DealStage.PROPOSAL, DealStage.NEGOTIATION),
            oneWeekAgo
        );
    }

    /**
     * Get tickets that need follow-up
     * @return List of tickets needing follow-up
     */
    @Override
    public List<Ticket> getTicketsNeedingFollowUp() {
        // Get open tickets that haven't been updated recently
        LocalDateTime twoDaysAgo = LocalDateTime.now().minusDays(2);
        return ticketRepository.findByStatusInAndUpdatedAtBefore(
            List.of(TicketStatus.OPEN, TicketStatus.IN_PROGRESS),
            twoDaysAgo
        );
    }

    /**
     * Check if a lead needs follow-up
     * @param lead the lead to check
     * @return true if lead needs follow-up
     */
    @Override
    public boolean shouldFollowUpLead(Lead lead) {
        // Check if lead is in a follow-up worthy status
        if (!List.of(LeadStatus.NEW, LeadStatus.CONTACTED, LeadStatus.QUALIFIED).contains(lead.getStatus())) {
            return false;
        }

        // Check if lead hasn't been updated in a week
        if (lead.getUpdatedAt() != null) {
            LocalDateTime oneWeekAgo = LocalDateTime.now().minusDays(7);
            return lead.getUpdatedAt().isBefore(oneWeekAgo);
        }

        return false;
    }

    /**
     * Check if a deal needs follow-up
     * @param deal the deal to check
     * @return true if deal needs follow-up
     */
    @Override
    public boolean shouldFollowUpDeal(Deal deal) {
        // Check if deal is in an active stage
        if (List.of(DealStage.CLOSED_WON, DealStage.CLOSED_LOST).contains(deal.getStage())) {
            return false;
        }

        // Check if deal hasn't been updated in a week
        if (deal.getUpdatedAt() != null) {
            LocalDateTime oneWeekAgo = LocalDateTime.now().minusDays(7);
            return deal.getUpdatedAt().isBefore(oneWeekAgo);
        }

        return false;
    }

    /**
     * Check if a ticket needs follow-up
     * @param ticket the ticket to check
     * @return true if ticket needs follow-up
     */
    @Override
    public boolean shouldFollowUpTicket(Ticket ticket) {
        // Check if ticket is open
        if (!List.of(TicketStatus.OPEN, TicketStatus.IN_PROGRESS).contains(ticket.getStatus())) {
            return false;
        }

        // Check if ticket hasn't been updated in 2 days
        if (ticket.getUpdatedAt() != null) {
            LocalDateTime twoDaysAgo = LocalDateTime.now().minusDays(2);
            return ticket.getUpdatedAt().isBefore(twoDaysAgo);
        }

        return false;
    }
}