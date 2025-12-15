package com.offket.crm.dto.ticket;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TicketRequest {
    @NotBlank
    private String subject;
    
    private String description;
    
    // Status is optional - defaults to OPEN in service
    private String status;
    
    // Priority is optional - defaults to MEDIUM in service
    private String priority;
    
    private Long contactId;
    
    // Customer email - will be used to find contact if contactId is not provided
    private String customerEmail;
    
    private Long assignedToUserId;
    
    private Long dealId;
    
    private String dueDate;
    
    // Getters
    public String getSubject() {
        return subject;
    }
    
    public String getDescription() {
        return description;
    }
    
    public String getStatus() {
        return status;
    }
    
    public String getPriority() {
        return priority;
    }
    
    public Long getContactId() {
        return contactId;
    }
    
    public Long getAssignedToUserId() {
        return assignedToUserId;
    }
    
    public Long getDealId() {
        return dealId;
    }
    
    public String getDueDate() {
        return dueDate;
    }
}