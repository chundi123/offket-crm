package com.offket.crm.dto;

import com.offket.crm.model.Contact;
import com.offket.crm.model.Lead;
import com.offket.crm.model.User;

import java.time.LocalDateTime;

public class ContactResponse {

    private Long id;

    private String name;
    private String email;
    private String phone;
    private String company;
    private String jobTitle;
    private String address;
    private String notes;
    private String status;

    // Owner (User)
    private Long ownerId;
    private String ownerName;
    private String ownerEmail;
    private String ownerRole;

    // Lead
    private Long leadId;
    private String leadTitle;
    private String leadName;
    private String leadEmail;
    private String leadPhone;
    private String leadSource;
    private String leadStatus;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // ---- mapper ----
    public static ContactResponse from(Contact contact) {
        ContactResponse dto = new ContactResponse();
        dto.setId(contact.getId());
        dto.setName(contact.getName());
        dto.setEmail(contact.getEmail());
        dto.setPhone(contact.getPhone());
        dto.setCompany(contact.getCompany());
        dto.setJobTitle(contact.getJobTitle());
        dto.setAddress(contact.getAddress());
        dto.setNotes(contact.getNotes());
        dto.setStatus(contact.getStatus());

        dto.setCreatedAt(contact.getCreatedAt());
        dto.setUpdatedAt(contact.getUpdatedAt());

        User owner = contact.getOwner();
        if (owner != null) {
            dto.setOwnerId(owner.getId());
            dto.setOwnerName(owner.getName());
            dto.setOwnerEmail(owner.getEmail());
            dto.setOwnerRole(owner.getRole());
        }

        Lead lead = contact.getLead();
        if (lead != null) {
            dto.setLeadId(lead.getId());
            dto.setLeadTitle(lead.getTitle());
            if (lead.getSource() != null) {
                dto.setLeadSource(lead.getSource().name());
            }
            if (lead.getStatus() != null) {
                dto.setLeadStatus(lead.getStatus().name());
            }
            
            // Get contact info from the lead's contact
            Contact leadContact = lead.getContact();
            if (leadContact != null) {
                dto.setLeadName(leadContact.getName());
                dto.setLeadEmail(leadContact.getEmail());
                dto.setLeadPhone(leadContact.getPhone());
            }
        }

        return dto;
    }

    // getters/setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }

    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }

    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }

    public String getOwnerEmail() { return ownerEmail; }
    public void setOwnerEmail(String ownerEmail) { this.ownerEmail = ownerEmail; }

    public String getOwnerRole() { return ownerRole; }
    public void setOwnerRole(String ownerRole) { this.ownerRole = ownerRole; }

    public Long getLeadId() { return leadId; }
    public void setLeadId(Long leadId) { this.leadId = leadId; }

    public String getLeadTitle() { return leadTitle; }
    public void setLeadTitle(String leadTitle) { this.leadTitle = leadTitle; }

    public String getLeadName() { return leadName; }
    public void setLeadName(String leadName) { this.leadName = leadName; }

    public String getLeadEmail() { return leadEmail; }
    public void setLeadEmail(String leadEmail) { this.leadEmail = leadEmail; }

    public String getLeadPhone() { return leadPhone; }
    public void setLeadPhone(String leadPhone) { this.leadPhone = leadPhone; }

    public String getLeadSource() { return leadSource; }
    public void setLeadSource(String leadSource) { this.leadSource = leadSource; }

    public String getLeadStatus() { return leadStatus; }
    public void setLeadStatus(String leadStatus) { this.leadStatus = leadStatus; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
