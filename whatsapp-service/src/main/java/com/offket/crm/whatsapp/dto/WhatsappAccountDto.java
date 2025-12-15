package com.offket.crm.whatsapp.dto;

import lombok.Data;

@Data
public class WhatsappAccountDto {
    private Long id;
    private String businessAccountId;
    private String phoneNumberId;
    private String phoneNumber;
    private String displayPhoneNumber;
    private String verifiedName;
    private String qualityRating;
    private Boolean businessInitiatedConversationEnabled;
    private Boolean customerInitiatedConversationEnabled;
    private Boolean referralConversionEnabled;
    private String status;
    private String webhookVerifyToken;
    private String accessToken;
}