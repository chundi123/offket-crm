package com.offket.crm.whatsapp.dto.automation;

import lombok.Data;

@Data
public class TicketSLAWarningEventDto {
    private Long ticketId;
    private String ticketTitle;
    private String customerName;
    private String customerPhoneNumber;
    private String assignedTo;
    private String slaDeadline;
    private Long hoursRemaining;
}