package com.offket.reportservice.service;

import com.offket.reportservice.dto.ProductivityReportRequest;
import com.offket.reportservice.dto.ProductivityReportResponse;

public interface ProductivityReportService {
    ProductivityReportResponse generateProductivityReport(ProductivityReportRequest request);
}

