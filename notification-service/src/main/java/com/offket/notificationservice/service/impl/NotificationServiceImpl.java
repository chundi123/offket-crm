package com.offket.notificationservice.service.impl;

import com.offket.notificationservice.dto.BulkNotificationRequest;
import com.offket.notificationservice.dto.NotificationRequest;
import com.offket.notificationservice.dto.NotificationResponse;
import com.offket.notificationservice.exception.ResourceNotFoundException;
import com.offket.notificationservice.model.*;
import com.offket.notificationservice.repository.NotificationRepository;
import com.offket.notificationservice.repository.NotificationTemplateRepository;
import com.offket.notificationservice.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationTemplateRepository templateRepository;
    private final EmailNotificationService emailService;
    private final SmsNotificationService smsService;
    private final WhatsAppNotificationService whatsAppService;
    private final InAppNotificationService inAppService;
    private final NotificationMapper notificationMapper;

    @Override
    @Transactional
    public NotificationResponse sendNotification(NotificationRequest request) {
        Notification notification = createNotification(request);
        notification = notificationRepository.save(notification);

        // Send notification based on channel
        boolean sent = sendNotificationByChannel(notification);

        if (!sent && notification.getRetryCount() < notification.getMaxRetries()) {
            notification.setRetryCount(notification.getRetryCount() + 1);
            notificationRepository.save(notification);
        }

        return notificationMapper.toResponse(notification);
    }

    @Override
    @Transactional
    public List<NotificationResponse> sendBulkNotification(BulkNotificationRequest request) {
        return request.getUserIds().stream()
                .map(userId -> {
                    NotificationRequest singleRequest = NotificationRequest.builder()
                            .userId(userId)
                            .channel(request.getChannel())
                            .type(request.getType())
                            .title(request.getTitle())
                            .message(request.getMessage())
                            .referenceType(request.getReferenceType())
                            .referenceId(request.getReferenceId())
                            .templateCode(request.getTemplateCode())
                            .templateVariables(request.getTemplateVariables())
                            .build();
                    return sendNotification(singleRequest);
                })
                .collect(Collectors.toList());
    }

    @Override
    public NotificationResponse getById(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + id));
        return notificationMapper.toResponse(notification);
    }

    @Override
    public Page<NotificationResponse> getByUserId(Long userId, Pageable pageable) {
        Page<Notification> notifications = notificationRepository.findByUserId(userId, pageable);
        return notifications.map(notificationMapper::toResponse);
    }

    @Override
    public Page<NotificationResponse> getByUserIdAndChannel(Long userId, NotificationChannel channel, Pageable pageable) {
        Page<Notification> notifications = notificationRepository.findByUserIdAndChannel(userId, channel, pageable);
        return notifications.map(notificationMapper::toResponse);
    }

    @Override
    public Page<NotificationResponse> getUnreadByUserId(Long userId, Pageable pageable) {
        Page<Notification> notifications = notificationRepository.findByUserIdAndIsRead(userId, false, pageable);
        return notifications.map(notificationMapper::toResponse);
    }

    @Override
    @Transactional
    public NotificationResponse markAsRead(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + id));
        
        notification.setIsRead(true);
        notification.setReadAt(Instant.now());
        Notification saved = notificationRepository.save(notification);
        
        return notificationMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void markAllAsRead(Long userId) {
        Page<Notification> unreadNotifications = notificationRepository.findByUserIdAndIsRead(userId, false, Pageable.unpaged());
        Instant now = Instant.now();
        unreadNotifications.forEach(n -> {
            n.setIsRead(true);
            n.setReadAt(now);
        });
        notificationRepository.saveAll(unreadNotifications.getContent());
    }

    @Override
    public Long getUnreadCount(Long userId) {
        return notificationRepository.countUnreadByUserId(userId);
    }

    @Override
    public Long getUnreadCountByChannel(Long userId, NotificationChannel channel) {
        return notificationRepository.countUnreadByUserIdAndChannel(userId, channel);
    }

    @Override
    @Transactional
    @Scheduled(fixedRate = 60000) // Run every minute
    public void retryFailedNotifications() {
        List<Notification> failedNotifications = notificationRepository
                .findByStatusAndRetryCountLessThan(NotificationStatus.FAILED, 3);
        
        log.info("Retrying {} failed notifications", failedNotifications.size());
        
        for (Notification notification : failedNotifications) {
            if (notification.getRetryCount() < notification.getMaxRetries()) {
                sendNotificationByChannel(notification);
                notification.setRetryCount(notification.getRetryCount() + 1);
                notificationRepository.save(notification);
            }
        }
    }

    @Override
    @Transactional
    @Scheduled(fixedRate = 30000) // Run every 30 seconds
    public void processPendingNotifications() {
        Instant beforeTime = Instant.now().minusSeconds(30);
        List<Notification> pendingNotifications = notificationRepository.findPendingNotificationsBefore(beforeTime);
        
        log.debug("Processing {} pending notifications", pendingNotifications.size());
        
        for (Notification notification : pendingNotifications) {
            sendNotificationByChannel(notification);
        }
    }

    private Notification createNotification(NotificationRequest request) {
        String title = request.getTitle();
        String message = request.getMessage();
        String recipient = request.getRecipient();

        // Use template if provided
        if (request.getTemplateCode() != null) {
            Optional<NotificationTemplate> templateOpt = templateRepository.findByCodeAndIsActiveTrue(request.getTemplateCode());
            if (templateOpt.isPresent()) {
                NotificationTemplate template = templateOpt.get();
                title = replaceTemplateVariables(template.getSubject(), request.getTemplateVariables());
                message = replaceTemplateVariables(template.getBody(), request.getTemplateVariables());
            }
        }

        // Determine recipient if not provided
        if (recipient == null || recipient.isEmpty()) {
            recipient = String.valueOf(request.getUserId());
        }

        return Notification.builder()
                .userId(request.getUserId())
                .channel(request.getChannel())
                .type(request.getType())
                .title(title)
                .message(message)
                .recipient(recipient)
                .status(NotificationStatus.PENDING)
                .referenceType(request.getReferenceType())
                .referenceId(request.getReferenceId())
                .metadata(request.getMetadata())
                .maxRetries(request.getMaxRetries() != null ? request.getMaxRetries() : 3)
                .retryCount(0)
                .isRead(false)
                .build();
    }

    private boolean sendNotificationByChannel(Notification notification) {
        try {
            boolean sent = false;
            switch (notification.getChannel()) {
                case EMAIL:
                    sent = emailService.sendEmail(notification);
                    break;
                case SMS:
                    sent = smsService.sendSms(notification);
                    break;
                case WHATSAPP:
                    sent = whatsAppService.sendWhatsApp(notification);
                    break;
                case IN_APP:
                    inAppService.sendInAppNotification(notification);
                    notification.setStatus(NotificationStatus.SENT);
                    notification.setSentAt(Instant.now());
                    notificationRepository.save(notification);
                    sent = true;
                    break;
                default:
                    log.warn("Unsupported notification channel: {}", notification.getChannel());
            }
            return sent;
        } catch (Exception e) {
            log.error("Error sending notification {}: {}", notification.getId(), e.getMessage(), e);
            notification.setStatus(NotificationStatus.FAILED);
            notification.setErrorMessage(e.getMessage());
            notificationRepository.save(notification);
            return false;
        }
    }

    private String replaceTemplateVariables(String template, Map<String, String> variables) {
        if (template == null || variables == null) {
            return template;
        }
        
        String result = template;
        for (Map.Entry<String, String> entry : variables.entrySet()) {
            result = result.replace("{{" + entry.getKey() + "}}", entry.getValue());
        }
        return result;
    }
}

