package com.offket.crm.dto.contact;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import lombok.Data;

@Data
public class ContactRequest {
    @NotBlank
    private String name;
    
    @Email
    private String email;
    
    private String phone;
    private String address;
    private String notes;
    private String status;
    private String company;
    private String jobTitle;
    private Long leadId;
    private Long dealId;
}