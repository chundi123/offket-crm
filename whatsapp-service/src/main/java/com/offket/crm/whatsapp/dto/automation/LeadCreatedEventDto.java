package com.offket.crm.whatsapp.dto.automation;

import lombok.Data;

@Data
public class LeadCreatedEventDto {
    private Long leadId;
    private String leadName;
    private String leadPhoneNumber;
    private String leadEmail;
    private String assignedTo;
    private String source;
    private String createdAt;
}