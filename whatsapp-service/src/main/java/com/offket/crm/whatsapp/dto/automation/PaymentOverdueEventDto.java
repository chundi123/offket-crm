package com.offket.crm.whatsapp.dto.automation;

import lombok.Data;

@Data
public class PaymentOverdueEventDto {
    private Long paymentId;
    private String customerName;
    private String customerPhoneNumber;
    private Double amount;
    private String dueDate;
    private Long daysOverdue;
    private String invoiceNumber;
}