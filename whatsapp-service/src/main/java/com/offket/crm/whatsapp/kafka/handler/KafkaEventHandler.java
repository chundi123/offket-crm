package com.offket.crm.whatsapp.kafka.handler;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.offket.crm.whatsapp.dto.WhatsappMessageRequestDto;
import com.offket.crm.whatsapp.service.WhatsappMessageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class KafkaEventHandler {

    private static final Logger logger = LoggerFactory.getLogger(KafkaEventHandler.class);

    @Autowired
    private WhatsappMessageService whatsappMessageService;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * Handle lead creation event and send welcome message
     */
    public void handleLeadCreatedEvent(String eventPayload) {
        try {
            JsonNode rootNode = objectMapper.readTree(eventPayload);
            JsonNode leadNode = rootNode.get("lead");

            if (leadNode != null) {
                String phoneNumber = leadNode.get("phoneNumber").asText();
                String leadName = leadNode.has("name") ? leadNode.get("name").asText() : "there";

                // Create and send welcome message
                WhatsappMessageRequestDto messageRequest = new WhatsappMessageRequestDto();
                messageRequest.setTo(phoneNumber);
                messageRequest.setType("text");
                messageRequest.setText("Hi " + leadName + ", welcome to our service! We're excited to have you on board.");

                whatsappMessageService.sendTextMessage(messageRequest);
                logger.info("Welcome message sent to new lead: {}", phoneNumber);
            }
        } catch (Exception e) {
            logger.error("Error handling lead created event: {}", e.getMessage(), e);
        }
    }

    /**
     * Handle ticket status change event and send notification
     */
    public void handleTicketStatusChangeEvent(String eventPayload) {
        try {
            JsonNode rootNode = objectMapper.readTree(eventPayload);
            JsonNode ticketNode = rootNode.get("ticket");

            if (ticketNode != null) {
                String phoneNumber = ticketNode.get("customerPhoneNumber").asText();
                String ticketId = ticketNode.get("id").asText();
                String status = ticketNode.get("status").asText();

                // Create and send status update message
                WhatsappMessageRequestDto messageRequest = new WhatsappMessageRequestDto();
                messageRequest.setTo(phoneNumber);
                messageRequest.setType("text");
                messageRequest.setText("Your ticket #" + ticketId + " status has been updated to: " + status);

                whatsappMessageService.sendTextMessage(messageRequest);
                logger.info("Ticket status update message sent to: {}", phoneNumber);
            }
        } catch (Exception e) {
            logger.error("Error handling ticket status change event: {}", e.getMessage(), e);
        }
    }

    /**
     * Handle task due reminder event and send notification
     */
    public void handleTaskDueReminderEvent(String eventPayload) {
        try {
            JsonNode rootNode = objectMapper.readTree(eventPayload);
            JsonNode taskNode = rootNode.get("task");

            if (taskNode != null) {
                String assigneePhoneNumber = taskNode.get("assigneePhoneNumber").asText();
                String taskTitle = taskNode.get("title").asText();
                String dueDate = taskNode.get("dueDate").asText();

                // Create and send reminder message
                WhatsappMessageRequestDto messageRequest = new WhatsappMessageRequestDto();
                messageRequest.setTo(assigneePhoneNumber);
                messageRequest.setType("text");
                messageRequest.setText("Reminder: Task '" + taskTitle + "' is due on " + dueDate);

                whatsappMessageService.sendTextMessage(messageRequest);
                logger.info("Task due reminder sent to: {}", assigneePhoneNumber);
            }
        } catch (Exception e) {
            logger.error("Error handling task due reminder event: {}", e.getMessage(), e);
        }
    }

    /**
     * Handle deal status change event and send notification
     */
    public void handleDealStatusChangeEvent(String eventPayload) {
        try {
            JsonNode rootNode = objectMapper.readTree(eventPayload);
            JsonNode dealNode = rootNode.get("deal");

            if (dealNode != null) {
                String contactPhoneNumber = dealNode.get("contactPhoneNumber").asText();
                String dealName = dealNode.get("name").asText();
                String status = dealNode.get("status").asText();

                // Create and send status update message
                WhatsappMessageRequestDto messageRequest = new WhatsappMessageRequestDto();
                messageRequest.setTo(contactPhoneNumber);

                if ("WON".equalsIgnoreCase(status)) {
                    messageRequest.setType("text");
                    messageRequest.setText("Congratulations! Your deal '" + dealName + "' has been won. Thank you for choosing us!");
                } else if ("LOST".equalsIgnoreCase(status)) {
                    messageRequest.setType("text");
                    messageRequest.setText("We're sorry to inform you that deal '" + dealName + "' has been marked as lost.");
                } else {
                    messageRequest.setType("text");
                    messageRequest.setText("Deal '" + dealName + "' status has been updated to: " + status);
                }

                whatsappMessageService.sendTextMessage(messageRequest);
                logger.info("Deal status update message sent to: {}", contactPhoneNumber);
            }
        } catch (Exception e) {
            logger.error("Error handling deal status change event: {}", e.getMessage(), e);
        }
    }

    /**
     * Handle payment overdue event and send notification
     */
    public void handlePaymentOverdueEvent(String eventPayload) {
        try {
            JsonNode rootNode = objectMapper.readTree(eventPayload);
            JsonNode paymentNode = rootNode.get("payment");

            if (paymentNode != null) {
                String customerPhoneNumber = paymentNode.get("customerPhoneNumber").asText();
                String invoiceNumber = paymentNode.get("invoiceNumber").asText();
                String amount = paymentNode.get("amount").asText();
                String dueDate = paymentNode.get("dueDate").asText();

                // Create and send overdue reminder message
                WhatsappMessageRequestDto messageRequest = new WhatsappMessageRequestDto();
                messageRequest.setTo(customerPhoneNumber);
                messageRequest.setType("text");
                messageRequest.setText("Payment Reminder: Invoice #" + invoiceNumber + " for $" + amount + 
                    " was due on " + dueDate + ". Please make the payment at your earliest convenience.");

                whatsappMessageService.sendTextMessage(messageRequest);
                logger.info("Payment overdue reminder sent to: {}", customerPhoneNumber);
            }
        } catch (Exception e) {
            logger.error("Error handling payment overdue event: {}", e.getMessage(), e);
        }
    }
}