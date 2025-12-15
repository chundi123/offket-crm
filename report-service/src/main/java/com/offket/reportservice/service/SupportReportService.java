package com.offket.reportservice.service;

import com.offket.reportservice.dto.SupportReportRequest;
import com.offket.reportservice.dto.SupportReportResponse;

public interface SupportReportService {
    SupportReportResponse generateSupportReport(SupportReportRequest request);
}

