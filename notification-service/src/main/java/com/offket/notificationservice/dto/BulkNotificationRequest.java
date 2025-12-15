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
public class BulkNotificationRequest {

    @NotNull(message = "User IDs are required")
    @Size(min = 1, message = "At least one user ID is required")
    private List<Long> userIds;

    @NotNull(message = "Channel is required")
    private NotificationChannel channel;

    @NotNull(message = "Type is required")
    private NotificationType type;

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Message is required")
    private String message;

    private String referenceType;

    private Long referenceId;

    private String templateCode;

    private Map<String, String> templateVariables;
}

