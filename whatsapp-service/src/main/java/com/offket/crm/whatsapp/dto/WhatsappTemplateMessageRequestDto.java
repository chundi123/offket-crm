package com.offket.crm.whatsapp.dto;

import lombok.Data;

@Data
public class WhatsappTemplateMessageRequestDto {
    private Long chatSessionId;
    private String from;
    private String to;
    private String templateName;
    private String templateLanguage = "en";
    private Object components;
    private java.util.Map<String, String> templateParams;
}