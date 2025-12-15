package com.offket.auditservice.service;

import com.offket.auditservice.dto.AdminActionLogRequest;
import com.offket.auditservice.dto.AdminActionLogResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;

public interface AdminActionLogService {
    AdminActionLogResponse logAdminAction(AdminActionLogRequest request);
    AdminActionLogResponse getAdminActionLog(Long id);
    Page<AdminActionLogResponse> getAdminActions(Long adminUserId, String actionType, String targetEntityType, Long targetEntityId, Instant startDate, Instant endDate, Long organizationId, Pageable pageable);
    List<AdminActionLogResponse> getCriticalActions();
    List<AdminActionLogResponse> getPendingApprovals();
    AdminActionLogResponse approveAction(Long id, Long approvedBy);
}

