package com.offket.contactservice.dto;

import com.offket.contactservice.model.ContactStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContactResponse {

    private Long id;
    private String name;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String mobile;
    private String address;
    private String city;
    private String state;
    private String postalCode;
    private String country;
    private String company;
    private String jobTitle;
    private String website;
    private String industry;
    private String notes;
    private ContactStatus status;
    private Long ownerUserId;
    private Long leadId;
    private Long dealId;
    private Long organizationId;
    private Long teamId;
    private Long createdBy;
    private Instant createdAt;
    private Instant updatedAt;
    
    // Additional computed fields
    private Long interactionCount;
    private Instant lastInteractionDate;
}

