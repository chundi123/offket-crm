package com.offket.crm.service;

import com.offket.crm.model.Ticket;
import com.offket.crm.model.SLAState;
import org.springframework.scheduling.annotation.Scheduled;

import java.util.List;

public interface SLAService {
    void updateSLATimers();
    void updateTicketSLAState(Ticket ticket);
    SLAState calculateSLAState(Ticket ticket);
    List<Ticket> getTicketsWithBreachedSLA();
    List<Ticket> getTicketsWithWarningSLA();
    
    // Scheduled methods
    @Scheduled(fixedRate = 60000) // Run every minute
    void processSLAUpdates();
}