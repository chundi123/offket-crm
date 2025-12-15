package com.offket.crm.serviceimpl;

import com.offket.crm.dto.*;
import com.offket.crm.model.*;
import com.offket.crm.repository.*;
import com.offket.crm.service.ReportService;
import com.offket.crm.service.ReportExportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportServiceImpl implements ReportService {

    @Autowired
    private DealRepository dealRepository;

    @Autowired
    private LeadRepository leadRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private TicketRepository ticketRepository;
    
    @Autowired
    private ReportExportService reportExportService;

    // ---------- SALES / DEALS ----------

    @Override
    public SalesReportResponse getSalesReport() {
        List<Deal> deals = dealRepository.findAll();

        long totalDeals = deals.size();
        double totalOpenValue = 0.0;
        double totalWonValue = 0.0;
        double totalLostValue = 0.0;
        Map<String, Long> dealsByStage = new HashMap<>();

        for (Deal d : deals) {
            String stageName = d.getStage() != null ? d.getStage().name() : "UNKNOWN";
            dealsByStage.put(stageName, dealsByStage.getOrDefault(stageName, 0L) + 1);

            BigDecimal val = d.getValue();
            double v = (val == null) ? 0.0 : val.doubleValue();

            if (d.getStage() == DealStage.CLOSED_WON) {
                totalWonValue += v;
            } else if (d.getStage() == DealStage.CLOSED_LOST) {
                totalLostValue += v;
            } else {
                totalOpenValue += v;
            }
        }

        SalesReportResponse res = new SalesReportResponse();
        res.setTotalDeals(totalDeals);
        res.setTotalOpenValue(totalOpenValue);
        res.setTotalWonValue(totalWonValue);
        res.setTotalLostValue(totalLostValue);
        res.setDealsByStage(dealsByStage);
        return res;
    }
    
    @Override
    public List<SalesReportResponse> getSalesReport(LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate != null ? startDate.atStartOfDay() : LocalDateTime.now().minusDays(30);
        LocalDateTime end = endDate != null ? endDate.atTime(23, 59, 59) : LocalDateTime.now();
        
        List<Deal> deals = dealRepository.findByCreatedAtBetween(start, end);
        
        // Group by date
        Map<LocalDate, List<Deal>> dealsByDate = deals.stream()
                .collect(Collectors.groupingBy(deal -> deal.getCreatedAt().toLocalDate()));
        
        return dealsByDate.entrySet().stream().map(entry -> {
            SalesReportResponse report = new SalesReportResponse();
            report.setDate(entry.getKey());
            
            long totalDeals = entry.getValue().size();
            double totalWonValue = entry.getValue().stream()
                    .filter(deal -> deal.getStage() == DealStage.CLOSED_WON)
                    .mapToDouble(deal -> deal.getValue() != null ? deal.getValue().doubleValue() : 0.0)
                    .sum();
            
            report.setTotalDeals(totalDeals);
            report.setTotalWonValue(totalWonValue);
            return report;
        }).collect(Collectors.toList());
    }

    // ---------- LEADS ----------

    @Override
    public LeadReportResponse getLeadReport() {
        List<Lead> leads = leadRepository.findAll();

        long totalLeads = leads.size();
        Map<String, Long> leadsByStatus = new HashMap<>();
        Map<String, Long> leadsBySource = new HashMap<>();

        for(Lead l : leads) {
            String status = l.getStatus() != null ? l.getStatus().name() : "UNKNOWN";
            String source = l.getSource() != null ? l.getSource().name() : "UNKNOWN";

            leadsByStatus.put(status, leadsByStatus.getOrDefault(status, 0L) + 1);
            leadsBySource.put(source, leadsBySource.getOrDefault(source, 0L) + 1);
        }

        LeadReportResponse res = new LeadReportResponse();
        res.setTotalLeads(totalLeads);
        res.setLeadsByStatus(leadsByStatus);
        res.setLeadsBySource(leadsBySource);
        return res;
    }

    // ---------- TASKS ----------

    @Override
    public TaskReportResponse getTaskReport() {
        List<Task> tasks = taskRepository.findAll();

        long totalTasks = tasks.size();
        Map<String, Long> tasksByStatus = new HashMap<>();
        Map<String, Long> tasksByPriority = new HashMap<>();
        long overdueTasks = 0;

        LocalDateTime now = LocalDateTime.now();

        for (Task t : tasks) {
            String status = (t.getStatus() != null) ? t.getStatus().name() : "UNKNOWN";
            String priority = (t.getPriority() != null) ? t.getPriority().name() : "UNKNOWN";

            tasksByStatus.put(status, tasksByStatus.getOrDefault(status, 0L) + 1);
            tasksByPriority.put(priority, tasksByPriority.getOrDefault(priority, 0L) + 1);

            if (t.getDueDate() != null && t.getDueDate().isBefore(now)) {
                overdueTasks++;
            }
        }

        TaskReportResponse res = new TaskReportResponse();
        res.setTotalTasks(totalTasks);
        res.setTasksByStatus(tasksByStatus);
        res.setTasksByPriority(tasksByPriority);
        res.setOverdueTasks(overdueTasks);
        return res;
    }

    // ---------- SUPPORT / TICKETS ----------

    @Override
    public TicketReportResponse getSupportReport() {
        List<Ticket> tickets = ticketRepository.findAll();

        long totalTickets = tickets.size();
        Map<String, Long> ticketsByStatus= new HashMap<>();
        long closedCount = 0;
        long totalResolutionMinutes = 0;

        for (Ticket t : tickets) {
            String status = t.getStatus() != null ? t.getStatus().name() : "UNKNOWN";
            ticketsByStatus.put(status, ticketsByStatus.getOrDefault(status, 0L) + 1);

            if (t.getStatus() == TicketStatus.CLOSED && t.getClosedAt() != null && t.getCreatedAt() != null) {
                long minutes = Duration.between(t.getCreatedAt(), t.getClosedAt()).toMinutes();
                if (minutes < 0) minutes = 0;
                totalResolutionMinutes += minutes;
                closedCount++;
            }
        }

        Double avgHours = null;
        if (closedCount > 0) {
            avgHours = (totalResolutionMinutes / 60.0) / closedCount;
        }

        TicketReportResponse res = new TicketReportResponse();
        res.setTotalTickets(totalTickets);
        res.setTicketsByStatus(ticketsByStatus);
        res.setAvgResolutionTimeHours(avgHours);
        return res;
    }

    // ---------- DASHBOARD (all combined) ----------

    @Override
    public DashboardReportResponse getDashboardSummary() {
        DashboardReportResponse res= new DashboardReportResponse();
        res.setLeads(getLeadReport());
        res.setSales(getSalesReport());
        res.setTasks(getTaskReport());
        res.setSupport(getSupportReport());
        return res;
    }
    
    @Override
    public DashboardReportResponse getDashboardReport() {
        return getDashboardSummary();
    }
    
    @Override
    public Object getPerformanceReport(LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate != null ? startDate.atStartOfDay() : LocalDateTime.now().minusDays(30);
        LocalDateTime end = endDate != null ? endDate.atStartOfDay().plusDays(1) : LocalDateTime.now();
        
        //Get deals in date range
        List<Deal> deals = dealRepository.findByCreatedAtBetween(start, end);
        
        // Calculate performance metrics
        long totalDeals = deals.size();
        long wonDeals = deals.stream().filter(d -> d.getStage() == DealStage.CLOSED_WON).count();
        long lostDeals = deals.stream().filter(d -> d.getStage() == DealStage.CLOSED_LOST).count();
        
        double winRate = totalDeals > 0 ? (double) wonDeals / totalDeals * 100 : 0;
        double averageDealValue =totalDeals > 0 ? 
                deals.stream().mapToDouble(d -> d.getValue() != null ? d.getValue().doubleValue() : 0.0).sum() / totalDeals : 0;
        
        // Create response
        Map<String, Object> performanceMetrics = new HashMap<>();
        performanceMetrics.put("startDate", startDate);
        performanceMetrics.put("endDate", endDate);
        performanceMetrics.put("totalDeals", totalDeals);
        performanceMetrics.put("wonDeals", wonDeals);
        performanceMetrics.put("lostDeals", lostDeals);
        performanceMetrics.put("winRate", winRate);
        performanceMetrics.put("averageDealValue", averageDealValue);
        
        return performanceMetrics;
    }
    
    @Override
    public Object getCustomerSatisfactionReport(LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate != null ? startDate.atStartOfDay() : LocalDateTime.now().minusDays(30);
        LocalDateTime end= endDate != null ? endDate.atStartOfDay().plusDays(1) : LocalDateTime.now();
        
        //Get ticketsin date range
        List<Ticket> tickets = ticketRepository.findByCreatedAtBetween(start, end);
        
        // Calculate satisfaction metrics
        long totalTickets = tickets.size();
        long resolvedTickets = tickets.stream().filter(t -> t.getStatus() == TicketStatus.RESOLVED || t.getStatus() == TicketStatus.CLOSED).count();
        
        // Calculate average resolution time
        long totalResolutionMinutes = 0;
        long resolvedWithResolutionTime = 0;
        
        for (Ticket t : tickets) {
            if ((t.getStatus() == TicketStatus.RESOLVED || t.getStatus() == TicketStatus.CLOSED) 
                   && t.getClosedAt() != null && t.getCreatedAt() != null) {
                long minutes = Duration.between(t.getCreatedAt(), t.getClosedAt()).toMinutes();
                if (minutes > 0) {
                    totalResolutionMinutes += minutes;
                    resolvedWithResolutionTime++;
                }
            }
        }
        
        double avgResolutionHours = resolvedWithResolutionTime > 0 ? 
                (double) totalResolutionMinutes / (resolvedWithResolutionTime * 60) : 0;
        
        // Create response
        Map<String, Object> satisfactionMetrics = new HashMap<>();
        satisfactionMetrics.put("startDate", startDate);
        satisfactionMetrics.put("endDate", endDate);
        satisfactionMetrics.put("totalTickets", totalTickets);
        satisfactionMetrics.put("resolvedTickets", resolvedTickets);
        satisfactionMetrics.put("resolutionRate", totalTickets > 0 ? (double) resolvedTickets / totalTickets * 100 : 0);
        satisfactionMetrics.put("avgResolutionHours", avgResolutionHours);
        
        return satisfactionMetrics;
    }
    
    // Export methods
    @Override
    public ByteArrayOutputStream exportSalesReportToPdf(SalesReportResponse report) {
        return reportExportService.exportSalesReportToPdf(report);
    }
    
    @Override
    public ByteArrayOutputStream exportSalesReportToExcel(SalesReportResponse report) {
        return reportExportService.exportSalesReportToExcel(report);
    }
    
    @Override
    public ByteArrayOutputStream exportLeadReportToPdf(LeadReportResponse report) {
        return reportExportService.exportLeadReportToPdf(report);
    }
    
    @Override
    public ByteArrayOutputStream exportLeadReportToExcel(LeadReportResponse report) {
        return reportExportService.exportLeadReportToExcel(report);
    }
    
    @Override
    public ByteArrayOutputStream exportDealReportToPdf(SalesReportResponse report) {
        return reportExportService.exportSalesReportToPdf(report);
    }
    
    @Override
    public ByteArrayOutputStream exportDealReportToExcel(SalesReportResponse report) {
        return reportExportService.exportSalesReportToExcel(report);
    }
    
    @Override
    public ByteArrayOutputStream exportTicketReportToPdf(TicketReportResponse report) {
        return reportExportService.exportTicketReportToPdf(report);
    }
    
    @Override
    public ByteArrayOutputStream exportTicketReportToExcel(TicketReportResponse report) {
        return reportExportService.exportTicketReportToExcel(report);
    }
    
    @Override
    public ByteArrayOutputStream exportDashboardReportToPdf(DashboardReportResponse report) {
        return reportExportService.exportDashboardReportToPdf(report);
    }
    
    @Override
    public ByteArrayOutputStream exportDashboardReportToExcel(DashboardReportResponse report) {
        return reportExportService.exportDashboardReportToExcel(report);
    }
}