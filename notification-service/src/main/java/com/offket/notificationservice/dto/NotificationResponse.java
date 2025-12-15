package com.offket.notificationservice.dto;

import com.offket.notificationservice.model.NotificationChannel;
import com.offket.notificationservice.model.NotificationStatus;
import com.offket.notificationservice.model.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {

    private Long id;
    private Long userId;
    private NotificationChannel channel;
    private NotificationType type;
    private String title;
    private String message;
    private NotificationStatus status;
    private String recipient;
    private Boolean isRead;
    private Instant readAt;
    private Instant sentAt;
    private Instant deliveredAt;
    private String referenceType;
    private Long referenceId;
    private String errorMessage;
    private Integer retryCount;
    private String metadata;
    private Instant createdAt;
    private Instant updatedAt;
}

