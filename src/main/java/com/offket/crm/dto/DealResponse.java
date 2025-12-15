package com.offket.crm.dto;

import com.offket.crm.model.Deal;
import com.offket.crm.model.DealStage;
import com.offket.crm.model.Lead;
import com.offket.crm.model.User;
import com.offket.crm.model.Contact;

import java.time.LocalDateTime;

public class DealResponse {

    private Long id;
    private String title;
    private DealStage stage;
    private Double value;

    // Lead info
    private Long leadId;
    private String leadName;
    private String leadEmail;
    private String leadStatus;

    // Assigned user info
    private Long assignedUserId;
    private String assignedUserName;
    private String assignedUserEmail;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DealResponse from(Deal deal) {
        DealResponse d = new DealResponse();

        d.id = deal.getId();
        d.title = deal.getTitle();
        d.stage = deal.getStage();
        d.value = deal.getValue() != null ? deal.getValue().doubleValue() : null;
        d.createdAt = deal.getCreatedAt();
        d.updatedAt = deal.getUpdatedAt();

        Lead lead = deal.getLead();
        if (lead != null) {
            d.leadId = lead.getId();
            // Get contact info from the lead's contact
            Contact contact = lead.getContact();
            if (contact != null) {
                d.leadName = contact.getName();
                d.leadEmail = contact.getEmail();
            }
            d.leadStatus = lead.getStatus() != null ? lead.getStatus().name() : null;
        }

        User user = deal.getAssignedTo();
        if (user != null) {
            d.assignedUserId = user.getId();
            d.assignedUserName = user.getUsername(); // Using username instead of name
            d.assignedUserEmail = user.getEmail();
        }

        return d;
    }

    // getters & setters...

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public DealStage getStage() { return stage; }
    public void setStage(DealStage stage) { this.stage = stage; }

    public Double getValue() { return value; }
    public void setValue(Double value) { this.value = value; }

    public Long getLeadId() { return leadId; }
    public void setLeadId(Long leadId) { this.leadId = leadId; }

    public String getLeadName() { return leadName; }
    public void setLeadName(String leadName) { this.leadName = leadName; }

    public String getLeadEmail() { return leadEmail; }
    public void setLeadEmail(String leadEmail) { this.leadEmail = leadEmail; }

    public String getLeadStatus() { return leadStatus; }
    public void setLeadStatus(String leadStatus) { this.leadStatus = leadStatus; }

    public Long getAssignedUserId() { return assignedUserId; }
    public void setAssignedUserId(Long assignedUserId) { this.assignedUserId = assignedUserId; }

    public String getAssignedUserName() { return assignedUserName; }
    public void setAssignedUserName(String assignedUserName) { this.assignedUserName = assignedUserName; }

    public String getAssignedUserEmail() { return assignedUserEmail; }
    public void setAssignedUserEmail(String assignedUserEmail) { this.assignedUserEmail = assignedUserEmail; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}