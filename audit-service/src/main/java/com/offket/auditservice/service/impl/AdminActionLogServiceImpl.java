package com.offket.auditservice.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.offket.auditservice.dto.AdminActionLogRequest;
import com.offket.auditservice.dto.AdminActionLogResponse;
import com.offket.auditservice.model.AdminActionLog;
import com.offket.auditservice.repository.AdminActionLogRepository;
import com.offket.auditservice.service.AdminActionLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminActionLogServiceImpl implements AdminActionLogService {

    private final AdminActionLogRepository adminActionLogRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public AdminActionLogResponse logAdminAction(AdminActionLogRequest request) {
        log.info("Logging admin action: adminUserId={}, actionType={}, target={}", request.getAdminUserId(), request.getActionType(), request.getTargetEntityId());

        AdminActionLog adminActionLog = AdminActionLog.builder()
                .adminUserId(request.getAdminUserId())
                .adminUsername(request.getAdminUsername())
                .actionType(request.getActionType())
                .targetEntityType(request.getTargetEntityType())
                .targetEntityId(request.getTargetEntityId())
                .targetUsername(request.getTargetUsername())
                .description(request.getDescription())
                .ipAddress(request.getIpAddress())
                .requestId(request.getRequestId())
                .organizationId(request.getOrganizationId())
                .isCritical(request.getIsCritical() != null ? request.getIsCritical() : false)
                .requiresApproval(request.getRequiresApproval() != null ? request.getRequiresApproval() : false)
                .build();

        if (request.getDetails() != null) {
            try {
                adminActionLog.setDetails(objectMapper.writeValueAsString(request.getDetails()));
            } catch (Exception e) {
                log.error("Error serializing details", e);
            }
        }

        adminActionLog = adminActionLogRepository.save(adminActionLog);

        return mapToResponse(adminActionLog);
    }

    @Override
    public AdminActionLogResponse getAdminActionLog(Long id) {
        AdminActionLog adminActionLog = adminActionLogRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Admin action log not found: " + id));
        return mapToResponse(adminActionLog);
    }

    @Override
    public Page<AdminActionLogResponse> getAdminActions(Long adminUserId, String actionType, String targetEntityType, Long targetEntityId, Instant startDate, Instant endDate, Long organizationId, Pageable pageable) {
        Page<AdminActionLog> logs = adminActionLogRepository.searchAdminActions(
                adminUserId, actionType, targetEntityType, targetEntityId, startDate, endDate, organizationId, pageable
        );
        return logs.map(this::mapToResponse);
    }

    @Override
    public List<AdminActionLogResponse> getCriticalActions() {
        List<AdminActionLog> logs = adminActionLogRepository.findCriticalActions();
        return logs.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public List<AdminActionLogResponse> getPendingApprovals() {
        List<AdminActionLog> logs = adminActionLogRepository.findPendingApprovals();
        return logs.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AdminActionLogResponse approveAction(Long id, Long approvedBy) {
        AdminActionLog adminActionLog = adminActionLogRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Admin action log not found: " + id));

        adminActionLog.setApprovedBy(approvedBy);
        adminActionLog.setApprovedAt(Instant.now());

        adminActionLog = adminActionLogRepository.save(adminActionLog);

        return mapToResponse(adminActionLog);
    }

    private AdminActionLogResponse mapToResponse(AdminActionLog adminActionLog) {
        Map<String, Object> details = null;
        if (adminActionLog.getDetails() != null) {
            try {
                details = objectMapper.readValue(adminActionLog.getDetails(), new TypeReference<Map<String, Object>>() {});
            } catch (Exception e) {
                log.error("Error parsing details", e);
            }
        }

        return AdminActionLogResponse.builder()
                .id(adminActionLog.getId())
                .adminUserId(adminActionLog.getAdminUserId())
                .adminUsername(adminActionLog.getAdminUsername())
                .actionType(adminActionLog.getActionType())
                .targetEntityType(adminActionLog.getTargetEntityType())
                .targetEntityId(adminActionLog.getTargetEntityId())
                .targetUsername(adminActionLog.getTargetUsername())
                .description(adminActionLog.getDescription())
                .details(details)
                .ipAddress(adminActionLog.getIpAddress())
                .requestId(adminActionLog.getRequestId())
                .organizationId(adminActionLog.getOrganizationId())
                .isCritical(adminActionLog.getIsCritical())
                .requiresApproval(adminActionLog.getRequiresApproval())
                .approvedBy(adminActionLog.getApprovedBy())
                .approvedAt(adminActionLog.getApprovedAt())
                .createdAt(adminActionLog.getCreatedAt())
                .build();
    }
}

