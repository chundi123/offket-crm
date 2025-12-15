package com.offket.crm.serviceimpl;

import com.offket.crm.model.Ticket;
import com.offket.crm.model.SLAState;
import com.offket.crm.repository.TicketRepository;
import com.offket.crm.service.NotificationService;
import com.offket.crm.service.SLAService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SLAServiceImpl implements SLAService {

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private NotificationService notificationService;

    @Override
    public void updateSLATimers() {
        List<Ticket> openTickets = ticketRepository.findByStatusNot(com.offket.crm.model.TicketStatus.CLOSED);
        for (Ticket ticket : openTickets) {
            updateTicketSLAState(ticket);
        }
    }

    @Override
    public void updateTicketSLAState(Ticket ticket) {
        SLAState newState = calculateSLAState(ticket);
        if (newState != ticket.getSlaState()) {
            ticket.setSlaState(newState);
            ticketRepository.save(ticket);

            // Send notifications for SLA warnings or breaches
            switch (newState) {
                case ACTIVE:
                    // No notification needed for active SLA
                    break;
                case WARNING:
                    notificationService.notifySLAWarning(ticket.getId(), ticket.getSubject());
                    break;
                case BREACHED:
                    notificationService.notifySLABreach(ticket.getId(), ticket.getSubject());
                    break;
            }
        }
    }

    @Override
    public SLAState calculateSLAState(Ticket ticket) {
        if (ticket.getSlaDeadline() == null) {
            return SLAState.ACTIVE;
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime deadline = ticket.getSlaDeadline();

        // If deadline has passed, SLA is breached
        if (now.isAfter(deadline)) {
            return SLAState.BREACHED;
        }

        // If we're within 25% of the time to deadline, issue warning
        LocalDateTime warningTime = deadline.minusHours(2); // Simple warning threshold
        if (now.isAfter(warningTime)) {
            return SLAState.WARNING;
        }

        return SLAState.ACTIVE;
    }

    @Override
    public List<Ticket> getTicketsWithBreachedSLA() {
        return ticketRepository.findBySlaState(SLAState.BREACHED);
    }

    @Override
    public List<Ticket> getTicketsWithWarningSLA() {
        return ticketRepository.findBySlaState(SLAState.WARNING);
    }

    @Override
    public void processSLAUpdates() {
        updateSLATimers();
    }
}