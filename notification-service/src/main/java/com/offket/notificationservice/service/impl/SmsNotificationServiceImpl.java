package com.offket.notificationservice.service.impl;

import com.offket.notificationservice.model.Notification;
import com.offket.notificationservice.model.NotificationDelivery;
import com.offket.notificationservice.model.NotificationStatus;
import com.offket.notificationservice.repository.NotificationDeliveryRepository;
import com.offket.notificationservice.service.SmsNotificationService;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class SmsNotificationServiceImpl implements SmsNotificationService {

    private final NotificationDeliveryRepository deliveryRepository;

    @Value("${sms.twilio.enabled:false}")
    private boolean twilioEnabled;

    @Value("${sms.twilio.account-sid:}")
    private String accountSid;

    @Value("${sms.twilio.auth-token:}")
    private String authToken;

    @Value("${sms.twilio.from-number:}")
    private String fromNumber;

    @Override
    @Transactional
    public boolean sendSms(Notification notification) {
        NotificationDelivery delivery = NotificationDelivery.builder()
                .notification(notification)
                .status(NotificationStatus.PENDING)
                .attemptedAt(Instant.now())
                .build();
        delivery = deliveryRepository.save(delivery);

        try {
            boolean sent = sendSms(notification.getRecipient(), notification.getMessage());
            
            if (sent) {
                delivery.setStatus(NotificationStatus.SENT);
                delivery.setDeliveredAt(Instant.now());
                notification.setStatus(NotificationStatus.SENT);
                notification.setSentAt(Instant.now());
            } else {
                delivery.setStatus(NotificationStatus.FAILED);
                delivery.setErrorMessage("Failed to send SMS");
                notification.setStatus(NotificationStatus.FAILED);
            }
            
            deliveryRepository.save(delivery);
            return sent;
        } catch (Exception e) {
            log.error("Error sending SMS notification {}: {}", notification.getId(), e.getMessage(), e);
            delivery.setStatus(NotificationStatus.FAILED);
            delivery.setErrorMessage(e.getMessage());
            deliveryRepository.save(delivery);
            notification.setStatus(NotificationStatus.FAILED);
            notification.setErrorMessage(e.getMessage());
            return false;
        }
    }

    @Override
    public boolean sendSms(String to, String message) {
        if (!twilioEnabled || accountSid == null || accountSid.isEmpty()) {
            log.warn("Twilio SMS is not enabled or not configured");
            return false;
        }

        try {
            Twilio.init(accountSid, authToken);
            
            Message twilioMessage = Message.creator(
                    new PhoneNumber(to),
                    new PhoneNumber(fromNumber),
                    message
            ).create();

            log.info("SMS sent successfully to {} with SID: {}", to, twilioMessage.getSid());
            return true;
        } catch (Exception e) {
            log.error("Error sending SMS to {}: {}", to, e.getMessage(), e);
            return false;
        }
    }
}

