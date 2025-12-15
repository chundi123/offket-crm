package com.offket.ticketservice.service;

import com.offket.ticketservice.model.NotificationChannel;
import com.offket.ticketservice.model.Ticket;

public interface NotificationService {

    void notifyTicketCreated(Ticket ticket);

    void notifyTicketUpdated(Ticket ticket, String updateMessage);

    void notifyTicketEscalated(Ticket ticket);

    void notifySLAWarning(Ticket ticket);

    void notifySLABreach(Ticket ticket);

    void notifyTicketResolved(Ticket ticket);

    void notifyTicketClosed(Ticket ticket);

    void sendNotification(Ticket ticket, NotificationChannel channel, String recipient, 
                         String subject, String message);
}

