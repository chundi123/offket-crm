package com.offket.reportservice.controller;

import com.offket.reportservice.dto.*;
import com.offket.reportservice.model.ExportFormat;
import com.offket.reportservice.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.time.Instant;

@Tag(name = "Reports", description = "Report generation and export APIs")
@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final SalesReportService salesReportService;
    private final SupportReportService supportReportService;
    private final FinanceReportService financeReportService;
    private final ProductivityReportService productivityReportService;
    private final ReportExportService reportExportService;

    @Operation(summary = "Generate sales report")
    @PostMapping("/sales")
    public ResponseEntity<SalesReportResponse> generateSalesReport(@RequestBody SalesReportRequest request) {
        SalesReportResponse response = salesReportService.generateSalesReport(request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Generate support report")
    @PostMapping("/support")
    public ResponseEntity<SupportReportResponse> generateSupportReport(@RequestBody SupportReportRequest request) {
        SupportReportResponse response = supportReportService.generateSupportReport(request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Generate finance report")
    @PostMapping("/finance")
    public ResponseEntity<FinanceReportResponse> generateFinanceReport(@RequestBody FinanceReportRequest request) {
        FinanceReportResponse response = financeReportService.generateFinanceReport(request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Generate productivity report")
    @PostMapping("/productivity")
    public ResponseEntity<ProductivityReportResponse> generateProductivityReport(@RequestBody ProductivityReportRequest request) {
        ProductivityReportResponse response = productivityReportService.generateProductivityReport(request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Export sales report to PDF")
    @PostMapping("/sales/export/pdf")
    public ResponseEntity<byte[]> exportSalesReportToPdf(@RequestBody SalesReportRequest request) {
        SalesReportResponse report = salesReportService.generateSalesReport(request);
        ByteArrayOutputStream pdfStream = reportExportService.exportToPdf(report);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "sales-report.pdf");

        return new ResponseEntity<>(pdfStream.toByteArray(), headers, HttpStatus.OK);
    }

    @Operation(summary = "Export sales report to Excel")
    @PostMapping("/sales/export/excel")
    public ResponseEntity<byte[]> exportSalesReportToExcel(@RequestBody SalesReportRequest request) {
        SalesReportResponse report = salesReportService.generateSalesReport(request);
        ByteArrayOutputStream excelStream = reportExportService.exportToExcel(report);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDispositionFormData("attachment", "sales-report.xlsx");

        return new ResponseEntity<>(excelStream.toByteArray(), headers, HttpStatus.OK);
    }

    @Operation(summary = "Export support report to PDF")
    @PostMapping("/support/export/pdf")
    public ResponseEntity<byte[]> exportSupportReportToPdf(@RequestBody SupportReportRequest request) {
        SupportReportResponse report = supportReportService.generateSupportReport(request);
        ByteArrayOutputStream pdfStream = reportExportService.exportToPdf(report);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "support-report.pdf");

        return new ResponseEntity<>(pdfStream.toByteArray(), headers, HttpStatus.OK);
    }

    @Operation(summary = "Export support report to Excel")
    @PostMapping("/support/export/excel")
    public ResponseEntity<byte[]> exportSupportReportToExcel(@RequestBody SupportReportRequest request) {
        SupportReportResponse report = supportReportService.generateSupportReport(request);
        ByteArrayOutputStream excelStream = reportExportService.exportToExcel(report);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDispositionFormData("attachment", "support-report.xlsx");

        return new ResponseEntity<>(excelStream.toByteArray(), headers, HttpStatus.OK);
    }

    @Operation(summary = "Export finance report to PDF")
    @PostMapping("/finance/export/pdf")
    public ResponseEntity<byte[]> exportFinanceReportToPdf(@RequestBody FinanceReportRequest request) {
        FinanceReportResponse report = financeReportService.generateFinanceReport(request);
        ByteArrayOutputStream pdfStream = reportExportService.exportToPdf(report);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "finance-report.pdf");

        return new ResponseEntity<>(pdfStream.toByteArray(), headers, HttpStatus.OK);
    }

    @Operation(summary = "Export finance report to Excel")
    @PostMapping("/finance/export/excel")
    public ResponseEntity<byte[]> exportFinanceReportToExcel(@RequestBody FinanceReportRequest request) {
        FinanceReportResponse report = financeReportService.generateFinanceReport(request);
        ByteArrayOutputStream excelStream = reportExportService.exportToExcel(report);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDispositionFormData("attachment", "finance-report.xlsx");

        return new ResponseEntity<>(excelStream.toByteArray(), headers, HttpStatus.OK);
    }

    @Operation(summary = "Export productivity report to PDF")
    @PostMapping("/productivity/export/pdf")
    public ResponseEntity<byte[]> exportProductivityReportToPdf(@RequestBody ProductivityReportRequest request) {
        ProductivityReportResponse report = productivityReportService.generateProductivityReport(request);
        ByteArrayOutputStream pdfStream = reportExportService.exportToPdf(report);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "productivity-report.pdf");

        return new ResponseEntity<>(pdfStream.toByteArray(), headers, HttpStatus.OK);
    }

    @Operation(summary = "Export productivity report to Excel")
    @PostMapping("/productivity/export/excel")
    public ResponseEntity<byte[]> exportProductivityReportToExcel(@RequestBody ProductivityReportRequest request) {
        ProductivityReportResponse report = productivityReportService.generateProductivityReport(request);
        ByteArrayOutputStream excelStream = reportExportService.exportToExcel(report);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDispositionFormData("attachment", "productivity-report.xlsx");

        return new ResponseEntity<>(excelStream.toByteArray(), headers, HttpStatus.OK);
    }
}

