package com.offket.auditservice.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.offket.auditservice.dto.LoginEventRequest;
import com.offket.auditservice.dto.LoginEventResponse;
import com.offket.auditservice.model.LoginEvent;
import com.offket.auditservice.model.LoginStatus;
import com.offket.auditservice.repository.LoginEventRepository;
import com.offket.auditservice.service.LoginEventService;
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
public class LoginEventServiceImpl implements LoginEventService {

    private final LoginEventRepository loginEventRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public LoginEventResponse logLoginEvent(LoginEventRequest request) {
        log.info("Logging login event: userId={}, status={}, ip={}", request.getUserId(), request.getStatus(), request.getIpAddress());

        LoginEvent loginEvent = LoginEvent.builder()
                .userId(request.getUserId())
                .username(request.getUsername())
                .userEmail(request.getUserEmail())
                .status(request.getStatus())
                .ipAddress(request.getIpAddress())
                .userAgent(request.getUserAgent())
                .location(request.getLocation())
                .failureReason(request.getFailureReason())
                .sessionId(request.getSessionId())
                .organizationId(request.getOrganizationId())
                .isSuspicious(request.getIsSuspicious() != null ? request.getIsSuspicious() : false)
                .suspiciousReason(request.getSuspiciousReason())
                .build();

        if (request.getDeviceInfo() != null) {
            try {
                loginEvent.setDeviceInfo(objectMapper.writeValueAsString(request.getDeviceInfo()));
            } catch (Exception e) {
                log.error("Error serializing device info", e);
            }
        }

        loginEvent = loginEventRepository.save(loginEvent);

        return mapToResponse(loginEvent);
    }

    @Override
    public LoginEventResponse getLoginEvent(Long id) {
        LoginEvent loginEvent = loginEventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Login event not found: " + id));
        return mapToResponse(loginEvent);
    }

    @Override
    public Page<LoginEventResponse> getLoginEvents(Long userId, String status, Instant startDate, Instant endDate, Long organizationId, Pageable pageable) {
        LoginStatus loginStatus = status != null ? LoginStatus.valueOf(status.toUpperCase()) : null;
        Page<LoginEvent> events = loginEventRepository.searchLoginEvents(userId, loginStatus, startDate, endDate, organizationId, pageable);
        return events.map(this::mapToResponse);
    }

    @Override
    public List<LoginEventResponse> getRecentFailedLogins(Long userId, int hours) {
        Instant since = Instant.now().minusSeconds(hours * 3600L);
        List<LoginEvent> events = loginEventRepository.findRecentFailedLogins(userId, since);
        return events.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public List<LoginEventResponse> getSuspiciousLogins() {
        List<LoginEvent> events = loginEventRepository.findSuspiciousLogins();
        return events.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void updateLogoutTime(String sessionId, Long durationSeconds) {
        loginEventRepository.findBySessionId(sessionId)
                .ifPresent(event -> {
                    event.setLoginDurationSeconds(durationSeconds);
                    loginEventRepository.save(event);
                });
    }

    private LoginEventResponse mapToResponse(LoginEvent loginEvent) {
        Map<String, Object> deviceInfo = null;
        if (loginEvent.getDeviceInfo() != null) {
            try {
                deviceInfo = objectMapper.readValue(loginEvent.getDeviceInfo(), new TypeReference<Map<String, Object>>() {});
            } catch (Exception e) {
                log.error("Error parsing device info", e);
            }
        }

        return LoginEventResponse.builder()
                .id(loginEvent.getId())
                .userId(loginEvent.getUserId())
                .username(loginEvent.getUsername())
                .userEmail(loginEvent.getUserEmail())
                .status(loginEvent.getStatus())
                .ipAddress(loginEvent.getIpAddress())
                .userAgent(loginEvent.getUserAgent())
                .deviceInfo(deviceInfo)
                .location(loginEvent.getLocation())
                .failureReason(loginEvent.getFailureReason())
                .sessionId(loginEvent.getSessionId())
                .loginDurationSeconds(loginEvent.getLoginDurationSeconds())
                .organizationId(loginEvent.getOrganizationId())
                .isSuspicious(loginEvent.getIsSuspicious())
                .suspiciousReason(loginEvent.getSuspiciousReason())
                .createdAt(loginEvent.getCreatedAt())
                .build();
    }
}

