package com.offket.crm.controller;

import com.offket.crm.dto.*;
import com.offket.crm.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    @Autowired
    private ReportService reportService;

    // Sales Reports
    @GetMapping("/sales")
    public ResponseEntity<SalesReportResponse> getSalesReport() {
        SalesReportResponse report = reportService.getSalesReport();
        return ResponseEntity.ok(report);
    }

    @GetMapping("/sales/export/pdf")
    public ResponseEntity<byte[]> exportSalesReportToPdf() {
        SalesReportResponse report = reportService.getSalesReport();
        ByteArrayOutputStream pdfStream = reportService.exportSalesReportToPdf(report);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "sales-report.pdf");
        
        return new ResponseEntity<>(pdfStream.toByteArray(), headers, HttpStatus.OK);
    }

    @GetMapping("/sales/export/excel")
    public ResponseEntity<byte[]> exportSalesReportToExcel() {
        SalesReportResponse report = reportService.getSalesReport();
        ByteArrayOutputStream excelStream = reportService.exportSalesReportToExcel(report);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDispositionFormData("attachment", "sales-report.xlsx");
        
        return new ResponseEntity<>(excelStream.toByteArray(), headers, HttpStatus.OK);
    }

    // Lead Reports
    @GetMapping("/leads")
    public ResponseEntity<LeadReportResponse> getLeadReport() {
        LeadReportResponse report = reportService.getLeadReport();
        return ResponseEntity.ok(report);
    }

    @GetMapping("/leads/export/pdf")
    public ResponseEntity<byte[]> exportLeadReportToPdf() {
        LeadReportResponse report = reportService.getLeadReport();
        ByteArrayOutputStream pdfStream = reportService.exportLeadReportToPdf(report);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "lead-report.pdf");
        
        return new ResponseEntity<>(pdfStream.toByteArray(), headers, HttpStatus.OK);
    }

    @GetMapping("/leads/export/excel")
    public ResponseEntity<byte[]> exportLeadReportToExcel() {
        LeadReportResponse report = reportService.getLeadReport();
        ByteArrayOutputStream excelStream = reportService.exportLeadReportToExcel(report);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDispositionFormData("attachment", "lead-report.xlsx");
        
        return new ResponseEntity<>(excelStream.toByteArray(), headers, HttpStatus.OK);
    }

    // Deal Reports (same as sales)
    @GetMapping("/deals")
    public ResponseEntity<SalesReportResponse> getDealReport() {
        SalesReportResponse report = reportService.getSalesReport();
        return ResponseEntity.ok(report);
    }

    @GetMapping("/deals/export/pdf")
    public ResponseEntity<byte[]> exportDealReportToPdf() {
        SalesReportResponse report = reportService.getSalesReport();
        ByteArrayOutputStream pdfStream = reportService.exportDealReportToPdf(report);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "deal-report.pdf");
        
        return new ResponseEntity<>(pdfStream.toByteArray(), headers, HttpStatus.OK);
    }

    @GetMapping("/deals/export/excel")
    public ResponseEntity<byte[]> exportDealReportToExcel() {
        SalesReportResponse report = reportService.getSalesReport();
        ByteArrayOutputStream excelStream = reportService.exportDealReportToExcel(report);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDispositionFormData("attachment", "deal-report.xlsx");
        
        return new ResponseEntity<>(excelStream.toByteArray(), headers, HttpStatus.OK);
    }

    // Ticket Reports
    @GetMapping("/tickets")
    public ResponseEntity<TicketReportResponse> getTicketReport() {
        TicketReportResponse report = reportService.getSupportReport();
        return ResponseEntity.ok(report);
    }

    @GetMapping("/tickets/export/pdf")
    public ResponseEntity<byte[]> exportTicketReportToPdf() {
        TicketReportResponse report = reportService.getSupportReport();
        ByteArrayOutputStream pdfStream = reportService.exportTicketReportToPdf(report);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "ticket-report.pdf");
        
        return new ResponseEntity<>(pdfStream.toByteArray(), headers, HttpStatus.OK);
    }

    @GetMapping("/tickets/export/excel")
    public ResponseEntity<byte[]> exportTicketReportToExcel() {
        TicketReportResponse report = reportService.getSupportReport();
        ByteArrayOutputStream excelStream = reportService.exportTicketReportToExcel(report);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDispositionFormData("attachment", "ticket-report.xlsx");
        
        return new ResponseEntity<>(excelStream.toByteArray(), headers, HttpStatus.OK);
    }

    // Dashboard Reports
    @GetMapping("/dashboard")
    public ResponseEntity<DashboardReportResponse> getDashboardReport() {
        DashboardReportResponse report = reportService.getDashboardReport();
        return ResponseEntity.ok(report);
    }

    @GetMapping("/dashboard/export/pdf")
    public ResponseEntity<byte[]> exportDashboardReportToPdf() {
        DashboardReportResponse report = reportService.getDashboardReport();
        ByteArrayOutputStream pdfStream = reportService.exportDashboardReportToPdf(report);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "dashboard-report.pdf");
        
        return new ResponseEntity<>(pdfStream.toByteArray(), headers, HttpStatus.OK);
    }

    @GetMapping("/dashboard/export/excel")
    public ResponseEntity<byte[]> exportDashboardReportToExcel() {
        DashboardReportResponse report = reportService.getDashboardReport();
        ByteArrayOutputStream excelStream = reportService.exportDashboardReportToExcel(report);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDispositionFormData("attachment", "dashboard-report.xlsx");
        
        return new ResponseEntity<>(excelStream.toByteArray(), headers, HttpStatus.OK);
    }

    // Date range reports
    @GetMapping("/sales/range")
    public ResponseEntity<?> getSalesReportByDateRange(
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {
        if (startDate == null) {
            startDate = LocalDate.now().minusDays(30);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }
        
        Object report = reportService.getSalesReport(startDate, endDate);
        return ResponseEntity.ok(report);
    }
}