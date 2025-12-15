package com.offket.crm.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;

public class TicketRequest {

    @NotBlank
    private String subject;

    private String description;

    // "LOW", "MEDIUM", "HIGH", "URGENT" (optional; default MEDIUM)
    private String priority;

    // "OPEN", "IN_PROGRESS", "ON_HOLD", "RESOLVED", "CLOSED" (for update; support/admin only)
    private String status;

    private Long contactId;
    private Long dealId;

    // only ADMIN/SUPPORT can use this on create/update
    private Long assignedToUserId;

    private LocalDateTime dueDate;

    // getters & setters

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Long getContactId() { return contactId; }
    public void setContactId(Long contactId) { this.contactId = contactId; }

    public Long getDealId() { return dealId; }
    public void setDealId(Long dealId) { this.dealId = dealId; }

    public Long getAssignedToUserId() { return assignedToUserId; }
    public void setAssignedToUserId(Long assignedToUserId) { this.assignedToUserId = assignedToUserId; }

    public LocalDateTime getDueDate() { return dueDate; }
    public void setDueDate(LocalDateTime dueDate) { this.dueDate = dueDate; }
}
