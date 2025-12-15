package com.offket.reportservice.service;

import com.offket.reportservice.dto.*;
import com.offket.reportservice.model.ExportFormat;

import java.io.ByteArrayOutputStream;

public interface ReportExportService {
    ByteArrayOutputStream exportToPdf(SalesReportResponse report);
    ByteArrayOutputStream exportToPdf(SupportReportResponse report);
    ByteArrayOutputStream exportToPdf(FinanceReportResponse report);
    ByteArrayOutputStream exportToPdf(ProductivityReportResponse report);
    
    ByteArrayOutputStream exportToExcel(SalesReportResponse report);
    ByteArrayOutputStream exportToExcel(SupportReportResponse report);
    ByteArrayOutputStream exportToExcel(FinanceReportResponse report);
    ByteArrayOutputStream exportToExcel(ProductivityReportResponse report);
}

