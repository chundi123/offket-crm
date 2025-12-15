package com.offket.crm.dto;

import com.offket.crm.model.*;

import java.time.LocalDateTime;

public class TicketResponse {

    private Long id;
    private String subject;
    private String description;
    private String status;
    private String priority;

    private LocalDateTime dueDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime closedAt;

    // createdBy
    private Long createdById;
    private String createdByName;
    private String createdByEmail;
    private String createdByRole;

    // assignedTo
    private Long assignedToId;
    private String assignedToName;
    private String assignedToEmail;
    private String assignedToRole;

    // contact
    private Long contactId;
    private String contactName;
    private String contactEmail;
    private String contactPhone;

    // deal
    private Long dealId;
    private String dealTitle;
    private String dealStage;

    public static TicketResponse from(Ticket ticket) {
        TicketResponse dto = new TicketResponse();

        dto.setId(ticket.getId());
        dto.setSubject(ticket.getSubject());
        dto.setDescription(ticket.getDescription());
        dto.setStatus(ticket.getStatus() != null ? ticket.getStatus().name() : null);
        dto.setPriority(ticket.getPriority() != null ? ticket.getPriority().name() : null);

        dto.setDueDate(ticket.getDueDate());
        dto.setCreatedAt(ticket.getCreatedAt());
        dto.setUpdatedAt(ticket.getUpdatedAt());
        dto.setClosedAt(ticket.getClosedAt());

        Long createdById = ticket.getCreatedBy();
        if (createdById != null) {
            dto.setCreatedById(createdById);
            // We could load the user from the repository to get more info,
            // but for now we'll just set the ID
        }

        User assigned = ticket.getAssignedTo();
        if (assigned != null) {
            dto.setAssignedToId(assigned.getId());
            dto.setAssignedToName(assigned.getUsername());
            dto.setAssignedToEmail(assigned.getEmail());
            // Skip role as User doesn't have a direct role property
        }

        Contact contact = ticket.getContact();
        if (contact != null) {
            dto.setContactId(contact.getId());
            dto.setContactName(contact.getName());
            dto.setContactEmail(contact.getEmail());
            dto.setContactPhone(contact.getPhone());
        }

        Deal deal = ticket.getDeal();
        if (deal != null) {
            dto.setDealId(deal.getId());
            dto.setDealTitle(deal.getTitle());
            dto.setDealStage(deal.getStage() != null ? deal.getStage().name() : null);
        }

        return dto;
    }

    // getters & setters (shortened pattern)

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public LocalDateTime getDueDate() { return dueDate; }
    public void setDueDate(LocalDateTime dueDate) { this.dueDate = dueDate; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public LocalDateTime getClosedAt() { return closedAt; }
    public void setClosedAt(LocalDateTime closedAt) { this.closedAt = closedAt; }

    public Long getCreatedById() { return createdById; }
    public void setCreatedById(Long createdById) { this.createdById = createdById; }

    public String getCreatedByName() { return createdByName; }
    public void setCreatedByName(String createdByName) { this.createdByName = createdByName; }

    public String getCreatedByEmail() { return createdByEmail; }
    public void setCreatedByEmail(String createdByEmail) { this.createdByEmail = createdByEmail; }

    public String getCreatedByRole() { return createdByRole; }
    public void setCreatedByRole(String createdByRole) { this.createdByRole = createdByRole; }

    public Long getAssignedToId() { return assignedToId; }
    public void setAssignedToId(Long assignedToId) { this.assignedToId = assignedToId; }

    public String getAssignedToName() { return assignedToName; }
    public void setAssignedToName(String assignedToName) { this.assignedToName = assignedToName; }

    public String getAssignedToEmail() { return assignedToEmail; }
    public void setAssignedToEmail(String assignedToEmail) { this.assignedToEmail = assignedToEmail; }

    public String getAssignedToRole() { return assignedToRole; }
    public void setAssignedToRole(String assignedToRole) { this.assignedToRole = assignedToRole; }

    public Long getContactId() { return contactId; }
    public void setContactId(Long contactId) { this.contactId = contactId; }

    public String getContactName() { return contactName; }
    public void setContactName(String contactName) { this.contactName = contactName; }

    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }

    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }

    public Long getDealId() { return dealId; }
    public void setDealId(Long dealId) { this.dealId = dealId; }

    public String getDealTitle() { return dealTitle; }
    public void setDealTitle(String dealTitle) { this.dealTitle = dealTitle; }

    public String getDealStage() { return dealStage; }
    public void setDealStage(String dealStage) { this.dealStage = dealStage; }
}
