package com.offket.crm.serviceimpl;

import com.offket.crm.model.LeadStatus;
import com.offket.crm.model.DealStage;
import com.offket.crm.model.TicketStatus;
import com.offket.crm.repository.LeadRepository;
import com.offket.crm.repository.DealRepository;
import com.offket.crm.repository.TicketRepository;
import com.offket.crm.repository.ContactRepository;
import com.offket.crm.service.CRMAnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class CRMAnalyticsServiceImpl implements CRMAnalyticsService {

    @Autowired
    private LeadRepository leadRepository;

    @Autowired
    private DealRepository dealRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private ContactRepository contactRepository;

    @Override
    public Map<String, Object> getCRMStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        // Overall counts
        stats.put("totalLeads", leadRepository.count());
        stats.put("totalDeals", dealRepository.count());
        stats.put("totalTickets", ticketRepository.count());
        stats.put("totalContacts", contactRepository.count());
        
        // Lead statistics
        stats.put("leadsByStatus", Map.of(
            "new", leadRepository.countByStatus(LeadStatus.NEW),
            "contacted", leadRepository.countByStatus(LeadStatus.CONTACTED),
            "qualified", leadRepository.countByStatus(LeadStatus.QUALIFIED),
            "converted", leadRepository.countByStatus(LeadStatus.CONVERTED),
            "lost", leadRepository.countByStatus(LeadStatus.LOST)
        ));
        
        // Deal statistics
        stats.put("dealsByStage", Map.of(
            "prospecting", dealRepository.countByStage(DealStage.PROSPECTING),
            "qualification", dealRepository.countByStage(DealStage.QUALIFICATION),
            "proposal", dealRepository.countByStage(DealStage.PROPOSAL),
            "negotiation", dealRepository.countByStage(DealStage.NEGOTIATION),
            "won", dealRepository.countByStage(DealStage.CLOSED_WON),
            "lost", dealRepository.countByStage(DealStage.CLOSED_LOST)
        ));
        
        // Ticket statistics
        long openTickets = ticketRepository.countByStatus(TicketStatus.OPEN);
        long inProgressTickets = ticketRepository.countByStatus(TicketStatus.IN_PROGRESS);
        long resolvedTickets = ticketRepository.countByStatus(TicketStatus.RESOLVED);
        long closedTickets = ticketRepository.countByStatus(TicketStatus.CLOSED);
        
        stats.put("ticketsByStatus", Map.of(
            "open", openTickets,
            "inProgress", inProgressTickets,
            "resolved", resolvedTickets,
            "closed", closedTickets
        ));
        
        return stats;
    }

    @Override
    public Map<String, Object> getSalesStatistics() {
        Map<String, Object> salesStats = new HashMap<>();
        
        long totalLeads = leadRepository.count();
        long qualifiedLeads = leadRepository.countByStatus(LeadStatus.QUALIFIED);
        long convertedLeads = leadRepository.countByStatus(LeadStatus.CONVERTED);
        
        long totalDeals = dealRepository.count();
        long wonDeals = dealRepository.countByStage(DealStage.CLOSED_WON);
        long activeDeals = totalDeals - wonDeals - dealRepository.countByStage(DealStage.CLOSED_LOST);
        
        salesStats.put("totalLeads", totalLeads);
        salesStats.put("qualifiedLeads", qualifiedLeads);
        salesStats.put("convertedLeads", convertedLeads);
        salesStats.put("totalDeals", totalDeals);
        salesStats.put("wonDeals", wonDeals);
        salesStats.put("activeDeals", activeDeals);
        
        // Calculate conversion rates
        if (totalLeads > 0) {
            salesStats.put("leadToDealConversionRate", (double) convertedLeads / totalLeads * 100);
        }
        if (totalDeals > 0) {
            salesStats.put("dealWinRate", (double) wonDeals / totalDeals * 100);
        }
        
        return salesStats;
    }

    @Override
    public Map<String, Object> getLeadsStatistics() {
        Map<String, Object> leadsStats = new HashMap<>();
        
        leadsStats.put("total", leadRepository.count());
        leadsStats.put("new", leadRepository.countByStatus(LeadStatus.NEW));
        leadsStats.put("contacted", leadRepository.countByStatus(LeadStatus.CONTACTED));
        leadsStats.put("qualified", leadRepository.countByStatus(LeadStatus.QUALIFIED));
        leadsStats.put("converted", leadRepository.countByStatus(LeadStatus.CONVERTED));
        leadsStats.put("lost", leadRepository.countByStatus(LeadStatus.LOST));
        
        return leadsStats;
    }

    @Override
    public Map<String, Object> getDealsStatistics() {
        Map<String, Object> dealsStats = new HashMap<>();
        
        dealsStats.put("total", dealRepository.count());
        dealsStats.put("prospecting", dealRepository.countByStage(DealStage.PROSPECTING));
        dealsStats.put("qualification", dealRepository.countByStage(DealStage.QUALIFICATION));
        dealsStats.put("proposal", dealRepository.countByStage(DealStage.PROPOSAL));
        dealsStats.put("negotiation", dealRepository.countByStage(DealStage.NEGOTIATION));
        dealsStats.put("won", dealRepository.countByStage(DealStage.CLOSED_WON));
        dealsStats.put("lost", dealRepository.countByStage(DealStage.CLOSED_LOST));
        
        return dealsStats;
    }

    @Override
    public Map<String, Object> getTicketsStatistics() {
        Map<String, Object> ticketsStats = new HashMap<>();
        
        ticketsStats.put("total", ticketRepository.count());
        ticketsStats.put("open", ticketRepository.countByStatus(TicketStatus.OPEN));
        ticketsStats.put("inProgress", ticketRepository.countByStatus(TicketStatus.IN_PROGRESS));
        ticketsStats.put("resolved", ticketRepository.countByStatus(TicketStatus.RESOLVED));
        ticketsStats.put("closed", ticketRepository.countByStatus(TicketStatus.CLOSED));
        
        return ticketsStats;
    }
}

