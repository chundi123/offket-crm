package com.offket.contactservice.service;

import com.offket.contactservice.dto.ContactRequest;
import com.offket.contactservice.dto.ContactResponse;
import com.offket.contactservice.dto.ContactUpdateRequest;
import com.offket.contactservice.model.Contact;
import com.offket.contactservice.model.ContactStatus;
import org.springframework.stereotype.Component;

@Component
public class ContactMapper {

    public Contact toEntity(ContactRequest request) {
        return Contact.builder()
                .name(request.getName())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .mobile(request.getMobile())
                .address(request.getAddress())
                .city(request.getCity())
                .state(request.getState())
                .postalCode(request.getPostalCode())
                .country(request.getCountry())
                .company(request.getCompany())
                .jobTitle(request.getJobTitle())
                .website(request.getWebsite())
                .industry(request.getIndustry())
                .notes(request.getNotes())
                .status(request.getStatus() != null ? request.getStatus() : ContactStatus.ACTIVE)
                .ownerUserId(request.getOwnerUserId())
                .leadId(request.getLeadId())
                .dealId(request.getDealId())
                .organizationId(request.getOrganizationId())
                .teamId(request.getTeamId())
                .build();
    }

    public ContactResponse toResponse(Contact contact) {
        return ContactResponse.builder()
                .id(contact.getId())
                .name(contact.getName())
                .firstName(contact.getFirstName())
                .lastName(contact.getLastName())
                .email(contact.getEmail())
                .phone(contact.getPhone())
                .mobile(contact.getMobile())
                .address(contact.getAddress())
                .city(contact.getCity())
                .state(contact.getState())
                .postalCode(contact.getPostalCode())
                .country(contact.getCountry())
                .company(contact.getCompany())
                .jobTitle(contact.getJobTitle())
                .website(contact.getWebsite())
                .industry(contact.getIndustry())
                .notes(contact.getNotes())
                .status(contact.getStatus())
                .ownerUserId(contact.getOwnerUserId())
                .leadId(contact.getLeadId())
                .dealId(contact.getDealId())
                .organizationId(contact.getOrganizationId())
                .teamId(contact.getTeamId())
                .createdBy(contact.getCreatedBy())
                .createdAt(contact.getCreatedAt())
                .updatedAt(contact.getUpdatedAt())
                .build();
    }

    public void updateEntity(Contact contact, ContactUpdateRequest request) {
        if (request.getName() != null) contact.setName(request.getName());
        if (request.getFirstName() != null) contact.setFirstName(request.getFirstName());
        if (request.getLastName() != null) contact.setLastName(request.getLastName());
        if (request.getEmail() != null) contact.setEmail(request.getEmail());
        if (request.getPhone() != null) contact.setPhone(request.getPhone());
        if (request.getMobile() != null) contact.setMobile(request.getMobile());
        if (request.getAddress() != null) contact.setAddress(request.getAddress());
        if (request.getCity() != null) contact.setCity(request.getCity());
        if (request.getState() != null) contact.setState(request.getState());
        if (request.getPostalCode() != null) contact.setPostalCode(request.getPostalCode());
        if (request.getCountry() != null) contact.setCountry(request.getCountry());
        if (request.getCompany() != null) contact.setCompany(request.getCompany());
        if (request.getJobTitle() != null) contact.setJobTitle(request.getJobTitle());
        if (request.getWebsite() != null) contact.setWebsite(request.getWebsite());
        if (request.getIndustry() != null) contact.setIndustry(request.getIndustry());
        if (request.getNotes() != null) contact.setNotes(request.getNotes());
        if (request.getStatus() != null) contact.setStatus(request.getStatus());
        if (request.getOwnerUserId() != null) contact.setOwnerUserId(request.getOwnerUserId());
        if (request.getOrganizationId() != null) contact.setOrganizationId(request.getOrganizationId());
        if (request.getTeamId() != null) contact.setTeamId(request.getTeamId());
    }
}

