package com.offket.crm.whatsapp.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "whatsapp_accounts")
@Getter
@Setter
public class WhatsappAccount extends BaseEntity {

    @Column(name = "business_account_id", nullable = false)
    private String businessAccountId;

    @Column(name = "phone_number_id", nullable = false)
    private String phoneNumberId;

    @Column(name = "phone_number", nullable = false)
    private String phoneNumber;

    @Column(name = "display_phone_number")
    private String displayPhoneNumber;

    @Column(name = "verified_name")
    private String verifiedName;

    @Column(name = "quality_rating")
    @Enumerated(EnumType.STRING)
    private QualityRating qualityRating = QualityRating.GREEN;

    @Column(name = "is_business_initiated_conversation_enabled")
    private Boolean businessInitiatedConversationEnabled = true;

    @Column(name = "is_customer_initiated_conversation_enabled")
    private Boolean customerInitiatedConversationEnabled = true;

    @Column(name = "is_referral_conversion_enabled")
    private Boolean referralConversionEnabled = true;

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private AccountStatus status = AccountStatus.ACTIVE;

    @Column(name = "access_token", nullable = false)
    private String accessToken;

    @Column(name = "webhook_verify_token")
    private String webhookVerifyToken;

    public enum QualityRating {
        GREEN, YELLOW, RED
    }

    public enum AccountStatus {
        ACTIVE, INACTIVE, DISABLED
    }
}