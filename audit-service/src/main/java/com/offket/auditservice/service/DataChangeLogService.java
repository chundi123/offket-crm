package com.offket.auditservice.service;

import com.offket.auditservice.dto.DataChangeLogRequest;
import com.offket.auditservice.dto.DataChangeLogResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;

public interface DataChangeLogService {
    DataChangeLogResponse logDataChange(DataChangeLogRequest request);
    DataChangeLogResponse getDataChangeLog(Long id);
    Page<DataChangeLogResponse> getDataChangeLogs(String entityType, Long entityId, Long userId, String action, Instant startDate, Instant endDate, Long organizationId, Pageable pageable);
    List<DataChangeLogResponse> getEntityChangeHistory(String entityType, Long entityId);
}

