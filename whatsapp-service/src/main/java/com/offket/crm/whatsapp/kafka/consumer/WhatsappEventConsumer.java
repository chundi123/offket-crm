package com.offket.crm.whatsapp.kafka.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.offket.crm.whatsapp.dto.WhatsappMessageRequestDto;
import com.offket.crm.whatsapp.dto.WhatsappTemplateMessageRequestDto;
import com.offket.crm.whatsapp.dto.automation.*;
import com.offket.crm.whatsapp.service.WhatsappMessageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class WhatsappEventConsumer {

    private static final Logger logger = LoggerFactory.getLogger(WhatsappEventConsumer.class);

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private WhatsappMessageService whatsappMessageService;

    @KafkaListener(topics = "crm.leads.created", groupId = "whatsapp-service-group")
    public void handleNewLead(String leadData) {
        try {
            logger.info("Received new lead event: {}", leadData);
            LeadCreatedEventDto leadEvent = objectMapper.readValue(leadData, LeadCreatedEventDto.class);
            // Send welcome WhatsApp message
            // Implementation would go here
            logger.info("Processed new lead event for lead ID: {}", leadEvent.getLeadId());
        } catch (Exception e) {
            logger.error("Error handling new lead event: {}", e.getMessage(), e);
        }
    }

    @KafkaListener(topics = "crm.tickets.status.changed", groupId = "whatsapp-service-group")
    public void handleTicketStatusChange(String ticketData) {
        try {
            logger.info("Received ticket status change event: {}", ticketData);
            TicketStatusChangedEventDto ticketEvent = objectMapper.readValue(ticketData, TicketStatusChangedEventDto.class);
            // Send status update WhatsApp message
            // Implementation would go here
            logger.info("Processed ticket status change event for ticket ID: {}", ticketEvent.getTicketId());
        } catch (Exception e) {
            logger.error("Error handling ticket status change event: {}", e.getMessage(), e);
        }
    }

    @KafkaListener(topics = "crm.tickets.sla.warning", groupId = "whatsapp-service-group")
    public void handleTicketSLAWarning(String ticketData) {
        try {
            logger.info("Received ticket SLA warning event: {}", ticketData);
            TicketSLAWarningEventDto ticketEvent = objectMapper.readValue(ticketData, TicketSLAWarningEventDto.class);
            // Send SLA warning WhatsApp message
            // Implementation would go here
            logger.info("Processed ticket SLA warning event for ticket ID: {}", ticketEvent.getTicketId());
        } catch (Exception e) {
            logger.error("Error handling ticket SLA warning event: {}", e.getMessage(), e);
        }
    }

    @KafkaListener(topics = "crm.deals.won", groupId = "whatsapp-service-group")
    public void handleDealWon(String dealData) {
        try {
            logger.info("Received deal won event: {}", dealData);
            DealWonEventDto dealEvent = objectMapper.readValue(dealData, DealWonEventDto.class);
            // Send congratulations WhatsApp message
            // Implementation would go here
            logger.info("Processed deal won event for deal ID: {}", dealEvent.getDealId());
        } catch (Exception e) {
            logger.error("Error handling deal won event: {}", e.getMessage(), e);
        }
    }

    @KafkaListener(topics = "crm.tasks.due.reminder", groupId = "whatsapp-service-group")
    public void handleTaskDueReminder(String taskData) {
        try {
            logger.info("Received task due reminder event: {}", taskData);
            TaskDueReminderEventDto taskEvent = objectMapper.readValue(taskData, TaskDueReminderEventDto.class);
            // Send reminder WhatsApp message
            // Implementation would go here
            logger.info("Processed task due reminder event for task ID: {}", taskEvent.getTaskId());
        } catch (Exception e) {
            logger.error("Error handling task due reminder event: {}", e.getMessage(), e);
        }
    }

    @KafkaListener(topics = "crm.payments.overdue", groupId = "whatsapp-service-group")
    public void handlePaymentOverdue(String paymentData) {
        try {
            logger.info("Received payment overdue event: {}", paymentData);
            PaymentOverdueEventDto paymentEvent = objectMapper.readValue(paymentData, PaymentOverdueEventDto.class);
            // Send reminder WhatsApp message
            // Implementation would go here
            logger.info("Processed payment overdue event for payment ID: {}", paymentEvent.getPaymentId());
        } catch (Exception e) {
            logger.error("Error handling payment overdue event: {}", e.getMessage(), e);
        }
    }
}