package com.offket.crm.whatsapp.dto;

import lombok.Data;

@Data
public class WhatsappMessageRequestDto {
    private Long chatSessionId;
    private String from;
    private String to;
    private String type;
    private String text;
    private String mediaUrl;
    private String caption;
    private String fileName;
    private String templateName;
    private String languageCode = "en";
    private Object templateParameters;
}