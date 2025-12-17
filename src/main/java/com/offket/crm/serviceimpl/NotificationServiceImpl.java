package com.offket.crm.serviceimpl;

import com.offket.crm.dto.PageResponse;
import com.offket.crm.dto.notification.NotificationRequest;
import com.offket.crm.dto.notification.NotificationResponse;
import com.offket.crm.dto.user.UserSummaryDto;
import com.offket.crm.event.NotificationEvent;
import com.offket.crm.model.Notification;
import com.offket.crm.model.NotificationType;
import com.offket.crm.model.NotificationStatus;
import com.offket.crm.model.User;
import com.offket.crm.repository.NotificationRepository;
import com.offket.crm.repository.UserRepository;
import com.offket.crm.service.KafkaNotificationService;
import com.offket.crm.service.NotificationService;
import com.offket.crm.service.SecurityService;
import com.offket.crm.service.WebSocketNotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final Optional<KafkaNotificationService> kafkaNotificationService;
    private final WebSocketNotificationService webSocketNotificationService;
    private final SecurityService securityService;

    public NotificationServiceImpl(NotificationRepository notificationRepository,
                                   UserRepository userRepository,
                                   @Autowired(required = false) KafkaNotificationService kafkaNotificationService,
                                   WebSocketNotificationService webSocketNotificationService,
                                   SecurityService securityService) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.kafkaNotificationService = Optional.ofNullable(kafkaNotificationService);
        this.webSocketNotificationService = webSocketNotificationService;
        this.securityService = securityService;
    }
    
    /**
     * Helper method to create and save a database notification
     */
    @Transactional
    private Notification createDatabaseNotification(Long userId, String title, String message, 
                                                     NotificationType type, String referenceType, Long referenceId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + userId));
        
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(type != null ? type : NotificationType.INFO);
        notification.setStatus(NotificationStatus.UNREAD);
        notification.setReferenceType(referenceType);
        notification.setReferenceId(referenceId);
        
        Notification saved = notificationRepository.save(notification);
        
        // Send WebSocket notification
        try {
            webSocketNotificationService.sendNotificationToUser(userId, saved);
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(NotificationServiceImpl.class)
                .warn("Failed to send WebSocket notification: {}", e.getMessage());
        }
        
        return saved;
    }
    
    /**
     * Notify all admin users about an event (scoped to current admin context)
     */
    @Transactional
    private void notifyAllAdmins(String title, String message, NotificationType type, 
                                  String referenceType, Long referenceId) {
        User currentUser = securityService.getCurrentUser();
        Long adminContextId = securityService.getAdminContextId(currentUser);
        
        List<User> adminsToNotify;
        if (adminContextId == null) {
            // SUPER_ADMIN - notify all admins
            adminsToNotify = userRepository.findAllAdmins();
        } else {
            // Regular ADMIN - only notify the admin in their context (themselves)
            User admin = userRepository.findById(adminContextId)
                    .orElse(null);
            if (admin != null && admin.isActive()) {
                adminsToNotify = java.util.Collections.singletonList(admin);
            } else {
                adminsToNotify = java.util.Collections.emptyList();
            }
        }
        
        for (User admin : adminsToNotify) {
            if (admin.isActive() && admin.getId() != null) {
                createDatabaseNotification(admin.getId(), title, message, type, referenceType, referenceId);
            }
        }
    }
    
    @Override
    @Transactional
    public void notifyAdmins(String title, String message, String referenceType, Long referenceId) {
        notifyAllAdmins(title, message, NotificationType.INFO, referenceType, referenceId);
    }

    @Override
    @Transactional
    public void notifyLeadAssigned(Long userId, Long leadId, String leadName) {
        // Create database notification for assigned user
        createDatabaseNotification(userId, "New Lead Assigned", 
            "You have been assigned a new lead: " + leadName, 
            NotificationType.INFO, "LEAD", leadId);
        
        // Send Kafka event if available
        NotificationEvent event = new NotificationEvent();
        event.setUserId(userId);
        event.setTitle("New Lead Assigned");
        event.setMessage("You have been assigned a new lead: " + leadName);
        event.setType("INFO");
        event.setReferenceId(leadId);
        event.setReferenceType("LEAD");
        kafkaNotificationService.ifPresent(service -> service.sendNotification(event));
    }

    @Override
    @Transactional
    public void notifyTaskAssigned(Long userId, Long taskId, String taskTitle) {
        // Create database notification for assigned user
        createDatabaseNotification(userId, "New Task Assigned", 
            "You have been assigned a new task: " + taskTitle, 
            NotificationType.INFO, "TASK", taskId);
        
        // Send Kafka event if available
        NotificationEvent event = new NotificationEvent();
        event.setUserId(userId);
        event.setTitle("New Task Assigned");
        event.setMessage("You have been assigned a new task: " + taskTitle);
        event.setType("INFO");
        event.setReferenceId(taskId);
        event.setReferenceType("TASK");
        kafkaNotificationService.ifPresent(service -> service.sendNotification(event));
    }
    
    @Override
    @Transactional
    public void notifyTaskReminder(Long userId, Long taskId, String taskTitle) {
        // Create database notification
        createDatabaseNotification(userId, "Task Reminder", 
            "Reminder: Task '" + taskTitle + "' is due soon.", 
            NotificationType.WARNING, "TASK", taskId);
        
        // Send Kafka event if available
        NotificationEvent event = new NotificationEvent();
        event.setUserId(userId);
        event.setTitle("Task Reminder");
        event.setMessage("Reminder: Task '" + taskTitle + "' is due soon.");
        event.setType("WARNING");
        event.setReferenceId(taskId);
        event.setReferenceType("TASK");
        kafkaNotificationService.ifPresent(service -> service.sendNotification(event));
    }

    @Override
    @Transactional
    public void notifyTicketAssigned(Long userId, Long ticketId, String ticketSubject) {
        // Create database notification for assigned user
        createDatabaseNotification(userId, "New Ticket Assigned", 
            "You have been assigned a new ticket: " + ticketSubject, 
            NotificationType.INFO, "TICKET", ticketId);
        
        // Send Kafka event if available
        NotificationEvent event = new NotificationEvent();
        event.setUserId(userId);
        event.setTitle("New Ticket Assigned");
        event.setMessage("You have been assigned a new ticket: " + ticketSubject);
        event.setType("INFO");
        event.setReferenceId(ticketId);
        event.setReferenceType("TICKET");
        kafkaNotificationService.ifPresent(service -> service.sendNotification(event));
    }
    
    @Override
    @Transactional
    public void notifyTicketEscalated(Long userId, Long ticketId, String ticketSubject) {
        // Create database notification
        createDatabaseNotification(userId, "Ticket Escalated", 
            "Ticket '" + ticketSubject + "' has been escalated.", 
            NotificationType.WARNING, "TICKET", ticketId);
        
        // Send Kafka event if available
        NotificationEvent event = new NotificationEvent();
        event.setUserId(userId);
        event.setTitle("Ticket Escalated");
        event.setMessage("Ticket '" + ticketSubject + "' has been escalated.");
        event.setType("WARNING");
        event.setReferenceId(ticketId);
        event.setReferenceType("TICKET");
        kafkaNotificationService.ifPresent(service -> service.sendNotification(event));
    }
    
    @Override
    public void notifySLAWarning(Long ticketId, String ticketSubject) {
        NotificationEvent event = new NotificationEvent();
        event.setUserId(null); // Broadcast to all relevant users
        event.setTitle("SLA Warning");
        event.setMessage("SLA for ticket '" + ticketSubject + "' is approaching its deadline.");
        event.setType("WARNING");
        event.setReferenceId(ticketId);
        event.setReferenceType("TICKET");
        
        kafkaNotificationService.ifPresent(service -> service.sendNotification(event));
    }
    
    @Override
    public void notifySLABreach(Long ticketId, String ticketSubject) {
        NotificationEvent event = new NotificationEvent();
        event.setUserId(null); // Broadcast to all relevant users
        event.setTitle("SLA Breach");
        event.setMessage("SLA for ticket '" + ticketSubject + "' has been breached!");
        event.setType("ERROR");
        event.setReferenceId(ticketId);
        event.setReferenceType("TICKET");
        
        kafkaNotificationService.ifPresent(service -> service.sendNotification(event));
    }
    
    @Override
    public void notifyNewWebLead(Long leadId, String leadName) {
        NotificationEvent event = new NotificationEvent();
        event.setUserId(null); // Broadcast to sales team
        event.setTitle("New Web Lead");
        event.setMessage("A new lead has been submitted through the website: " + leadName);
        event.setType("INFO");
        event.setReferenceId(leadId);
        event.setReferenceType("LEAD");
        
        kafkaNotificationService.ifPresent(service -> service.sendNotification(event));
    }
    
    @Override
    public void notifyTicketClosed(Long ticketId, String ticketSubject) {
        NotificationEvent event = new NotificationEvent();
        event.setUserId(null); // Broadcast to all relevant users
        event.setTitle("Ticket Closed");
        event.setMessage("Ticket '" + ticketSubject + "' has been closed.");
        event.setType("SUCCESS");
        event.setReferenceId(ticketId);
        event.setReferenceType("TICKET");
        
        kafkaNotificationService.ifPresent(service -> service.sendNotification(event));
    }
    
    @Override
    @Transactional
    public void notifyLeadConverted(Long userId, Long leadId, String leadName) {
        // Create database notification for user
        createDatabaseNotification(userId, "Lead Converted", 
            "Lead '" + leadName + "' has been converted to a deal.", 
            NotificationType.SUCCESS, "LEAD", leadId);
        
        // Send Kafka event if available
        NotificationEvent event = new NotificationEvent();
        event.setUserId(userId);
        event.setTitle("Lead Converted");
        event.setMessage("Lead '" + leadName + "' has been converted to a deal.");
        event.setType("SUCCESS");
        event.setReferenceId(leadId);
        event.setReferenceType("LEAD");
        kafkaNotificationService.ifPresent(service -> service.sendNotification(event));
    }
    
    @Override
    @Transactional
    public void notifyDealWon(Long dealId, String dealTitle) {
        // Notify all admins about won deal
        notifyAllAdmins("Deal Won!", 
            "Congratulations! Deal '" + dealTitle + "' has been won.", 
            NotificationType.SUCCESS, "DEAL", dealId);
        
        // Send Kafka event if available
        NotificationEvent event = new NotificationEvent();
        event.setUserId(null); // Broadcast to sales team
        event.setTitle("Deal Won!");
        event.setMessage("Congratulations! Deal '" + dealTitle + "' has been won.");
        event.setType("SUCCESS");
        event.setReferenceId(dealId);
        event.setReferenceType("DEAL");
        kafkaNotificationService.ifPresent(service -> service.sendNotification(event));
    }
    
    @Override
    @Transactional
    public void notifyDealAssigned(Long userId, Long dealId, String dealTitle) {
        // Create database notification for assigned user
        createDatabaseNotification(userId, "New Deal Assigned", 
            "You have been assigned a new deal: " + dealTitle, 
            NotificationType.INFO, "DEAL", dealId);
        
        // Send Kafka event if available
        NotificationEvent event = new NotificationEvent();
        event.setUserId(userId);
        event.setTitle("New Deal Assigned");
        event.setMessage("You have been assigned a new deal: " + dealTitle);
        event.setType("INFO");
        event.setReferenceId(dealId);
        event.setReferenceType("DEAL");
        kafkaNotificationService.ifPresent(service -> service.sendNotification(event));
    }
    
    @Override
    public void notifyDealStale(Long dealId, String dealTitle) {
        NotificationEvent event = new NotificationEvent();
        event.setUserId(null); // Broadcast to owner
        event.setTitle("Stale Deal Alert");
        event.setMessage("Deal '" + dealTitle + "' hasn't been updated in 30 days. Please review.");
        event.setType("WARNING");
        event.setReferenceId(dealId);
        event.setReferenceType("DEAL");
        
        kafkaNotificationService.ifPresent(service -> service.sendNotification(event));
    }
    
    @Override
    public void notifyLeadFollowUp(Long userId, Long leadId, String leadName) {
        NotificationEvent event = new NotificationEvent();
        event.setUserId(userId);
        event.setTitle("Lead Follow-up Reminder");
        event.setMessage("Reminder: Please follow up with lead '" + leadName + "'. It has been a while since last contact.");
        event.setType("INFO");
        event.setReferenceId(leadId);
        event.setReferenceType("LEAD");
        
        kafkaNotificationService.ifPresent(service -> service.sendNotification(event));
    }
    
    @Override
    public void notifyDealFollowUp(Long userId, Long dealId, String dealTitle) {
        NotificationEvent event = new NotificationEvent();
        event.setUserId(userId);
        event.setTitle("Deal Follow-up Reminder");
        event.setMessage("Reminder: Please follow up on deal '" + dealTitle + "'. It has been a while since last update.");
        event.setType("INFO");
        event.setReferenceId(dealId);
        event.setReferenceType("DEAL");
        
        kafkaNotificationService.ifPresent(service -> service.sendNotification(event));
    }
    
    @Override
    public void notifyTicketFollowUp(Long userId, Long ticketId, String ticketSubject) {
        NotificationEvent event = new NotificationEvent();
        event.setUserId(userId);
        event.setTitle("Ticket Follow-up Reminder");
        event.setMessage("Reminder: Please follow up on ticket '" + ticketSubject + "'. It has been a while since last update.");
        event.setType("INFO");
        event.setReferenceId(ticketId);
        event.setReferenceType("TICKET");
        
        kafkaNotificationService.ifPresent(service -> service.sendNotification(event));
    }
    
    // WebSocket notifications
    @Override
    public void sendWebSocketNotification(Long userId, Notification notification) {
        webSocketNotificationService.sendNotificationToUser(userId, notification);
    }
    
    @Override
    public void broadcastWebSocketNotification(Notification notification) {
        webSocketNotificationService.broadcastNotification(notification);
    }
    
    // Additional methods needed by the controller
    @Override
    public NotificationResponse createNotification(NotificationRequest request) {
        Notification notification = new Notification();
        notification.setTitle(request.getTitle());
        notification.setMessage(request.getMessage());
        
        if (request.getCreatedForId() != null) {
            User user = userRepository.findById(request.getCreatedForId())
                    .orElseThrow(() -> new EntityNotFoundException("User not found"));
            notification.setUser(user);
        }
        
        try {
            if (request.getType() != null) {
                notification.setType(NotificationType.valueOf(request.getType()));
            }
        } catch (IllegalArgumentException e) {
            notification.setType(NotificationType.INFO);
        }
        
        notification.setStatus(NotificationStatus.UNREAD);
        notification.setReferenceId(request.getReferenceId());
        notification.setReferenceType(request.getReferenceType());
        
        Notification saved = notificationRepository.save(notification);
        
        // Send WebSocket notification
        if (request.getCreatedForId() != null) {
            sendWebSocketNotification(request.getCreatedForId(), saved);
        } else {
            broadcastWebSocketNotification(saved);
        }
        
        return mapToResponse(saved);
    }
    
    @Override
    @Transactional(readOnly = true)
    public PageResponse<NotificationResponse> getMyNotifications(Pageable pageable) {
        User currentUser = securityService.getCurrentUser();
        if (currentUser == null || currentUser.getId() == null) {
            return new PageResponse<NotificationResponse>(List.of(), 0, 10, 0, 0);
        }
        
        Page<Notification> notifications = notificationRepository.findByUserId(currentUser.getId(), pageable);
        return new PageResponse<NotificationResponse>(
                notifications.getContent().stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList()),
                notifications.getNumber(),
                notifications.getSize(),
                notifications.getTotalElements(),
                notifications.getTotalPages()
        );
    }
    
    @Override
    @Transactional(readOnly = true)
    public PageResponse<NotificationResponse> getMyUnreadNotifications(Pageable pageable) {
        User currentUser = securityService.getCurrentUser();
        if (currentUser == null || currentUser.getId() == null) {
            return new PageResponse<NotificationResponse>(List.of(), 0, 10, 0, 0);
        }
        
        Page<Notification> notifications = notificationRepository.findByUserIdAndStatus(
            currentUser.getId(), NotificationStatus.UNREAD, pageable);
        return new PageResponse<NotificationResponse>(
                notifications.getContent().stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList()),
                notifications.getNumber(),
                notifications.getSize(),
                notifications.getTotalElements(),
                notifications.getTotalPages()
        );
    }
    
    @Override
    @Transactional(readOnly = true)
    public Long getMyUnreadCount() {
        User currentUser = securityService.getCurrentUser();
        if (currentUser == null || currentUser.getId() == null) {
            return 0L;
        }
        
        List<Notification> unread = notificationRepository.findByUserIdAndStatus(
            currentUser.getId(), NotificationStatus.UNREAD);
        return (long) unread.size();
    }
    
    @Override
    public NotificationResponse markAsRead(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Notification not found"));
        notification.setStatus(NotificationStatus.READ);
        notification.setReadAt(java.time.LocalDateTime.now());
        Notification saved = notificationRepository.save(notification);
        return mapToResponse(saved);
    }
    
    @Override
    @Transactional
    public void markAllAsRead() {
        User currentUser = securityService.getCurrentUser();
        if (currentUser == null || currentUser.getId() == null) {
            return;
        }
        
        List<Notification> unread = notificationRepository.findByUserIdAndStatus(
            currentUser.getId(), NotificationStatus.UNREAD);
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        for (Notification notification : unread) {
            notification.setStatus(NotificationStatus.READ);
            notification.setReadAt(now);
        }
        notificationRepository.saveAll(unread);
    }
    
    @Override
    public void deleteNotification(Long id) {
        notificationRepository.deleteById(id);
    }
    
    @Override
    public PageResponse<NotificationResponse> listNotifications(Pageable pageable) {
        // Only admin can list all notifications - filter by admin context
        User currentUser = securityService.getCurrentUser();
        Page<Notification> notifications;
        
        if (securityService.isAdmin(currentUser)) {
            java.util.List<Long> adminContextUserIds = securityService.getAdminContextUserIds();
            if (adminContextUserIds.isEmpty()) {
                // SUPER_ADMIN - can see all notifications
                notifications = notificationRepository.findAll(pageable);
            } else {
                // Regular ADMIN - see only notifications from their admin context
                notifications = notificationRepository.findByAdminContextUserIds(adminContextUserIds, pageable);
            }
        } else {
            // Non-admin users can only see their own notifications
            notifications = notificationRepository.findByUserId(currentUser.getId(), pageable);
        }
        
        return new PageResponse<NotificationResponse>(
                notifications.getContent().stream().map(this::mapToResponse).collect(Collectors.toList()),
                notifications.getNumber(),
                notifications.getSize(),
                notifications.getTotalElements(),
                notifications.getTotalPages()
        );
    }
    
    @Override
    public NotificationResponse getNotification(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Notification not found"));
        return mapToResponse(notification);
    }
    
    private NotificationResponse mapToResponse(Notification notification) {
        NotificationResponse response = new NotificationResponse();
        response.setId(notification.getId());
        response.setTitle(notification.getTitle());
        response.setMessage(notification.getMessage());
        response.setType(notification.getType() != null ? notification.getType().name() : null);
        response.setStatus(notification.getStatus() != null ? notification.getStatus().name() : null);
        response.setReferenceType(notification.getReferenceType());
        response.setReferenceId(notification.getReferenceId());
        response.setCreatedAt(notification.getCreatedAt());
        response.setReadAt(notification.getReadAt());
        
        if (notification.getCreatedFor() != null) {
            UserSummaryDto userSummary = new UserSummaryDto();
            userSummary.setId(notification.getCreatedFor().getId());
            userSummary.setUsername(notification.getCreatedFor().getUsername());
            userSummary.setEmail(notification.getCreatedFor().getEmail());
            response.setCreatedFor(userSummary);
        }
        
        return response;
    }
}