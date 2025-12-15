package com.offket.crm.service;

import com.offket.crm.dto.PageResponse;
import com.offket.crm.dto.ticket.TicketRequest;
import com.offket.crm.dto.ticket.TicketResponse;
import com.offket.crm.model.Ticket;
import com.offket.crm.model.TicketStatus;
import com.offket.crm.model.TicketPriority;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface TicketService {
    PageResponse<TicketResponse> listTickets(Pageable pageable);
    TicketResponse getTicket(Long id);
    TicketResponse createTicket(TicketRequest ticketRequest);
    TicketResponse updateTicket(Long id, TicketRequest ticketRequest);
    void deleteTicket(Long id);
    TicketResponse updateTicketStatus(Long id, TicketStatus status);
    TicketResponse updateTicketPriority(Long id, TicketPriority priority);
    TicketResponse assignTicketToUser(Long ticketId, Long userId);
    
    // Priority & Status management
    Map<TicketPriority, Integer> getTicketCountByPriority();
    Map<TicketStatus, Integer> getTicketCountByStatus();
    List<Ticket> getTicketsByPriority(TicketPriority priority);
    List<Ticket> getTicketsByStatus(TicketStatus status);
    void bulkUpdateTicketStatus(List<Long> ticketIds, TicketStatus status);
    void bulkUpdateTicketPriority(List<Long> ticketIds, TicketPriority priority);
    
    // Additional helper methods
    List<Ticket> getOverdueTickets();
    List<Ticket> getUnassignedTickets();
    void closeExpiredTickets();
}