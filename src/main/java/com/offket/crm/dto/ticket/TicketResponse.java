package com.offket.crm.dto.ticket;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import com.offket.crm.dto.user.UserSummaryDto;
import com.offket.crm.dto.contact.ContactResponse;
import com.offket.crm.model.Ticket;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketResponse {
    private Long id;
    private String ticketNumber;
    private String subject;
    private String description;
    private String status;
    private String priority;
    private ContactResponse customer;
    private UserSummaryDto assignedTo;
    private LocalDateTime dueDate;
    private LocalDateTime slaDeadline;
    private String slaState;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime closedAt;
    
    public static TicketResponse from(Ticket ticket) {
        TicketResponse response = new TicketResponse();
        response.setId(ticket.getId());
        response.setTicketNumber(ticket.getTicketNumber());
        response.setSubject(ticket.getSubject());
        response.setDescription(ticket.getDescription());
        response.setStatus(ticket.getStatus() != null ? ticket.getStatus().name() : null);
        response.setPriority(ticket.getPriority() != null ? ticket.getPriority().name() : null);
        response.setDueDate(ticket.getDueDate());
        response.setSlaDeadline(ticket.getSlaDeadline());
        response.setSlaState(ticket.getSlaState() != null ? ticket.getSlaState().name() : null);
        response.setCreatedAt(ticket.getCreatedAt());
        response.setUpdatedAt(ticket.getUpdatedAt());
        response.setClosedAt(ticket.getClosedAt());
        
        try {
            if (ticket.getAssignedTo() != null) {
                UserSummaryDto assignedTo = new UserSummaryDto();
                assignedTo.setId(ticket.getAssignedTo().getId());
                assignedTo.setUsername(ticket.getAssignedTo().getUsername());
                assignedTo.setEmail(ticket.getAssignedTo().getEmail());
                assignedTo.setActive(ticket.getAssignedTo().isActive());
                response.setAssignedTo(assignedTo);
            }
        } catch (org.hibernate.LazyInitializationException e) {
            org.slf4j.LoggerFactory.getLogger(TicketResponse.class)
                .warn("Lazy loading exception for ticket assignedTo: {}", e.getMessage());
            // AssignedTo not loaded, skip it
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(TicketResponse.class)
                .warn("Error loading ticket assignedTo: {}", e.getMessage());
        }
        
        try {
            if (ticket.getCustomer() != null) {
                ContactResponse customer = ContactResponse.from(ticket.getCustomer());
                response.setCustomer(customer);
            }
        } catch (org.hibernate.LazyInitializationException e) {
            org.slf4j.LoggerFactory.getLogger(TicketResponse.class)
                .warn("Lazy loading exception for ticket customer: {}", e.getMessage());
            // Customer not loaded, skip it
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(TicketResponse.class)
                .warn("Error loading ticket customer: {}", e.getMessage());
        }
        
        return response;
    }
}