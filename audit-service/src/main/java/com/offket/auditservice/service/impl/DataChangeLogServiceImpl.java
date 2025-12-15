package com.offket.auditservice.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.offket.auditservice.dto.DataChangeLogRequest;
import com.offket.auditservice.dto.DataChangeLogResponse;
import com.offket.auditservice.model.DataChangeLog;
import com.offket.auditservice.repository.DataChangeLogRepository;
import com.offket.auditservice.service.DataChangeLogService;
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
public class DataChangeLogServiceImpl implements DataChangeLogService {

    private final DataChangeLogRepository dataChangeLogRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public DataChangeLogResponse logDataChange(DataChangeLogRequest request) {
        log.debug("Logging data change: entityType={}, entityId={}, action={}", request.getEntityType(), request.getEntityId(), request.getAction());

        DataChangeLog dataChangeLog = DataChangeLog.builder()
                .entityType(request.getEntityType())
                .entityId(request.getEntityId())
                .action(request.getAction())
                .userId(request.getUserId())
                .username(request.getUsername())
                .ipAddress(request.getIpAddress())
                .requestId(request.getRequestId())
                .organizationId(request.getOrganizationId())
                .isSensitive(request.getIsSensitive() != null ? request.getIsSensitive() : false)
                .changeSummary(request.getChangeSummary())
                .build();

        // Serialize old/new values and changed fields
        if (request.getOldValues() != null) {
            try {
                dataChangeLog.setOldValues(objectMapper.writeValueAsString(request.getOldValues()));
            } catch (Exception e) {
                log.error("Error serializing old values", e);
            }
        }

        if (request.getNewValues() != null) {
            try {
                dataChangeLog.setNewValues(objectMapper.writeValueAsString(request.getNewValues()));
            } catch (Exception e) {
                log.error("Error serializing new values", e);
            }
        }

        if (request.getChangedFields() != null) {
            try {
                dataChangeLog.setChangedFields(objectMapper.writeValueAsString(request.getChangedFields()));
            } catch (Exception e) {
                log.error("Error serializing changed fields", e);
            }
        }

        dataChangeLog = dataChangeLogRepository.save(dataChangeLog);

        return mapToResponse(dataChangeLog);
    }

    @Override
    public DataChangeLogResponse getDataChangeLog(Long id) {
        DataChangeLog dataChangeLog = dataChangeLogRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Data change log not found: " + id));
        return mapToResponse(dataChangeLog);
    }

    @Override
    public Page<DataChangeLogResponse> getDataChangeLogs(String entityType, Long entityId, Long userId, String action, Instant startDate, Instant endDate, Long organizationId, Pageable pageable) {
        Page<DataChangeLog> logs = dataChangeLogRepository.searchDataChangeLogs(
                entityType, entityId, userId, action, startDate, endDate, organizationId, pageable
        );
        return logs.map(this::mapToResponse);
    }

    @Override
    public List<DataChangeLogResponse> getEntityChangeHistory(String entityType, Long entityId) {
        List<DataChangeLog> logs = dataChangeLogRepository.findByEntityTypeAndEntityIdOrderByCreatedAtDesc(entityType, entityId);
        return logs.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    private DataChangeLogResponse mapToResponse(DataChangeLog dataChangeLog) {
        Map<String, Object> oldValues = null;
        if (dataChangeLog.getOldValues() != null) {
            try {
                oldValues = objectMapper.readValue(dataChangeLog.getOldValues(), new TypeReference<Map<String, Object>>() {});
            } catch (Exception e) {
                log.error("Error parsing old values", e);
            }
        }

        Map<String, Object> newValues = null;
        if (dataChangeLog.getNewValues() != null) {
            try {
                newValues = objectMapper.readValue(dataChangeLog.getNewValues(), new TypeReference<Map<String, Object>>() {});
            } catch (Exception e) {
                log.error("Error parsing new values", e);
            }
        }

        List<String> changedFields = null;
        if (dataChangeLog.getChangedFields() != null) {
            try {
                changedFields = objectMapper.readValue(dataChangeLog.getChangedFields(), new TypeReference<List<String>>() {});
            } catch (Exception e) {
                log.error("Error parsing changed fields", e);
            }
        }

        return DataChangeLogResponse.builder()
                .id(dataChangeLog.getId())
                .entityType(dataChangeLog.getEntityType())
                .entityId(dataChangeLog.getEntityId())
                .action(dataChangeLog.getAction())
                .userId(dataChangeLog.getUserId())
                .username(dataChangeLog.getUsername())
                .oldValues(oldValues)
                .newValues(newValues)
                .changedFields(changedFields)
                .ipAddress(dataChangeLog.getIpAddress())
                .requestId(dataChangeLog.getRequestId())
                .organizationId(dataChangeLog.getOrganizationId())
                .isSensitive(dataChangeLog.getIsSensitive())
                .changeSummary(dataChangeLog.getChangeSummary())
                .createdAt(dataChangeLog.getCreatedAt())
                .build();
    }
}

