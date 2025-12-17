package com.offket.crm.service;

import com.offket.crm.model.Notification;
import com.offket.crm.model.AuditLog;
import com.offket.crm.dto.audit.AuditLogResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class WebSocketNotificationService {

    private final SimpMessagingTemplate messagingTemplate;
    
    public WebSocketNotificationService(@Autowired(required = false) SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @SuppressWarnings("null")
    public void sendNotificationToUser(Long userId, Notification notification) {
        try {
            if (messagingTemplate == null) {
                return; // WebSocket not configured, silently skip
            }
            String destination = "/queue/notifications/user/" + userId;
            messagingTemplate.convertAndSend(destination, notification);
        } catch (Exception e) {
            // Silently handle WebSocket errors
        }
    }

    @SuppressWarnings("null")
    public void broadcastNotification(Notification notification) {
        try {
            if (messagingTemplate == null) {
                return; // WebSocket not configured, silently skip
            }
            messagingTemplate.convertAndSend("/topic/notifications", notification);
        } catch (Exception e) {
            // Silently handle WebSocket errors
        }
    }
    
    /**
     * Broadcast audit log to all admins in real-time
     */
    @SuppressWarnings("null")
    public void broadcastAuditLog(AuditLog auditLog) {
        try {
            if (messagingTemplate == null) {
                return; // WebSocket not configured, silently skip
            }
            AuditLogResponse response = AuditLogResponse.from(auditLog);
            messagingTemplate.convertAndSend("/topic/audit-logs", response);
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(WebSocketNotificationService.class)
                .warn("Failed to broadcast audit log: {}", e.getMessage());
        }
    }
}