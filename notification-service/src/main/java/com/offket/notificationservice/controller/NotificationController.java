package com.offket.notificationservice.controller;

import com.offket.notificationservice.dto.BulkNotificationRequest;
import com.offket.notificationservice.dto.NotificationRequest;
import com.offket.notificationservice.dto.NotificationResponse;
import com.offket.notificationservice.model.NotificationChannel;
import com.offket.notificationservice.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping
    public ResponseEntity<NotificationResponse> sendNotification(@Valid @RequestBody NotificationRequest request) {
        return ResponseEntity.status(201).body(notificationService.sendNotification(request));
    }

    @PostMapping("/bulk")
    public ResponseEntity<List<NotificationResponse>> sendBulkNotification(
            @Valid @RequestBody BulkNotificationRequest request) {
        return ResponseEntity.status(201).body(notificationService.sendBulkNotification(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<NotificationResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(notificationService.getById(id));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<Page<NotificationResponse>> getByUserId(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") Sort.Direction sortDir) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDir, sortBy));
        return ResponseEntity.ok(notificationService.getByUserId(userId, pageable));
    }

    @GetMapping("/user/{userId}/channel/{channel}")
    public ResponseEntity<Page<NotificationResponse>> getByUserIdAndChannel(
            @PathVariable Long userId,
            @PathVariable NotificationChannel channel,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(notificationService.getByUserIdAndChannel(userId, channel, pageable));
    }

    @GetMapping("/user/{userId}/unread")
    public ResponseEntity<Page<NotificationResponse>> getUnreadByUserId(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(notificationService.getUnreadByUserId(userId, pageable));
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<NotificationResponse> markAsRead(@PathVariable Long id) {
        return ResponseEntity.ok(notificationService.markAsRead(id));
    }

    @PutMapping("/user/{userId}/read-all")
    public ResponseEntity<Void> markAllAsRead(@PathVariable Long userId) {
        notificationService.markAllAsRead(userId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/user/{userId}/unread-count")
    public ResponseEntity<Long> getUnreadCount(@PathVariable Long userId) {
        return ResponseEntity.ok(notificationService.getUnreadCount(userId));
    }

    @GetMapping("/user/{userId}/unread-count/{channel}")
    public ResponseEntity<Long> getUnreadCountByChannel(
            @PathVariable Long userId,
            @PathVariable NotificationChannel channel) {
        return ResponseEntity.ok(notificationService.getUnreadCountByChannel(userId, channel));
    }
}

