package com.offket.crm.model;

/**
 * Message delivery status
 */
public enum MessageStatus {
    PENDING,        // Queued for sending
    PROCESSING,     // Currently being sent
    SENT,           // Successfully sent to provider
    DELIVERED,      // Delivered to recipient
    READ,           // Read by recipient (WhatsApp only)
    FAILED,         // Failed to send
    BOUNCED,        // Bounced back (Email)
    REJECTED,       // Rejected by provider
    CANCELLED       // Cancelled before sending
}

