package com.offket.ticketservice.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.offket.ticketservice.model.NotificationChannel;
import com.offket.ticketservice.model.Ticket;
import com.offket.ticketservice.model.TicketNotification;
import com.offket.ticketservice.repository.TicketNotificationRepository;
import com.offket.ticketservice.service.EmailService;
import com.offket.ticketservice.service.NotificationService;
import com.offket.ticketservice.service.WhatsAppService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final TicketNotificationRepository notificationRepository;
    private final EmailService emailService;
    private final WhatsAppService whatsAppService;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public void notifyTicketCreated(Ticket ticket) {
        String message = String.format(
                "New ticket #%s has been created: %s",
                ticket.getTicketNumber(),
                ticket.getSubject()
        );

        // Notify assigned user
        if (ticket.getAssignedToUserId() != null) {
            sendNotification(ticket, NotificationChannel.EMAIL, 
                    String.valueOf(ticket.getAssignedToUserId()),
                    "New Ticket Assigned: " + ticket.getSubject(),
                    message);
        }

        // Notify customer if contact ID is available
        if (ticket.getContactId() != null) {
            sendNotification(ticket, NotificationChannel.EMAIL,
                    String.valueOf(ticket.getContactId()),
                    "Ticket Created: " + ticket.getSubject(),
                    "Your ticket #" + ticket.getTicketNumber() + " has been created. We'll get back to you soon.");
        }

        // Publish to Kafka for chatbot integration
        publishTicketEvent("ticket.created", ticket);
    }

    @Override
    @Transactional
    public void notifyTicketUpdated(Ticket ticket, String updateMessage) {
        String message = String.format(
                "Ticket #%s has been updated: %s",
                ticket.getTicketNumber(),
                updateMessage != null ? updateMessage : ticket.getSubject()
        );

        sendNotification(ticket, NotificationChannel.EMAIL,
                String.valueOf(ticket.getAssignedToUserId()),
                "Ticket Updated: " + ticket.getSubject(),
                message);

        if (ticket.getContactId() != null) {
            sendNotification(ticket, NotificationChannel.EMAIL,
                    String.valueOf(ticket.getContactId()),
                    "Ticket Update: " + ticket.getSubject(),
                    message);
        }

        publishTicketEvent("ticket.updated", ticket);
    }

    @Override
    @Transactional
    public void notifyTicketEscalated(Ticket ticket) {
        String message = String.format(
                "Ticket #%s has been escalated due to SLA concerns. Priority: %s",
                ticket.getTicketNumber(),
                ticket.getPriority()
        );

        // Notify escalated user
        if (ticket.getEscalatedToUserId() != null) {
            sendNotification(ticket, NotificationChannel.EMAIL,
                    String.valueOf(ticket.getEscalatedToUserId()),
                    "Ticket Escalated: " + ticket.getSubject(),
                    message);
        }

        // Also notify original assignee
        sendNotification(ticket, NotificationChannel.EMAIL,
                String.valueOf(ticket.getAssignedToUserId()),
                "Ticket Escalated: " + ticket.getSubject(),
                message);

        publishTicketEvent("ticket.escalated", ticket);
    }

    @Override
    @Transactional
    public void notifySLAWarning(Ticket ticket) {
        String message = String.format(
                "⚠️ SLA Warning: Ticket #%s is approaching its SLA deadline. Please prioritize this ticket.",
                ticket.getTicketNumber()
        );

        sendNotification(ticket, NotificationChannel.EMAIL,
                String.valueOf(ticket.getAssignedToUserId()),
                "SLA Warning: " + ticket.getSubject(),
                message);

        // Send WhatsApp notification if configured
        if (ticket.getContactId() != null) {
            sendNotification(ticket, NotificationChannel.WHATSAPP,
                    String.valueOf(ticket.getContactId()),
                    "SLA Warning",
                    message);
        }

        publishTicketEvent("ticket.sla.warning", ticket);
    }

    @Override
    @Transactional
    public void notifySLABreach(Ticket ticket) {
        String message = String.format(
                "🚨 SLA BREACHED: Ticket #%s has exceeded its SLA deadline! Immediate action required.",
                ticket.getTicketNumber()
        );

        sendNotification(ticket, NotificationChannel.EMAIL,
                String.valueOf(ticket.getAssignedToUserId()),
                "SLA BREACHED: " + ticket.getSubject(),
                message);

        // Escalate automatically
        publishTicketEvent("ticket.sla.breached", ticket);
    }

    @Override
    @Transactional
    public void notifyTicketResolved(Ticket ticket) {
        String message = String.format(
                "Ticket #%s has been resolved: %s",
                ticket.getTicketNumber(),
                ticket.getSubject()
        );

        if (ticket.getContactId() != null) {
            sendNotification(ticket, NotificationChannel.EMAIL,
                    String.valueOf(ticket.getContactId()),
                    "Ticket Resolved: " + ticket.getSubject(),
                    message);

            sendNotification(ticket, NotificationChannel.WHATSAPP,
                    String.valueOf(ticket.getContactId()),
                    "Ticket Resolved",
                    message);
        }

        publishTicketEvent("ticket.resolved", ticket);
    }

    @Override
    @Transactional
    public void notifyTicketClosed(Ticket ticket) {
        String message = String.format(
                "Ticket #%s has been closed: %s",
                ticket.getTicketNumber(),
                ticket.getSubject()
        );

        if (ticket.getContactId() != null) {
            sendNotification(ticket, NotificationChannel.EMAIL,
                    String.valueOf(ticket.getContactId()),
                    "Ticket Closed: " + ticket.getSubject(),
                    message);
        }

        publishTicketEvent("ticket.closed", ticket);
    }

    @Override
    @Transactional
    public void sendNotification(Ticket ticket, NotificationChannel channel, 
                                 String recipient, String subject, String message) {
        try {
            TicketNotification notification = TicketNotification.builder()
                    .ticket(ticket)
                    .channel(channel)
                    .recipient(recipient)
                    .subject(subject)
                    .message(message)
                    .status("PENDING")
                    .retryCount(0)
                    .build();

            notification = notificationRepository.save(notification);

            // Send based on channel
            boolean sent = false;
            switch (channel) {
                case EMAIL:
                    sent = emailService.sendTicketEmail(recipient, subject, message);
                    break;
                case WHATSAPP:
                    sent = whatsAppService.sendTicketMessage(recipient, message);
                    break;
                case CHATBOT:
                    // Chatbot notifications are handled via Kafka
                    sent = true;
                    break;
                default:
                    log.warn("Unsupported notification channel: {}", channel);
            }

            if (sent) {
                notification.setStatus("SENT");
                notification.setSentAt(Instant.now());
            } else {
                notification.setStatus("FAILED");
                notification.setErrorMessage("Failed to send notification");
            }

            notificationRepository.save(notification);
        } catch (Exception e) {
            log.error("Error sending notification: {}", e.getMessage(), e);
        }
    }

    private void publishTicketEvent(String eventType, Ticket ticket) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", eventType);
            event.put("ticketId", ticket.getId());
            event.put("ticketNumber", ticket.getTicketNumber());
            event.put("subject", ticket.getSubject());
            event.put("status", ticket.getStatus());
            event.put("priority", ticket.getPriority());
            event.put("contactId", ticket.getContactId());
            event.put("assignedToUserId", ticket.getAssignedToUserId());
            event.put("slaDeadline", ticket.getSlaDeadline());
            event.put("slaState", ticket.getSlaState());
            event.put("timestamp", Instant.now().toString());

            String eventJson = objectMapper.writeValueAsString(event);
            kafkaTemplate.send("crm.tickets.events", eventJson);
            log.debug("Published ticket event: {}", eventType);
        } catch (Exception e) {
            log.error("Error publishing ticket event: {}", e.getMessage(), e);
        }
    }
}

