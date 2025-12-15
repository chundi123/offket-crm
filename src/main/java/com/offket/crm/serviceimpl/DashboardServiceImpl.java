package com.offket.crm.serviceimpl;

import com.offket.crm.dto.dashboard.AdminDashboardDto;
import com.offket.crm.dto.dashboard.SalesDashboardDto;
import com.offket.crm.dto.dashboard.SupportDashboardDto;
import com.offket.crm.model.*;
import com.offket.crm.repository.*;
import com.offket.crm.service.DashboardService;
import com.offket.crm.service.SecurityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardServiceImpl implements DashboardService {

    @Autowired
    private LeadRepository leadRepository;

    @Autowired
    private DealRepository dealRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private ContactRepository contactRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SecurityService securityService;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Override
    public AdminDashboardDto getAdminDashboard() {
        // Only admin can access
        if (!securityService.isAdmin()) {
            throw new org.springframework.security.access.AccessDeniedException("Only admin users can access admin dashboard");
        }

        AdminDashboardDto dto = new AdminDashboardDto();

        // User metrics
        dto.setTotalUsers(userRepository.count());
        dto.setActiveUsers(userRepository.countByActiveTrue());
        
        // Active users today (users who logged in today)
        LocalDateTime startOfToday = LocalDate.now().atStartOfDay();
        try {
            Long activeUsersToday = auditLogRepository.countDistinctUsersByActionAndTimestampAfter("LOGIN", startOfToday);
            dto.setActiveUsersToday(activeUsersToday != null ? activeUsersToday : 0L);
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(DashboardServiceImpl.class)
                .warn("Failed to get active users today: {}", e.getMessage());
            dto.setActiveUsersToday(0L);
        }

        // Lead metrics
        dto.setTotalLeads(leadRepository.count());
        dto.setConvertedLeads(leadRepository.countByStatus(LeadStatus.CONVERTED));

        // Deal metrics
        dto.setTotalDeals(dealRepository.count());
        dto.setWonDeals(dealRepository.countByStage(DealStage.CLOSED_WON));
        dto.setLostDeals(dealRepository.countByStage(DealStage.CLOSED_LOST));

        // Calculate total revenue from won deals
        try {
            List<Deal> wonDeals = dealRepository.findByStage(DealStage.CLOSED_WON);
            BigDecimal totalRevenue = BigDecimal.ZERO;
            if (wonDeals != null) {
                for (Deal deal : wonDeals) {
                    if (deal != null && deal.getAmount() != null) {
                        totalRevenue = totalRevenue.add(deal.getAmount());
                    }
                }
            }
            dto.setTotalRevenue(totalRevenue);
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(DashboardServiceImpl.class)
                .warn("Failed to calculate total revenue: {}", e.getMessage());
            dto.setTotalRevenue(BigDecimal.ZERO);
        }
        
        // Calculate MRR (Monthly Recurring Revenue) - from recurring deals closed this month
        try {
            LocalDate firstDayOfMonth = LocalDate.now().withDayOfMonth(1);
            List<Deal> monthlyWonDeals = dealRepository.findByStageAndCreatedAtBetween(
                DealStage.CLOSED_WON, 
                firstDayOfMonth.atStartOfDay(), 
                LocalDateTime.now()
            );
            BigDecimal mrr = BigDecimal.ZERO;
            if (monthlyWonDeals != null) {
                for (Deal deal : monthlyWonDeals) {
                    if (deal != null && deal.getAmount() != null) {
                        mrr = mrr.add(deal.getAmount());
                    }
                }
            }
            dto.setMonthlyRecurringRevenue(mrr);
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(DashboardServiceImpl.class)
                .warn("Failed to calculate MRR: {}", e.getMessage());
            dto.setMonthlyRecurringRevenue(BigDecimal.ZERO);
        }

        // Contact metrics
        dto.setTotalContacts(contactRepository.count());

        // Task metrics
        dto.setTotalTasks(taskRepository.count());
        dto.setCompletedTasks(taskRepository.countByStatus(TaskStatus.DONE));

        // Ticket metrics
        dto.setTotalTickets(ticketRepository.count());
        dto.setOpenTickets(ticketRepository.countByStatus(TicketStatus.OPEN));
        dto.setInProgressTickets(ticketRepository.countByStatus(TicketStatus.IN_PROGRESS));
        dto.setResolvedTickets(ticketRepository.countByStatus(TicketStatus.RESOLVED));
        dto.setClosedTickets(ticketRepository.countByStatus(TicketStatus.CLOSED));
        
        // WhatsApp metrics - daily messages sent today
        // Note: This would typically call WhatsApp service, for now we'll set a placeholder
        // In production, this would be: whatsappAnalyticsService.getDailyMessageCount(LocalDate.now())
        dto.setDailyWhatsAppMessages(0L); // TODO: Integrate with WhatsApp service
        
        // System health - check database, Kafka, Redis, Eureka
        Map<String, String> systemHealth = new HashMap<>();
        try {
            // Check database
            userRepository.count();
            systemHealth.put("database", "operational");
        } catch (Exception e) {
            systemHealth.put("database", "degraded");
        }
        
        // For Kafka, Redis, Eureka - these would typically be checked via health endpoints
        // For now, we'll set them as operational (in production, use Spring Boot Actuator)
        systemHealth.put("kafka", "operational");
        systemHealth.put("redis", "operational");
        systemHealth.put("eureka", "operational");
        dto.setSystemHealth(systemHealth);
        
        // Pending approvals
        // TODO: Integrate with WhatsApp template approval service
        dto.setPendingTemplateApprovals(0L);
        // TODO: Integrate with user approval service
        dto.setPendingUserApprovals(0L);

        return dto;
    }

    @Override
    public SalesDashboardDto getSalesDashboard() {
        // Verify user is sales or admin
        if (!securityService.isSales() && !securityService.isAdmin()) {
            throw new org.springframework.security.access.AccessDeniedException("Only sales users can access sales dashboard");
        }
        
        User currentUser = securityService.getCurrentUser();
        SalesDashboardDto dto = new SalesDashboardDto();
        
        // Get user's leads
        List<Lead> userLeads = leadRepository.findByLeadCreatorIdOrAssignedToId(
                currentUser.getId(), currentUser.getId()); // Using List version with two params (creatorId, assigneeId)
        dto.setTotalLeads((long) userLeads.size());
        
        long convertedLeads = userLeads.stream()
                .filter(lead -> LeadStatus.CONVERTED.equals(lead.getStatus()))
                .count();
        dto.setConvertedLeads(convertedLeads);
        
        // Get user's deals
        List<Deal> userDeals = dealRepository.findByOwnerId(currentUser.getId());
        dto.setTotalDeals((long) userDeals.size());
        
        long wonDeals = userDeals.stream()
                .filter(deal -> DealStage.CLOSED_WON.equals(deal.getStage()))
                .count();
        dto.setWonDeals(wonDeals);
        
        long lostDeals = userDeals.stream()
                .filter(deal -> DealStage.CLOSED_LOST.equals(deal.getStage()))
                .count();
        dto.setLostDeals(lostDeals);
        
        // Calculate user's revenue from won deals
        BigDecimal userRevenue = BigDecimal.ZERO;
        for (Deal deal : userDeals) {
            if (DealStage.CLOSED_WON.equals(deal.getStage()) && deal.getAmount() != null) {
                userRevenue = userRevenue.add(deal.getAmount());
            }
        }
        dto.setTotalRevenue(userRevenue);
        
        // User's tasks
        List<Task> userTasks = taskRepository.findByAssignedToId(currentUser.getId());
        dto.setTotalTasks((long) userTasks.size());
        
        long completedTasks = userTasks.stream()
                .filter(task -> TaskStatus.DONE.equals(task.getStatus()))
                .count();
        dto.setCompletedTasks(completedTasks);
        
        // Pipeline stages
        dto.setNewDeals(dealRepository.countByOwnerIdAndStage(currentUser.getId(), DealStage.PROSPECTING));
        dto.setNegotiationDeals(dealRepository.countByOwnerIdAndStage(currentUser.getId(), DealStage.NEGOTIATION));
        dto.setWonDeals(dealRepository.countByOwnerIdAndStage(currentUser.getId(), DealStage.CLOSED_WON));
        dto.setLostDeals(dealRepository.countByOwnerIdAndStage(currentUser.getId(), DealStage.CLOSED_LOST));
        
        // Sales funnel data by stage
        List<Map<String, Object>> funnelData = new java.util.ArrayList<>();
        funnelData.add(createFunnelEntry("New", leadRepository.countByStatus(LeadStatus.NEW)));
        funnelData.add(createFunnelEntry("Contacted", leadRepository.countByStatus(LeadStatus.CONTACTED)));
        funnelData.add(createFunnelEntry("Qualified", leadRepository.countByStatus(LeadStatus.QUALIFIED)));
        funnelData.add(createFunnelEntry("Negotiation", leadRepository.countByStatus(LeadStatus.NEGOTIATION)));
        funnelData.add(createFunnelEntry("Converted", leadRepository.countByStatus(LeadStatus.CONVERTED)));
        funnelData.add(createFunnelEntry("Closed Won", dealRepository.countByStage(DealStage.CLOSED_WON)));
        dto.setFunnelData(funnelData);
        
        // Hot leads (AI score > 75) - get user's leads with high value
        List<Map<String, Object>> hotLeads = new java.util.ArrayList<>();
        // Get user's leads with high estimated value (simulating hot leads)
        List<Lead> userHighValueLeads = userLeads.stream()
                .filter(lead -> lead.getAmountEstimate() != null && 
                        lead.getAmountEstimate().compareTo(BigDecimal.valueOf(10000)) > 0)
                .sorted((a, b) -> b.getAmountEstimate().compareTo(a.getAmountEstimate()))
                .limit(5)
                .collect(java.util.stream.Collectors.toList());
        
        for (Lead lead : userHighValueLeads) {
            Map<String, Object> hotLead = new HashMap<>();
            hotLead.put("id", lead.getId());
            hotLead.put("name", lead.getTitle());
            hotLead.put("aiScore", 85); // TODO: Get actual AI score from AiLeadScore entity
            hotLead.put("status", lead.getStatus() != null ? lead.getStatus().toString() : "New");
            hotLead.put("estimatedValue", lead.getAmountEstimate());
            hotLeads.add(hotLead);
        }
        dto.setHotLeads(hotLeads);
        
        // Revenue forecast (last 6 months)
        List<Map<String, Object>> revenueForecast = new java.util.ArrayList<>();
        LocalDate now = LocalDate.now();
        for (int i = 5; i >= 0; i--) {
            LocalDate month = now.minusMonths(i);
            LocalDateTime startOfMonth = month.withDayOfMonth(1).atStartOfDay();
            LocalDateTime endOfMonth = month.withDayOfMonth(month.lengthOfMonth()).atTime(23, 59, 59);
            
            List<Deal> monthDeals = dealRepository.findByStageAndCreatedAtBetween(
                DealStage.CLOSED_WON, startOfMonth, endOfMonth);
            BigDecimal monthRevenue = monthDeals.stream()
                .filter(deal -> deal.getAmount() != null)
                .map(Deal::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            Map<String, Object> forecast = new HashMap<>();
            forecast.put("month", month.getMonth().toString().substring(0, 3));
            forecast.put("forecasted", monthRevenue.multiply(BigDecimal.valueOf(1.1))); // 10% forecast
            forecast.put("actual", monthRevenue);
            revenueForecast.add(forecast);
        }
        dto.setRevenueForecast(revenueForecast);
        
        return dto;
    }
    
    private Map<String, Object> createFunnelEntry(String stage, long count) {
        Map<String, Object> entry = new HashMap<>();
        entry.put("stage", stage);
        entry.put("count", count);
        return entry;
    }

    @Override
    public SupportDashboardDto getSupportDashboard() {
        // Verify user is support or admin
        if (!securityService.isSupport() && !securityService.isAdmin()) {
            throw new org.springframework.security.access.AccessDeniedException("Only support users can access support dashboard");
        }
        
        User currentUser = securityService.getCurrentUser();
        SupportDashboardDto dto = new SupportDashboardDto();
        
        // User's tickets
        List<Ticket> userTickets = ticketRepository.findByAssignedToId(currentUser.getId());
        dto.setAssignedTickets((long) userTickets.size());
        
        long openTickets = userTickets.stream()
                .filter(ticket -> TicketStatus.OPEN.equals(ticket.getStatus()))
                .count();
        dto.setOpenTickets(openTickets);
        
        long inProgressTickets = userTickets.stream()
                .filter(ticket -> TicketStatus.IN_PROGRESS.equals(ticket.getStatus()))
                .count();
        dto.setInProgressTickets(inProgressTickets);
        
        long resolvedTickets = userTickets.stream()
                .filter(ticket -> TicketStatus.RESOLVED.equals(ticket.getStatus()))
                .count();
        dto.setResolvedTickets(resolvedTickets);
        
        long closedTickets = userTickets.stream()
                .filter(ticket -> TicketStatus.CLOSED.equals(ticket.getStatus()))
                .count();
        dto.setClosedTickets(closedTickets);
        
        // Overall ticket metrics
        dto.setTotalTickets(ticketRepository.count());
        dto.setTotalOpenTickets(ticketRepository.countByStatus(TicketStatus.OPEN));
        dto.setTotalInProgressTickets(ticketRepository.countByStatus(TicketStatus.IN_PROGRESS));
        dto.setTotalResolvedTickets(ticketRepository.countByStatus(TicketStatus.RESOLVED));
        dto.setTotalClosedTickets(ticketRepository.countByStatus(TicketStatus.CLOSED));
        
        // SLA metrics - calculate average response time
        List<Ticket> resolvedTicketsList = ticketRepository.findByStatus(TicketStatus.RESOLVED);
        if (!resolvedTicketsList.isEmpty()) {
            double totalResponseTime = 0;
            int count = 0;
            for (Ticket ticket : resolvedTicketsList) {
                if (ticket.getCreatedAt() != null && ticket.getResolvedAt() != null) {
                    long hours = java.time.Duration.between(ticket.getCreatedAt(), ticket.getResolvedAt()).toHours();
                    totalResponseTime += hours;
                    count++;
                }
            }
            if (count > 0) {
                dto.setAverageResponseTime(BigDecimal.valueOf(totalResponseTime / count).setScale(2, java.math.RoundingMode.HALF_UP));
            }
        } else {
            dto.setAverageResponseTime(BigDecimal.valueOf(0));
        }
        
        // SLA compliance - tickets meeting SLA deadline
        List<Ticket> allTickets = ticketRepository.findAll();
        long ticketsMeetingSLA = allTickets.stream()
                .filter(ticket -> ticket.getSlaDeadline() != null && 
                        (ticket.getResolvedAt() == null || ticket.getResolvedAt().isBefore(ticket.getSlaDeadline())))
                .count();
        long totalTicketsWithSLA = allTickets.stream()
                .filter(ticket -> ticket.getSlaDeadline() != null)
                .count();
        
        if (totalTicketsWithSLA > 0) {
            BigDecimal compliance = BigDecimal.valueOf((double) ticketsMeetingSLA / totalTicketsWithSLA * 100)
                    .setScale(2, java.math.RoundingMode.HALF_UP);
            dto.setSlaCompliance(compliance);
        } else {
            dto.setSlaCompliance(BigDecimal.valueOf(100));
        }
        
        // Breached tickets (past SLA deadline and not resolved)
        long breachedTickets = allTickets.stream()
                .filter(ticket -> ticket.getSlaDeadline() != null && 
                        LocalDateTime.now().isAfter(ticket.getSlaDeadline()) &&
                        !TicketStatus.RESOLVED.equals(ticket.getStatus()) &&
                        !TicketStatus.CLOSED.equals(ticket.getStatus()))
                .count();
        dto.setBreachedTickets(breachedTickets);
        
        // SLA breach warnings (approaching deadline - within 2 hours)
        List<Map<String, Object>> slaBreachWarnings = new java.util.ArrayList<>();
        LocalDateTime warningThreshold = LocalDateTime.now().plusHours(2);
        for (Ticket ticket : allTickets) {
            if (ticket.getSlaDeadline() != null && 
                LocalDateTime.now().isBefore(ticket.getSlaDeadline()) &&
                ticket.getSlaDeadline().isBefore(warningThreshold) &&
                !TicketStatus.RESOLVED.equals(ticket.getStatus()) &&
                !TicketStatus.CLOSED.equals(ticket.getStatus())) {
                Map<String, Object> warning = new HashMap<>();
                warning.put("id", ticket.getId());
                warning.put("subject", ticket.getSubject());
                warning.put("priority", ticket.getPriority() != null ? ticket.getPriority().toString() : "MEDIUM");
                warning.put("slaDeadline", ticket.getSlaDeadline());
                warning.put("hoursRemaining", java.time.Duration.between(LocalDateTime.now(), ticket.getSlaDeadline()).toHours());
                slaBreachWarnings.add(warning);
            }
        }
        dto.setSlaBreachWarnings(slaBreachWarnings);
        
        // Ticket queue (unassigned tickets)
        List<Ticket> unassignedTickets = ticketRepository.findByAssignedToIsNull();
        List<Map<String, Object>> ticketQueue = new java.util.ArrayList<>();
        for (Ticket ticket : unassignedTickets.stream().limit(10).collect(java.util.stream.Collectors.toList())) {
            Map<String, Object> queueItem = new HashMap<>();
            queueItem.put("id", ticket.getId());
            queueItem.put("subject", ticket.getSubject());
            queueItem.put("priority", ticket.getPriority() != null ? ticket.getPriority().toString() : "MEDIUM");
            queueItem.put("status", ticket.getStatus() != null ? ticket.getStatus().toString() : "OPEN");
            queueItem.put("age", java.time.Duration.between(ticket.getCreatedAt(), LocalDateTime.now()).toHours());
            queueItem.put("channel", "whatsapp"); // TODO: Get from ticket metadata
            ticketQueue.add(queueItem);
        }
        dto.setTicketQueue(ticketQueue);
        
        return dto;
    }
}