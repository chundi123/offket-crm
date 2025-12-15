package com.offket.reportservice.service;

import com.offket.reportservice.dto.SalesReportRequest;
import com.offket.reportservice.dto.SalesReportResponse;

public interface SalesReportService {
    SalesReportResponse generateSalesReport(SalesReportRequest request);
}

