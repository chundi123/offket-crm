package com.offket.ticketservice.service;

import com.offket.ticketservice.model.SLAState;
import com.offket.ticketservice.model.Ticket;

import java.util.List;

public interface SLAService {

    void updateSLATimers();

    void updateTicketSLAState(Ticket ticket);

    SLAState calculateSLAState(Ticket ticket);

    List<Ticket> getTicketsWithBreachedSLA();

    List<Ticket> getTicketsWithWarningSLA();

    void processSLAUpdates();
}

