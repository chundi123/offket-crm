package com.offket.notificationservice.service;

import com.offket.notificationservice.dto.BulkNotificationRequest;
import com.offket.notificationservice.dto.NotificationRequest;
import com.offket.notificationservice.dto.NotificationResponse;
import com.offket.notificationservice.model.NotificationChannel;
import com.offket.notificationservice.model.NotificationStatus;
import com.offket.notificationservice.model.NotificationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface NotificationService {

    NotificationResponse sendNotification(NotificationRequest request);

    List<NotificationResponse> sendBulkNotification(BulkNotificationRequest request);

    NotificationResponse getById(Long id);

    Page<NotificationResponse> getByUserId(Long userId, Pageable pageable);

    Page<NotificationResponse> getByUserIdAndChannel(Long userId, NotificationChannel channel, Pageable pageable);

    Page<NotificationResponse> getUnreadByUserId(Long userId, Pageable pageable);

    NotificationResponse markAsRead(Long id);

    void markAllAsRead(Long userId);

    Long getUnreadCount(Long userId);

    Long getUnreadCountByChannel(Long userId, NotificationChannel channel);

    void retryFailedNotifications();

    void processPendingNotifications();
}

