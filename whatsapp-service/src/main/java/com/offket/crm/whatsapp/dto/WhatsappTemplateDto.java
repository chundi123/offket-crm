package com.offket.crm.whatsapp.dto;

import lombok.Data;

@Data
public class WhatsappTemplateDto {
    private Long id;
    private Long accountId;
    private String name;
    private String category;
    private String language;
    private String status;
    private String components;
    private String rejectedReason;
}