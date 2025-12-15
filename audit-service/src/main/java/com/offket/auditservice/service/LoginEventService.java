package com.offket.auditservice.service;

import com.offket.auditservice.dto.LoginEventRequest;
import com.offket.auditservice.dto.LoginEventResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;

public interface LoginEventService {
    LoginEventResponse logLoginEvent(LoginEventRequest request);
    LoginEventResponse getLoginEvent(Long id);
    Page<LoginEventResponse> getLoginEvents(Long userId, String status, Instant startDate, Instant endDate, Long organizationId, Pageable pageable);
    List<LoginEventResponse> getRecentFailedLogins(Long userId, int hours);
    List<LoginEventResponse> getSuspiciousLogins();
    void updateLogoutTime(String sessionId, Long durationSeconds);
}

