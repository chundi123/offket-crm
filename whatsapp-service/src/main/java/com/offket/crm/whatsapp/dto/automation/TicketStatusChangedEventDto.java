package com.offket.crm.whatsapp.dto.automation;

import lombok.Data;

@Data
public class TicketStatusChangedEventDto {
    private Long ticketId;
    private String ticketTitle;
    private String oldStatus;
    private String newStatus;
    private String customerName;
    private String customerPhoneNumber;
    private String assignedTo;
    private String updatedAt;
}