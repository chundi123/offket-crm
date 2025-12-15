package com.offket.crm.service;

import com.offket.crm.dto.*;
import java.io.ByteArrayOutputStream;

public interface ReportExportService {
    
    // Sales/Deal Reports
    ByteArrayOutputStream exportSalesReportToPdf(SalesReportResponse report);
    ByteArrayOutputStream exportSalesReportToExcel(SalesReportResponse report);
    
    // Lead Reports
    ByteArrayOutputStream exportLeadReportToPdf(LeadReportResponse report);
    ByteArrayOutputStream exportLeadReportToExcel(LeadReportResponse report);
    
    // Ticket Reports
    ByteArrayOutputStream exportTicketReportToPdf(TicketReportResponse report);
    ByteArrayOutputStream exportTicketReportToExcel(TicketReportResponse report);
    
    // Dashboard/Combined Reports
    ByteArrayOutputStream exportDashboardReportToPdf(DashboardReportResponse report);
    ByteArrayOutputStream exportDashboardReportToExcel(DashboardReportResponse report);
}