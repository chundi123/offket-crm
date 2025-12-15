package com.offket.crm.service;

import com.offket.crm.model.Ticket;
import org.springframework.scheduling.annotation.Scheduled;

import java.util.List;

public interface EscalationService {
    void autoEscalateTickets();
    void escalateTicket(Ticket ticket);
    List<Ticket> getTicketsForEscalation();
    
    // Scheduled methods
    @Scheduled(fixedRate = 300000) // Run every 5 minutes
    void processEscalations();
}