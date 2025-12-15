package com.offket.crm.whatsapp.dto.automation;

import lombok.Data;

@Data
public class DealWonEventDto {
    private Long dealId;
    private String dealName;
    private Double dealValue;
    private String customerName;
    private String customerPhoneNumber;
    private String assignedTo;
    private String closedAt;
}