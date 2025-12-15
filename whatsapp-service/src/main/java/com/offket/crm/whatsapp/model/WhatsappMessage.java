package com.offket.crm.whatsapp.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "whatsapp_messages",
       indexes = {
           @Index(name = "idx_chat_session", columnList = "chat_session_id"),
           @Index(name = "idx_message_id", columnList = "message_id"),
           @Index(name = "idx_from_me", columnList = "from_me"),
           @Index(name = "idx_status", columnList = "status"),
           @Index(name = "idx_message_type", columnList = "message_type"),
           @Index(name = "idx_category", columnList = "category"),
           @Index(name = "idx_timestamp", columnList = "timestamp")
       })
@Getter
@Setter
public class WhatsappMessage extends BaseEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "chat_session_id", nullable = false)
    private Long chatSessionId;
    
    @Column(name = "message_id", unique = true)
    private String messageId;
    
    @Column(name = "from_phone_number", nullable = false)
    private String fromPhoneNumber;
    
    @Column(name = "to_phone_number", nullable = false)
    private String toPhoneNumber;
    
    @Column(name = "from_me", nullable = false)
    private Boolean fromMe;
    
    @Column(name = "message_type", nullable = false)
    private String messageType;
    
    @Column(name = "content", columnDefinition = "TEXT")
    private String content;
    
    @Column(name = "media_url")
    private String mediaUrl;
    
    @Column(name = "media_id")
    private String mediaId;
    
    @Column(name = "caption")
    private String caption;
    
    @Column(name = "status", nullable = false)
    private String status;
    
    @Column(name = "timestamp", nullable = false)
    private String timestamp;
    
    @Column(name = "retry_count")
    private Integer retryCount = 0;
    
    @Column(name = "template_name")
    private String templateName;
    
    @Column(name = "template_language")
    private String templateLanguage;
    
    @Column(name = "template_params", columnDefinition = "JSON")
    private String templateParams;
    
    // AI-enhanced fields
    @Column(name = "category")
    private String category;
    
    @Column(name = "sentiment")
    private String sentiment;
    
    @Column(name = "lead_score")
    private Double leadScore;
    
    @Column(name = "summary", columnDefinition = "TEXT")
    private String summary;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = "pending";
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}