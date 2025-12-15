package com.offket.crm.whatsapp.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "whatsapp_chat_sessions",
       indexes = {
           @Index(name = "idx_account_wa_id", columnList = "account_id, wa_id"),
           @Index(name = "idx_entity", columnList = "entity_type, entity_id"),
           @Index(name = "idx_last_message", columnList = "last_message_at"),
           @Index(name = "idx_unread", columnList = "unread_count"),
           @Index(name = "idx_wa_phone", columnList = "wa_phone")
       })
@Getter
@Setter
public class WhatsappChatSession extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id")
    private WhatsappAccount account;

    @Column(name = "account_id_external")
    private String accountId;

    @Column(name = "wa_id")
    private String waId; // WhatsApp ID of the contact

    @Column(name = "wa_phone")
    private String waPhone; // Phone number of the contact

    @Column(name = "phone_number")
    private String phoneNumber; // legacy phone number field

    @Column(name = "profile_name")
    private String profileName; // Display name of the contact

    @Column(name = "entity_type")
    private String entityType; // LEAD, CONTACT, DEAL, TICKET

    @Column(name = "entity_id")
    private Long entityId; // Reference to the entity ID

    @Column(name = "last_message_at")
    private java.time.LocalDateTime lastMessageAt;

    @Column(name = "unread_count")
    private Integer unreadCount = 0;

    @Column(name = "status")
    private String status;

    @Column(name = "is_archived")
    private Boolean archived = false;

    @Column(name = "is_blocked")
    private Boolean blocked = false;

    @Column(name = "last_read_timestamp")
    private String lastReadTimestamp;

    @Version
    private Long version;
}