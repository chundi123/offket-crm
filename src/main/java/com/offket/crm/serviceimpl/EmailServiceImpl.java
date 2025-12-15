package com.offket.crm.serviceimpl;

import com.offket.crm.service.EmailService;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * ENTERPRISE-GRADE Email Service Implementation
 * 
 * CRITICAL FIX: Wrapped with Resilience4j retry for fault tolerance
 * Enhanced logging for production debugging
 */
@Service
public class EmailServiceImpl implements EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailServiceImpl.class);
    
    private final JavaMailSender mailSender;
    private final String mailFrom;
    
    // Constructor injection - mailSender can be null if not configured
    public EmailServiceImpl(@Autowired(required = false) JavaMailSender mailSender,
                           @Value("${spring.mail.username:}") String mailFrom) {
        this.mailSender = mailSender;
        this.mailFrom = mailFrom;
    }

    /**
     * ENTERPRISE-GRADE: Email sending with retry and comprehensive logging
     * 
     * CRITICAL FIX: Wrapped with @Retry annotation
     * Automatically retries on email sending failures
     * Uses exponential backoff (1s, 2s, 4s)
     */
    @Override
    @Retry(name = "emailApi")
    public void sendSimpleMessage(String to, String subject, String text) {
        try {
            // Check if mailSender is configured
            if (mailSender == null) {
                log.error("CRITICAL: JavaMailSender is not configured. Email cannot be sent.");
                log.error("To fix: Configure spring.mail.* properties in application.yml");
                log.error("Email details - To: {}, Subject: {}, Message length: {} chars", 
                         to, subject, text != null ? text.length() : 0);
                // In development, print code to console for testing
                if (text != null && (text.contains("verification code") || text.contains("Verification Code"))) {
                    log.warn("=== VERIFICATION CODE (Email service not configured) ===");
                    log.warn("Email: {}", to);
                    log.warn("Code: {}", extractCodeFromText(text));
                    log.warn("========================================================");
                }
                throw new RuntimeException("Email service is not configured. Please configure spring.mail.* properties.");
            }
            
            SimpleMailMessage message = new SimpleMailMessage();
            if (mailFrom != null && !mailFrom.isEmpty()) {
                message.setFrom(mailFrom);
            }
            message.setTo(to);
            message.setSubject(subject);
            message.setText(text);
            
            log.info("Sending email to: {} | Subject: {}", to, subject);
            mailSender.send(message);
            log.info("Email sent successfully to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage(), e);
            // Re-throw to trigger retry mechanism
            throw new RuntimeException("Failed to send email: " + e.getMessage(), e);
        }
    }
    
    /**
     * Extract verification code from email text for logging
     */
    private String extractCodeFromText(String text) {
        if (text == null) return "N/A";
        // Look for patterns like "code is: 123456" or "code: 123456"
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("(?:code|Code)[: ]+([0-9]{4,6})");
        java.util.regex.Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return "Not found in text";
    }

    @Override
    public void sendNotificationEmail(String to, String notificationType, String details) {
        String subject = "";
        String text = "";

        switch (notificationType) {
            case "NEW_LEAD":
                subject = "New Lead Assigned";
                text = "A new lead has been assigned to you: " + details;
                break;
            case "TASK_ASSIGNED":
                subject = "New Task Assigned";
                text = "A new task has been assigned to you: " + details;
                break;
            case "TASK_REMINDER":
                subject = "Task Reminder";
                text = "Reminder: Task '" + details + "' is due soon.";
                break;
            case "TICKET_ASSIGNED":
                subject = "New Ticket Assigned";
                text = "A new ticket has been assigned to you: " + details;
                break;
            case "TICKET_ESCALATED":
                subject = "Ticket Escalated";
                text = "Ticket has been escalated: " + details;
                break;
            case "SLA_WARNING":
                subject = "SLA Warning";
                text = "SLA is approaching deadline: " + details;
                break;
            case "SLA_BREACH":
                subject = "SLA Breach";
                text = "SLA has been breached: " + details;
                break;
            case "NEW_WEB_LEAD":
                subject = "New Web Lead";
                text = "A new lead has been submitted: " + details;
                break;
            case "TICKET_CLOSED":
                subject = "Ticket Closed";
                text = "Ticket has been closed: " + details;
                break;
            case "LEAD_CONVERTED":
                subject = "Lead Converted";
                text = "Lead has been converted to deal: " + details;
                break;
            case "DEAL_WON":
                subject = "Deal Won!";
                text = "Congratulations! Deal has been won: " + details;
                break;
            case "DEAL_ASSIGNED":
                subject = "New Deal Assigned";
                text = "A new deal has been assigned to you: " + details;
                break;
            case "DEAL_STALE":
                subject = "Stale Deal Alert";
                text = "Deal hasn't been updated: " + details;
                break;
            default:
                subject = "CRM Notification";
                text = details;
        }

        sendSimpleMessage(to, subject, text);
    }
}