package com.offket.crm.dto.contact;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import com.offket.crm.dto.user.UserSummaryDto;
import com.offket.crm.dto.deal.DealResponse;
import com.offket.crm.dto.lead.LeadResponse;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContactResponse {
    private Long id;
    private String name;
    private String email;
    private String phone;
    private String address;
    private String notes;
    private String status;
    private String company;
    private String jobTitle;
    private UserSummaryDto owner;
    private LeadResponse lead;
    private DealResponse deal;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public static ContactResponse from(com.offket.crm.model.Contact contact) {
        ContactResponse response = new ContactResponse();
        response.setId(contact.getId());
        response.setName(contact.getName());
        response.setEmail(contact.getEmail());
        response.setPhone(contact.getPhone());
        response.setAddress(contact.getAddress());
        response.setNotes(contact.getNotes());
        response.setStatus(contact.getStatus());
        response.setCompany(contact.getCompany());
        response.setJobTitle(contact.getJobTitle());
        response.setCreatedAt(contact.getCreatedAt());
        response.setUpdatedAt(contact.getUpdatedAt());
        
        if (contact.getOwner() != null) {
            UserSummaryDto owner = new UserSummaryDto();
            owner.setId(contact.getOwner().getId());
            owner.setUsername(contact.getOwner().getUsername());
            owner.setEmail(contact.getOwner().getEmail());
            owner.setActive(contact.getOwner().isActive());
            response.setOwner(owner);
        }
        
        if (contact.getLead() != null) {
            LeadResponse lead = new LeadResponse();
            lead.setId(contact.getLead().getId());
            lead.setTitle(contact.getLead().getTitle());
            response.setLead(lead);
        }
        
        if (contact.getDeal() != null) {
            DealResponse deal = new DealResponse();
            deal.setId(contact.getDeal().getId());
            deal.setTitle(contact.getDeal().getTitle());
            response.setDeal(deal);
        }
        
        return response;
    }
}