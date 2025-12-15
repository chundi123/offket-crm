package com.offket.notificationservice.service.impl;

import com.offket.notificationservice.model.Notification;
import com.offket.notificationservice.model.NotificationDelivery;
import com.offket.notificationservice.model.NotificationStatus;
import com.offket.notificationservice.repository.NotificationDeliveryRepository;
import com.offket.notificationservice.service.WhatsAppNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class WhatsAppNotificationServiceImpl implements WhatsAppNotificationService {

    private final RestTemplate restTemplate;
    private final NotificationDeliveryRepository deliveryRepository;

    @Value("${whatsapp.api.base-url:https://graph.facebook.com/v18.0}")
    private String whatsappApiBaseUrl;

    @Value("${whatsapp.api.phone-number-id:}")
    private String phoneNumberId;

    @Value("${whatsapp.api.access-token:}")
    private String accessToken;

    @Override
    @Transactional
    public boolean sendWhatsApp(Notification notification) {
        NotificationDelivery delivery = NotificationDelivery.builder()
                .notification(notification)
                .status(NotificationStatus.PENDING)
                .attemptedAt(Instant.now())
                .build();
        delivery = deliveryRepository.save(delivery);

        try {
            boolean sent = sendWhatsApp(notification.getRecipient(), notification.getMessage());
            
            if (sent) {
                delivery.setStatus(NotificationStatus.SENT);
                delivery.setDeliveredAt(Instant.now());
                notification.setStatus(NotificationStatus.SENT);
                notification.setSentAt(Instant.now());
            } else {
                delivery.setStatus(NotificationStatus.FAILED);
                delivery.setErrorMessage("Failed to send WhatsApp message");
                notification.setStatus(NotificationStatus.FAILED);
            }
            
            deliveryRepository.save(delivery);
            return sent;
        } catch (Exception e) {
            log.error("Error sending WhatsApp notification {}: {}", notification.getId(), e.getMessage(), e);
            delivery.setStatus(NotificationStatus.FAILED);
            delivery.setErrorMessage(e.getMessage());
            deliveryRepository.save(delivery);
            notification.setStatus(NotificationStatus.FAILED);
            notification.setErrorMessage(e.getMessage());
            return false;
        }
    }

    @Override
    public boolean sendWhatsApp(String to, String message) {
        if (phoneNumberId == null || phoneNumberId.isEmpty() || 
            accessToken == null || accessToken.isEmpty()) {
            log.warn("WhatsApp API not configured");
            return false;
        }

        try {
            String url = String.format("%s/%s/messages", whatsappApiBaseUrl, phoneNumberId);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(accessToken);

            Map<String, Object> payload = new HashMap<>();
            payload.put("messaging_product", "whatsapp");
            payload.put("to", to);
            payload.put("type", "text");

            Map<String, String> text = new HashMap<>();
            text.put("body", message);
            payload.put("text", text);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);
            ResponseEntity<Map> response = restTemplate.exchange(
                    url, HttpMethod.POST, request, Map.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                log.info("WhatsApp message sent successfully to {}", to);
                return true;
            } else {
                log.error("Failed to send WhatsApp message. Status: {}", response.getStatusCode());
                return false;
            }
        } catch (Exception e) {
            log.error("Error sending WhatsApp message to {}: {}", to, e.getMessage(), e);
            return false;
        }
    }
}

