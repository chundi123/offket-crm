package com.offket.crm.whatsapp.kafka.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.offket.crm.whatsapp.dto.WhatsappTemplateMessageRequestDto;
import com.offket.crm.whatsapp.service.WhatsappMessageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class EnhancedNotificationConsumer {

    private static final Logger logger = LoggerFactory.getLogger(EnhancedNotificationConsumer.class);

    private final ObjectMapper objectMapper;
    private final WhatsappMessageService whatsappMessageService;

    public EnhancedNotificationConsumer(
            ObjectMapper objectMapper,
            WhatsappMessageService whatsappMessageService) {
        this.objectMapper = objectMapper;
        this.whatsappMessageService = whatsappMessageService;
    }

    @KafkaListener(topics = "crm.tickets.created", groupId = "whatsapp-service-group")
    public void handleTicketCreated(String ticketData) {
        try {
            logger.info("Received ticket created event: {}", ticketData);
            Map<String, Object> ticket = objectMapper.readValue(ticketData, Map.class);
            
            String contactPhone = (String) ticket.get("contactPhone");
            String ticketId = ticket.get("id").toString();
            String subject = (String) ticket.get("subject");
            
            if (contactPhone != null) {
                WhatsappTemplateMessageRequestDto request = new WhatsappTemplateMessageRequestDto();
                request.setTo(contactPhone);
                request.setTemplateName("ticket_created");
                request.setTemplateLanguage("en");
                
                Map<String, String> params = new HashMap<>();
                params.put("1", ticketId);
                params.put("2", subject);
                request.setTemplateParams(params);
                
                whatsappMessageService.sendTemplateMessage(request);
                logger.info("Sent ticket created notification to: {}", contactPhone);
            }
        } catch (Exception e) {
            logger.error("Error handling ticket created event: {}", e.getMessage(), e);
        }
    }

    @KafkaListener(topics = "crm.tickets.status.changed", groupId = "whatsapp-service-group")
    public void handleTicketStatusChanged(String ticketData) {
        try {
            logger.info("Received ticket status changed event: {}", ticketData);
            Map<String, Object> ticket = objectMapper.readValue(ticketData, Map.class);
            
            String contactPhone = (String) ticket.get("contactPhone");
            String ticketId = ticket.get("id").toString();
            String status = (String) ticket.get("status");
            
            if (contactPhone != null) {
                WhatsappTemplateMessageRequestDto request = new WhatsappTemplateMessageRequestDto();
                request.setTo(contactPhone);
                request.setTemplateName("ticket_status_update");
                request.setTemplateLanguage("en");
                
                Map<String, String> params = new HashMap<>();
                params.put("1", ticketId);
                params.put("2", status);
                request.setTemplateParams(params);
                
                whatsappMessageService.sendTemplateMessage(request);
                logger.info("Sent ticket status update notification to: {}", contactPhone);
            }
        } catch (Exception e) {
            logger.error("Error handling ticket status changed event: {}", e.getMessage(), e);
        }
    }

    @KafkaListener(topics = "crm.leads.created", groupId = "whatsapp-service-group")
    public void handleLeadCreated(String leadData) {
        try {
            logger.info("Received lead created event: {}", leadData);
            Map<String, Object> lead = objectMapper.readValue(leadData, Map.class);
            
            String contactPhone = (String) lead.get("contactPhone");
            String leadTitle = (String) lead.get("title");
            
            if (contactPhone != null) {
                WhatsappTemplateMessageRequestDto request = new WhatsappTemplateMessageRequestDto();
                request.setTo(contactPhone);
                request.setTemplateName("lead_welcome");
                request.setTemplateLanguage("en");
                
                Map<String, String> params = new HashMap<>();
                params.put("1", leadTitle);
                request.setTemplateParams(params);
                
                whatsappMessageService.sendTemplateMessage(request);
                logger.info("Sent lead welcome notification to: {}", contactPhone);
            }
        } catch (Exception e) {
            logger.error("Error handling lead created event: {}", e.getMessage(), e);
        }
    }

    @KafkaListener(topics = "crm.leads.qualified", groupId = "whatsapp-service-group")
    public void handleLeadQualified(String leadData) {
        try {
            logger.info("Received lead qualified event: {}", leadData);
            Map<String, Object> lead = objectMapper.readValue(leadData, Map.class);
            
            String contactPhone = (String) lead.get("contactPhone");
            String leadTitle = (String) lead.get("title");
            
            if (contactPhone != null) {
                WhatsappTemplateMessageRequestDto request = new WhatsappTemplateMessageRequestDto();
                request.setTo(contactPhone);
                request.setTemplateName("lead_qualified");
                request.setTemplateLanguage("en");
                
                Map<String, String> params = new HashMap<>();
                params.put("1", leadTitle);
                request.setTemplateParams(params);
                
                whatsappMessageService.sendTemplateMessage(request);
                logger.info("Sent lead qualified notification to: {}", contactPhone);
            }
        } catch (Exception e) {
            logger.error("Error handling lead qualified event: {}", e.getMessage(), e);
        }
    }

    @KafkaListener(topics = "crm.payments.due", groupId = "whatsapp-service-group")
    public void handlePaymentDue(String paymentData) {
        try {
            logger.info("Received payment due event: {}", paymentData);
            Map<String, Object> payment = objectMapper.readValue(paymentData, Map.class);
            
            String contactPhone = (String) payment.get("contactPhone");
            String amount = payment.get("amount").toString();
            String dueDate = (String) payment.get("dueDate");
            
            if (contactPhone != null) {
                WhatsappTemplateMessageRequestDto request = new WhatsappTemplateMessageRequestDto();
                request.setTo(contactPhone);
                request.setTemplateName("payment_reminder");
                request.setTemplateLanguage("en");
                
                Map<String, String> params = new HashMap<>();
                params.put("1", amount);
                params.put("2", dueDate);
                request.setTemplateParams(params);
                
                whatsappMessageService.sendTemplateMessage(request);
                logger.info("Sent payment reminder to: {}", contactPhone);
            }
        } catch (Exception e) {
            logger.error("Error handling payment due event: {}", e.getMessage(), e);
        }
    }

    @KafkaListener(topics = "crm.payments.overdue", groupId = "whatsapp-service-group")
    public void handlePaymentOverdue(String paymentData) {
        try {
            logger.info("Received payment overdue event: {}", paymentData);
            Map<String, Object> payment = objectMapper.readValue(paymentData, Map.class);
            
            String contactPhone = (String) payment.get("contactPhone");
            String amount = payment.get("amount").toString();
            String daysOverdue = payment.get("daysOverdue").toString();
            
            if (contactPhone != null) {
                WhatsappTemplateMessageRequestDto request = new WhatsappTemplateMessageRequestDto();
                request.setTo(contactPhone);
                request.setTemplateName("payment_overdue");
                request.setTemplateLanguage("en");
                
                Map<String, String> params = new HashMap<>();
                params.put("1", amount);
                params.put("2", daysOverdue);
                request.setTemplateParams(params);
                
                whatsappMessageService.sendTemplateMessage(request);
                logger.info("Sent payment overdue notification to: {}", contactPhone);
            }
        } catch (Exception e) {
            logger.error("Error handling payment overdue event: {}", e.getMessage(), e);
        }
    }

    @KafkaListener(topics = "crm.payments.received", groupId = "whatsapp-service-group")
    public void handlePaymentReceived(String paymentData) {
        try {
            logger.info("Received payment received event: {}", paymentData);
            Map<String, Object> payment = objectMapper.readValue(paymentData, Map.class);
            
            String contactPhone = (String) payment.get("contactPhone");
            String amount = payment.get("amount").toString();
            String transactionId = payment.get("transactionId").toString();
            
            if (contactPhone != null) {
                WhatsappTemplateMessageRequestDto request = new WhatsappTemplateMessageRequestDto();
                request.setTo(contactPhone);
                request.setTemplateName("payment_received");
                request.setTemplateLanguage("en");
                
                Map<String, String> params = new HashMap<>();
                params.put("1", amount);
                params.put("2", transactionId);
                request.setTemplateParams(params);
                
                whatsappMessageService.sendTemplateMessage(request);
                logger.info("Sent payment received notification to: {}", contactPhone);
            }
        } catch (Exception e) {
            logger.error("Error handling payment received event: {}", e.getMessage(), e);
        }
    }
}

