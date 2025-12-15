package com.offket.crm.service;

import com.offket.crm.dto.*;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.util.List;

public interface ReportService {

    // Leads funnel report
    LeadReportResponse getLeadReport();

    // Sales / deals report
    SalesReportResponse getSalesReport();
    
    // Sales report with date range
    List<SalesReportResponse> getSalesReport(LocalDate startDate, LocalDate endDate);

    // Tasks report
    TaskReportResponse getTaskReport();

    // Support / ticket report
    TicketReportResponse getSupportReport();

    // Full dashboard (all above combined)
    DashboardReportResponse getDashboardSummary();
    
    // Dashboard report
    DashboardReportResponse getDashboardReport();
    
    // Performance report
    Object getPerformanceReport(LocalDate startDate, LocalDate endDate);
    
    // Customer satisfaction report
    Object getCustomerSatisfactionReport(LocalDate startDate, LocalDate endDate);
    
    // Sales Reports
    ByteArrayOutputStream exportSalesReportToPdf(SalesReportResponse report);
    ByteArrayOutputStream exportSalesReportToExcel(SalesReportResponse report);
    
    // Lead Reports
    ByteArrayOutputStream exportLeadReportToPdf(LeadReportResponse report);
    ByteArrayOutputStream exportLeadReportToExcel(LeadReportResponse report);
    
    // Deal Reports
    ByteArrayOutputStream exportDealReportToPdf(SalesReportResponse report);
    ByteArrayOutputStream exportDealReportToExcel(SalesReportResponse report);
    
    // Ticket Reports
    ByteArrayOutputStream exportTicketReportToPdf(TicketReportResponse report);
    ByteArrayOutputStream exportTicketReportToExcel(TicketReportResponse report);
    
    // Combined Reports
    ByteArrayOutputStream exportDashboardReportToPdf(DashboardReportResponse report);
    ByteArrayOutputStream exportDashboardReportToExcel(DashboardReportResponse report);
}