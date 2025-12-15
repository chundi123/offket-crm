package com.offket.aiservice.service.impl;

import com.offket.aiservice.dto.AutoReplyRequest;
import com.offket.aiservice.dto.AutoReplyResponse;
import com.offket.aiservice.model.AutoReply;
import com.offket.aiservice.model.AutoReplyStatus;
import com.offket.aiservice.repository.AutoReplyRepository;
import com.offket.aiservice.service.AutoReplyService;
import com.offket.aiservice.service.AiClientService;
import com.offket.aiservice.service.ExternalServiceClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AutoReplyServiceImpl implements AutoReplyService {

    private final AutoReplyRepository autoReplyRepository;
    private final ExternalServiceClient externalServiceClient;
    private final AiClientService aiClientService;

    @Value("${ai.auto-reply.max-response-length:500}")
    private Integer defaultMaxLength;

    @Value("${ai.auto-reply.response-tone:professional}")
    private String defaultTone;

    @Value("${ai.openai.model-version:v1}")
    private String modelVersion;

    @Override
    @Transactional
    public AutoReplyResponse generateAutoReply(AutoReplyRequest request) {
        log.info("Generating auto-reply for ticket: {}", request.getTicketId());

        // Fetch ticket context if needed
        String context = request.getOriginalMessage();
        if (Boolean.TRUE.equals(request.getIncludeContext())) {
            try {
                var ticketData = externalServiceClient.fetchTicket(request.getTicketId()).block();
                if (ticketData != null && ticketData.get("subject") != null) {
                    context = "Ticket Subject: " + ticketData.get("subject") + "\n\n" + context;
                }
            } catch (Exception e) {
                log.warn("Could not fetch ticket context", e);
            }
        }

        // Generate reply using AI
        String tone = request.getTone() != null ? request.getTone() : defaultTone;
        Integer maxLength = request.getMaxLength() != null ? request.getMaxLength() : defaultMaxLength;

        String generatedReply = aiClientService.generateReply(context, tone, maxLength);

        // Calculate confidence score
        Double confidenceScore = calculateConfidence(context, generatedReply);

        // Save auto-reply
        AutoReply autoReply = AutoReply.builder()
                .ticketId(request.getTicketId())
                .originalMessage(request.getOriginalMessage())
                .generatedReply(generatedReply)
                .status(AutoReplyStatus.PENDING)
                .confidenceScore(confidenceScore)
                .tone(tone)
                .modelVersion(modelVersion)
                .userApproved(false)
                .build();

        autoReply = autoReplyRepository.save(autoReply);

        return mapToResponse(autoReply);
    }

    @Override
    @Transactional
    public AutoReplyResponse approveAutoReply(Long id) {
        AutoReply autoReply = autoReplyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Auto-reply not found: " + id));

        autoReply.setStatus(AutoReplyStatus.APPROVED);
        autoReply.setUserApproved(true);
        autoReply.setApprovedAt(Instant.now());

        autoReply = autoReplyRepository.save(autoReply);

        // In production, this would trigger sending the reply
        // For now, we'll just mark it as sent
        autoReply.setStatus(AutoReplyStatus.SENT);
        autoReply.setSentAt(Instant.now());
        autoReply = autoReplyRepository.save(autoReply);

        return mapToResponse(autoReply);
    }

    @Override
    @Transactional
    public AutoReplyResponse rejectAutoReply(Long id) {
        AutoReply autoReply = autoReplyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Auto-reply not found: " + id));

        autoReply.setStatus(AutoReplyStatus.REJECTED);
        autoReply.setUserApproved(false);

        autoReply = autoReplyRepository.save(autoReply);

        return mapToResponse(autoReply);
    }

    @Override
    public List<AutoReplyResponse> getAutoRepliesForTicket(Long ticketId) {
        List<AutoReply> autoReplies = autoReplyRepository.findByTicketIdOrderByCreatedAtDesc(ticketId);
        return autoReplies.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private Double calculateConfidence(String context, String reply) {
        // Simple confidence calculation
        double contextLength = context.length();
        double replyLength = reply.length();
        
        // Higher confidence if context is substantial and reply is appropriate length
        double lengthScore = Math.min(1.0, contextLength / 200.0);
        double replyScore = replyLength >= 50 && replyLength <= 500 ? 0.8 : 0.5;
        
        return (lengthScore + replyScore) / 2.0;
    }

    private AutoReplyResponse mapToResponse(AutoReply autoReply) {
        return AutoReplyResponse.builder()
                .id(autoReply.getId())
                .ticketId(autoReply.getTicketId())
                .originalMessage(autoReply.getOriginalMessage())
                .generatedReply(autoReply.getGeneratedReply())
                .status(autoReply.getStatus())
                .confidenceScore(autoReply.getConfidenceScore())
                .tone(autoReply.getTone())
                .modelVersion(autoReply.getModelVersion())
                .userApproved(autoReply.getUserApproved())
                .approvedAt(autoReply.getApprovedAt())
                .sentAt(autoReply.getSentAt())
                .createdAt(autoReply.getCreatedAt())
                .build();
    }
}

