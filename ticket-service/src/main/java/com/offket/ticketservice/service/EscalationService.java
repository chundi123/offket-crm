package com.offket.ticketservice.service;

import com.offket.ticketservice.model.Ticket;

import java.util.List;

public interface EscalationService {

    void autoEscalateTickets();

    void escalateTicket(Ticket ticket);

    List<Ticket> getTicketsForEscalation();

    void processEscalations();
}

