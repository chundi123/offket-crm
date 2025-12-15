package com.offket.notificationservice.service.impl;

import com.offket.notificationservice.model.Notification;
import com.offket.notificationservice.model.NotificationDelivery;
import com.offket.notificationservice.model.NotificationStatus;
import com.offket.notificationservice.repository.NotificationDeliveryRepository;
import com.offket.notificationservice.service.EmailNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.mail.internet.MimeMessage;
import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailNotificationServiceImpl implements EmailNotificationService {

    private final JavaMailSender mailSender;
    private final NotificationDeliveryRepository deliveryRepository;

    @Override
    @Transactional
    public boolean sendEmail(Notification notification) {
        NotificationDelivery delivery = NotificationDelivery.builder()
                .notification(notification)
                .status(NotificationStatus.PENDING)
                .attemptedAt(Instant.now())
                .build();
        delivery = deliveryRepository.save(delivery);

        try {
            boolean sent = sendEmail(notification.getRecipient(), notification.getTitle(), notification.getMessage());
            
            if (sent) {
                delivery.setStatus(NotificationStatus.SENT);
                delivery.setDeliveredAt(Instant.now());
                notification.setStatus(NotificationStatus.SENT);
                notification.setSentAt(Instant.now());
            } else {
                delivery.setStatus(NotificationStatus.FAILED);
                delivery.setErrorMessage("Failed to send email");
                notification.setStatus(NotificationStatus.FAILED);
            }
            
            deliveryRepository.save(delivery);
            return sent;
        } catch (Exception e) {
            log.error("Error sending email notification {}: {}", notification.getId(), e.getMessage(), e);
            delivery.setStatus(NotificationStatus.FAILED);
            delivery.setErrorMessage(e.getMessage());
            deliveryRepository.save(delivery);
            notification.setStatus(NotificationStatus.FAILED);
            notification.setErrorMessage(e.getMessage());
            return false;
        }
    }

    @Override
    public boolean sendEmail(String to, String subject, String body) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(body, true); // HTML content
            
            mailSender.send(message);
            log.info("Email sent successfully to {}", to);
            return true;
        } catch (Exception e) {
            log.error("Error sending email to {}: {}", to, e.getMessage(), e);
            return false;
        }
    }
}

