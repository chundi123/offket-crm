package com.offket.crm.serviceimpl;

import com.offket.crm.model.Ticket;
import com.offket.crm.model.TicketPriority;
import com.offket.crm.repository.TicketRepository;
import com.offket.crm.service.EscalationService;
import com.offket.crm.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EscalationServiceImpl implements EscalationService {

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private NotificationService notificationService;

    @Override
    public void autoEscalateTickets() {
        List<Ticket> ticketsForEscalation = getTicketsForEscalation();
        for (Ticket ticket : ticketsForEscalation) {
            escalateTicket(ticket);
        }
    }

    @Override
    public void escalateTicket(Ticket ticket) {
        // Simple escalation: increase priority by one level
        TicketPriority currentPriority = ticket.getPriority();
        TicketPriority newPriority = getNextPriorityLevel(currentPriority);

        if (newPriority != currentPriority) {
            ticket.setPriority(newPriority);
            ticketRepository.save(ticket);

            // Notify stakeholders of escalation
            notificationService.notifyTicketEscalated(
                ticket.getAssignedTo() != null ? ticket.getAssignedTo().getId() : null,
                ticket.getId(),
                ticket.getSubject()
            );
        }
    }

    @Override
    public List<Ticket> getTicketsForEscalation() {
        // Get tickets that are past due date or have breached SLA
        LocalDateTime now = LocalDateTime.now();
        return ticketRepository.findByDueDateBeforeAndStatusNot(now, com.offket.crm.model.TicketStatus.CLOSED);
    }

    @Override
    public void processEscalations() {
        autoEscalateTickets();
    }

    private TicketPriority getNextPriorityLevel(TicketPriority currentPriority) {
        switch (currentPriority) {
            case LOW:
                return TicketPriority.MEDIUM;
            case MEDIUM:
                return TicketPriority.HIGH;
            case HIGH:
                return TicketPriority.URGENT;
            case URGENT:
                return TicketPriority.URGENT; // Already at highest level
            default:
                return currentPriority;
        }
    }
}