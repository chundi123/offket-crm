package com.offket.crm.controller;

import com.offket.crm.dto.PageResponse;
import com.offket.crm.dto.notification.NotificationRequest;
import com.offket.crm.dto.notification.NotificationResponse;
import com.offket.crm.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
@PreAuthorize("hasAnyRole('ADMIN', 'SALE', 'SALES', 'SUPPORT')")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    // CREATE (ADMIN only)
    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_SUPER_ADMIN')")
    public ResponseEntity<NotificationResponse> create(@Valid @RequestBody NotificationRequest request) {
        NotificationResponse response = notificationService.createNotification(request);
        return ResponseEntity.status(201).body(response);
    }

    // GET MY NOTIFICATIONS
    @GetMapping("/my")
    public ResponseEntity<PageResponse<NotificationResponse>> myNotifications(Pageable pageable) {
        PageResponse<NotificationResponse> response = notificationService.getMyNotifications(pageable);
        return ResponseEntity.ok(response);
    }

    // GET MY UNREAD NOTIFICATIONS
    @GetMapping("/my/unread")
    public ResponseEntity<PageResponse<NotificationResponse>> myUnread(Pageable pageable) {
        PageResponse<NotificationResponse> response = notificationService.getMyUnreadNotifications(pageable);
        return ResponseEntity.ok(response);
    }

    // GET MY UNREAD NOTIFICATIONS COUNT
    @GetMapping("/my/unread/count")
    public ResponseEntity<Long> unreadCount() {
        Long count = notificationService.getMyUnreadCount();
        return ResponseEntity.ok(count);
    }

    // MARK ONE NOTIFICATION AS READ
    @PutMapping("/{id}/read")
    public ResponseEntity<NotificationResponse> markRead(@PathVariable Long id) {
        NotificationResponse response = notificationService.markAsRead(id);
        return ResponseEntity.ok(response);
    }

    // MARK ALL MY NOTIFICATIONS AS READ
    @PutMapping("/my/read-all")
    public ResponseEntity<Void> markAllRead() {
        notificationService.markAllAsRead();
        return ResponseEntity.noContent().build();
    }

    // DELETE A NOTIFICATION
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        notificationService.deleteNotification(id);
        return ResponseEntity.noContent().build();
    }
}