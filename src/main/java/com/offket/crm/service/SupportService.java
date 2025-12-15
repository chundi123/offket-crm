package com.offket.crm.service;

import com.offket.crm.model.SupportTicket;
import java.util.List;

public interface SupportService {
    SupportTicket createTicket(SupportTicket ticket);
    List<SupportTicket> getAllTickets();
    List<SupportTicket> getTicketsByStatus(String status);
    List<SupportTicket> getRecentTickets();
}