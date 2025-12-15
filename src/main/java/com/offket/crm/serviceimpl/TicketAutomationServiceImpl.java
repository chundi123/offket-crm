package com.offket.crm.serviceimpl;

import com.offket.crm.model.Ticket;
import com.offket.crm.model.TicketStatus;
import com.offket.crm.model.User;
import com.offket.crm.repository.TicketRepository;
import com.offket.crm.repository.UserRepository;
import com.offket.crm.service.NotificationService;
import com.offket.crm.service.TicketAutomationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TicketAutomationServiceImpl implements TicketAutomationService {

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NotificationService notificationService;

    /**
     * Automatically escalate tickets based on priority and time thresholds
     * @param ticket the ticket to check for escalation
     */
    @Override
    public void autoEscalateTicket(Ticket ticket) {
        // If ticket is already closed/resolved, don't escalate
        if (TicketStatus.CLOSED.equals(ticket.getStatus()) || 
            TicketStatus.RESOLVED.equals(ticket.getStatus())) {
            return;
        }

        // Check if ticket should be escalated
        if (shouldEscalateTicket(ticket)) {
            // Escalate to a supervisor or admin
            List<User> admins = userRepository.findUsersByRoleName("ADMIN");
            
            if (!admins.isEmpty()) {
                // Assign to the first admin for now (in a real system, you might want more sophisticated logic)
                User admin = admins.get(0);
                ticket.setAssignedTo(admin);
                
                // Update ticket status
                ticket.setStatus(TicketStatus.IN_PROGRESS);
                
                // Save the ticket
                ticketRepository.save(ticket);
                
                // Notify the assigned admin
                notificationService.notifyTicketEscalated(admin.getId(), ticket.getId(), ticket.getSubject());
            }
        }
    }

    /**
     * Process ticket escalations for all open tickets
     * Runs every 30 minutes
     */
    @Override
    @Scheduled(cron = "0 */30 * * * ?") // Every 30 minutes
    public void processTicketEscalations() {
        List<Ticket> ticketsNeedingEscalation = getTicketsNeedingEscalation();
        
        for (Ticket ticket : ticketsNeedingEscalation) {
            autoEscalateTicket(ticket);
        }
    }

    /**
     * Get tickets that need escalation
     * @return List of tickets that may need escalation
     */
    @Override
    public List<Ticket> getTicketsNeedingEscalation() {
        // Get all open tickets
        return ticketRepository.findByStatusNotIn(List.of(TicketStatus.CLOSED, TicketStatus.RESOLVED));
    }

    /**
     * Check if a ticket should be escalated based on SLA deadlines
     * @param ticket the ticket to check
     * @return true if ticket should be escalated
     */
    @Override
    public boolean shouldEscalateTicket(Ticket ticket) {
        // If there's no SLA deadline, we can't escalate based on time
        if (ticket.getSlaDeadline() == null) {
            return false;
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime slaDeadline = ticket.getSlaDeadline();

        // If we've passed the SLA deadline, escalate immediately
        if (now.isAfter(slaDeadline)) {
            return true;
        }

        // Escalation thresholds based on priority:
        // URGENT: Escalate 30 minutes before deadline
        // HIGH: Escalate 2 hours before deadline
        // MEDIUM: Escalate 1 day before deadline
        // LOW: Escalate 3 days before deadline

        switch (ticket.getPriority()) {
            case URGENT:
                return now.isAfter(slaDeadline.minusMinutes(30));
            case HIGH:
                return now.isAfter(slaDeadline.minusHours(2));
            case MEDIUM:
                return now.isAfter(slaDeadline.minusDays(1));
            case LOW:
                return now.isAfter(slaDeadline.minusDays(3));
            default:
                return false;
        }
    }
}