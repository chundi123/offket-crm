package com.offket.notificationservice.dto;

import com.offket.notificationservice.model.NotificationChannel;
import com.offket.notificationservice.model.NotificationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationRequest {

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotNull(message = "Channel is required")
    private NotificationChannel channel;

    @NotNull(message = "Type is required")
    private NotificationType type;

    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String title;

    @NotBlank(message = "Message is required")
    private String message;

    @NotBlank(message = "Recipient is required")
    private String recipient; // email, phone number, or user ID

    private String referenceType; // LEAD, DEAL, TASK, TICKET, etc.

    private Long referenceId;

    private String metadata; // JSON string

    private Integer maxRetries;

    // For bulk notifications
    private List<Long> userIds; // Multiple user IDs

    // Template-based notification
    private String templateCode;

    private Map<String, String> templateVariables; // Variables for template replacement
}

