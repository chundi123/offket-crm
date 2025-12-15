package com.offket.ticketservice.service.impl;

import com.offket.ticketservice.model.EscalationRule;
import com.offket.ticketservice.model.Ticket;
import com.offket.ticketservice.model.TicketPriority;
import com.offket.ticketservice.model.TicketStatus;
import com.offket.ticketservice.repository.EscalationRuleRepository;
import com.offket.ticketservice.repository.TicketRepository;
import com.offket.ticketservice.service.EscalationService;
import com.offket.ticketservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class EscalationServiceImpl implements EscalationService {

    private final TicketRepository ticketRepository;
    private final EscalationRuleRepository escalationRuleRepository;
    private final NotificationService notificationService;

    @Value("${sla.escalation.enabled:true}")
    private boolean escalationEnabled;

    @Override
    @Transactional
    public void autoEscalateTickets() {
        if (!escalationEnabled) {
            return;
        }

        List<Ticket> ticketsForEscalation = getTicketsForEscalation();
        log.info("Found {} tickets for escalation", ticketsForEscalation.size());

        for (Ticket ticket : ticketsForEscalation) {
            escalateTicket(ticket);
        }
    }

    @Override
    @Transactional
    public void escalateTicket(Ticket ticket) {
        if (ticket.getEscalated() != null && ticket.getEscalated()) {
            log.debug("Ticket {} already escalated, skipping", ticket.getTicketNumber());
            return;
        }

        if (ticket.getStatus() == TicketStatus.CLOSED || ticket.getStatus() == TicketStatus.RESOLVED) {
            return;
        }

        // Find escalation rule for this ticket's priority
        Optional<EscalationRule> ruleOpt = escalationRuleRepository
                .findByPriorityAndOrganizationIdAndIsActiveTrue(
                        ticket.getPriority(), 
                        ticket.getOrganizationId());

        if (ruleOpt.isEmpty()) {
            // Try without organization filter
            List<EscalationRule> rules = escalationRuleRepository
                    .findByPriorityAndIsActiveTrue(ticket.getPriority());
            if (!rules.isEmpty()) {
                ruleOpt = Optional.of(rules.get(0));
            }
        }

        if (ruleOpt.isEmpty()) {
            log.debug("No escalation rule found for priority {}", ticket.getPriority());
            return;
        }

        EscalationRule rule = ruleOpt.get();
        Instant now = Instant.now();
        long minutesSinceCreation = ChronoUnit.MINUTES.between(ticket.getCreatedAt(), now);

        // Check if ticket should be escalated based on time
        if (minutesSinceCreation >= rule.getEscalationAfterMinutes()) {
            log.info("Escalating ticket {} after {} minutes", 
                    ticket.getTicketNumber(), minutesSinceCreation);

            // Increase priority if configured
            if (rule.getIncreasePriority() != null && rule.getIncreasePriority()) {
                TicketPriority newPriority = getNextPriorityLevel(ticket.getPriority());
                if (newPriority != ticket.getPriority()) {
                    ticket.setPriority(newPriority);
                    log.info("Ticket {} priority increased to {}", 
                            ticket.getTicketNumber(), newPriority);
                }
            }

            // Assign to escalation user or queue
            if (rule.getEscalateToUserId() != null) {
                ticket.setEscalatedToUserId(rule.getEscalateToUserId());
                ticket.setAssignedToUserId(rule.getEscalateToUserId());
            } else if (rule.getEscalateToQueueId() != null) {
                ticket.setQueueId(rule.getEscalateToQueueId());
            }

            ticket.setEscalated(true);
            ticket.setEscalationCount(
                    (ticket.getEscalationCount() != null ? ticket.getEscalationCount() : 0) + 1);

            ticketRepository.save(ticket);

            // Send notification
            notificationService.notifyTicketEscalated(ticket);
        }
    }

    @Override
    public List<Ticket> getTicketsForEscalation() {
        Instant now = Instant.now();
        
        // Get tickets that are overdue or approaching SLA breach
        List<Ticket> overdueTickets = ticketRepository.findOverdueTickets(now);
        List<Ticket> approachingSlaTickets = ticketRepository.findTicketsWithApproachingSla(
                now.plus(1, ChronoUnit.HOURS));

        // Combine and filter out already escalated or closed tickets
        return java.util.stream.Stream.concat(overdueTickets.stream(), approachingSlaTickets.stream())
                .distinct()
                .filter(t -> t.getStatus() != TicketStatus.CLOSED && 
                            t.getStatus() != TicketStatus.RESOLVED)
                .filter(t -> t.getEscalated() == null || !t.getEscalated())
                .toList();
    }

    @Override
    @Scheduled(fixedRateString = "${sla.escalation.check-interval-ms:300000}")
    public void processEscalations() {
        if (!escalationEnabled) {
            return;
        }
        log.debug("Running scheduled escalation check");
        autoEscalateTickets();
    }

    private TicketPriority getNextPriorityLevel(TicketPriority current) {
        return switch (current) {
            case LOW -> TicketPriority.MEDIUM;
            case MEDIUM -> TicketPriority.HIGH;
            case HIGH -> TicketPriority.URGENT;
            case URGENT -> TicketPriority.URGENT; // Already at highest
        };
    }
}

