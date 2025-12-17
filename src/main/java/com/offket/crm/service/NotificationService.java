package com.offket.crm.service;

import com.offket.crm.dto.PageResponse;
import com.offket.crm.dto.notification.NotificationRequest;
import com.offket.crm.dto.notification.NotificationResponse;
import com.offket.crm.model.Notification;
import org.springframework.data.domain.Pageable;

public interface NotificationService {
    PageResponse<NotificationResponse> listNotifications(Pageable pageable);
    NotificationResponse getNotification(Long id);
    NotificationResponse createNotification(NotificationRequest notificationRequest);
    void deleteNotification(Long id);
    PageResponse<NotificationResponse> getMyNotifications(Pageable pageable);
    PageResponse<NotificationResponse> getMyUnreadNotifications(Pageable pageable);
    Long getMyUnreadCount();
    NotificationResponse markAsRead(Long id);
    void markAllAsRead();
    
    // Lead notifications
    void notifyLeadAssigned(Long userId, Long leadId, String leadName);
    void notifyLeadConverted(Long userId, Long leadId, String leadName);
    void notifyLeadFollowUp(Long userId, Long leadId, String leadName);
    
    // Deal notifications
    void notifyDealAssigned(Long userId, Long dealId, String dealTitle);
    void notifyDealWon(Long dealId, String dealTitle);
    void notifyDealStale(Long dealId, String dealTitle);
    void notifyDealFollowUp(Long userId, Long dealId, String dealTitle);
    
    // Task notifications
    void notifyTaskAssigned(Long userId, Long taskId, String taskTitle);
    void notifyTaskReminder(Long userId, Long taskId, String taskTitle);
    
    // Ticket notifications
    void notifyTicketAssigned(Long userId, Long ticketId, String ticketSubject);
    void notifyTicketClosed(Long ticketId, String ticketSubject);
    void notifyTicketEscalated(Long userId, Long ticketId, String ticketSubject);
    void notifyTicketFollowUp(Long userId, Long ticketId, String ticketSubject);
    void notifySLAWarning(Long ticketId, String ticketSubject);
    void notifySLABreach(Long ticketId, String ticketSubject);
    
    // System notifications
    void notifyNewWebLead(Long leadId, String leadName);
    
    // Admin notifications - notify all admins about sales/support activities
    void notifyAdmins(String title, String message, String referenceType, Long referenceId);
    
    // WebSocket notifications
    void sendWebSocketNotification(Long userId, Notification notification);
    void broadcastWebSocketNotification(Notification notification);
}