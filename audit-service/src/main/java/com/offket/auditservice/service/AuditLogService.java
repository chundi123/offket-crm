package com.offket.auditservice.service;

import com.offket.auditservice.dto.AuditLogRequest;
import com.offket.auditservice.dto.AuditLogResponse;
import com.offket.auditservice.dto.AuditLogSearchRequest;
import org.springframework.data.domain.Page;

public interface AuditLogService {
    AuditLogResponse createAuditLog(AuditLogRequest request);
    AuditLogResponse getAuditLog(Long id);
    Page<AuditLogResponse> searchAuditLogs(AuditLogSearchRequest request);
    void deleteOldLogs(int retentionDays);
}

