package com.offket.crm.whatsapp.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class DailyAnalyticsDto {
    private LocalDate date;
    private Integer messagesSent;
    private Integer messagesDelivered;
    private Integer messagesRead;
    private BigDecimal deliveryRate;
    private BigDecimal readRate;
}


