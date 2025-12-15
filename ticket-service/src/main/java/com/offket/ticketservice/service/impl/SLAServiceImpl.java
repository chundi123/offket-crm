package com.offket.ticketservice.service.impl;

import com.offket.ticketservice.model.SLAState;
import com.offket.ticketservice.model.Ticket;
import com.offket.ticketservice.model.TicketStatus;
import com.offket.ticketservice.repository.TicketRepository;
import com.offket.ticketservice.service.NotificationService;
import com.offket.ticketservice.service.SLAService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SLAServiceImpl implements SLAService {

    private final TicketRepository ticketRepository;
    private final NotificationService notificationService;

    @Value("${sla.warning-threshold-percent:25}")
    private int warningThresholdPercent;

    @Override
    @Transactional
    public void updateSLATimers() {
        List<Ticket> openTickets = ticketRepository.findAll().stream()
                .filter(t -> t.getStatus() != TicketStatus.CLOSED && t.getStatus() != TicketStatus.RESOLVED)
                .filter(t -> t.getSlaDeadline() != null)
                .toList();

        log.debug("Updating SLA timers for {} tickets", openTickets.size());

        for (Ticket ticket : openTickets) {
            updateTicketSLAState(ticket);
        }
    }

    @Override
    @Transactional
    public void updateTicketSLAState(Ticket ticket) {
        SLAState newState = calculateSLAState(ticket);
        if (newState != ticket.getSlaState()) {
            SLAState oldState = ticket.getSlaState();
            ticket.setSlaState(newState);
            ticketRepository.save(ticket);

            log.info("Ticket {} SLA state changed from {} to {}", 
                    ticket.getTicketNumber(), oldState, newState);

            // Send notifications for SLA warnings or breaches
            switch (newState) {
                case WARNING:
                    notificationService.notifySLAWarning(ticket);
                    break;
                case BREACHED:
                    notificationService.notifySLABreach(ticket);
                    break;
                default:
                    break;
            }
        }
    }

    @Override
    public SLAState calculateSLAState(Ticket ticket) {
        if (ticket.getSlaDeadline() == null) {
            return SLAState.ACTIVE;
        }

        if (ticket.getStatus() == TicketStatus.CLOSED || ticket.getStatus() == TicketStatus.RESOLVED) {
            return SLAState.RESOLVED;
        }

        Instant now = Instant.now();
        Instant deadline = ticket.getSlaDeadline();

        // If deadline has passed, SLA is breached
        if (now.isAfter(deadline)) {
            return SLAState.BREACHED;
        }

        // Calculate time remaining
        long totalMinutes = ChronoUnit.MINUTES.between(ticket.getCreatedAt(), deadline);
        long remainingMinutes = ChronoUnit.MINUTES.between(now, deadline);
        
        if (totalMinutes > 0) {
            int remainingPercent = (int) ((remainingMinutes * 100) / totalMinutes);
            
            // If we're within warning threshold, issue warning
            if (remainingPercent <= warningThresholdPercent) {
                return SLAState.WARNING;
            }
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
    @Scheduled(fixedRateString = "${sla.update-interval-ms:60000}")
    public void processSLAUpdates() {
        log.debug("Running scheduled SLA update");
        updateSLATimers();
    }
}

