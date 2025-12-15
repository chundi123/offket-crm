package com.offket.crm.dto.notification;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class NotificationRequest {
    @NotBlank
    private String title;
    
    @NotBlank
    private String message;
    
    @NotNull
    private String type;
    
    @NotNull
    private String status;
    
    @Positive
    private Long createdForId;
    
    private String referenceType;
    private Long referenceId;
}