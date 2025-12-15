package com.offket.reportservice.service;

import com.offket.reportservice.dto.FinanceReportRequest;
import com.offket.reportservice.dto.FinanceReportResponse;

public interface FinanceReportService {
    FinanceReportResponse generateFinanceReport(FinanceReportRequest request);
}

