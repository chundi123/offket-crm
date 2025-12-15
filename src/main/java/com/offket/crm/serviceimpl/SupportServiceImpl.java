package com.offket.crm.serviceimpl;

import com.offket.crm.model.SupportTicket;
import org.springframework.data.domain.Sort;
import com.offket.crm.repository.SupportTicketRepository;
import com.offket.crm.service.SupportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SupportServiceImpl implements SupportService {

    @Autowired
    private SupportTicketRepository ticketRepository;

    @Override
    public SupportTicket createTicket(SupportTicket ticket) {
        ticket.setStatus("OPEN");
        return ticketRepository.save(ticket);
    }

    @Override
    public List<SupportTicket> getAllTickets() {
        return ticketRepository.findAll();
    }
    @Override
    public List<SupportTicket> getTicketsByStatus(String status) {
        return ticketRepository.findByStatus(status);
    }
    @Override
    public List<SupportTicket> getRecentTickets() {
        return ticketRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
    }
}