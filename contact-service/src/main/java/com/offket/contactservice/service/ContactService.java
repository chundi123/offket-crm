package com.offket.contactservice.service;

import com.offket.contactservice.dto.*;
import com.offket.contactservice.model.ContactStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ContactService {

    ContactResponse create(ContactRequest request);

    ContactResponse update(Long id, ContactUpdateRequest request);

    ContactResponse getById(Long id);

    Page<ContactResponse> list(ContactStatus status, Long ownerUserId, Long organizationId, 
                              Long teamId, String searchTerm, Pageable pageable);

    ContactDirectoryResponse getDirectory(ContactStatus status, Long ownerUserId, 
                                        Long organizationId, Long teamId, 
                                        String searchTerm, Pageable pageable);

    void delete(Long id);

    ContactResponse assignToUser(Long contactId, Long userId);

    // Lead & Deal mapping
    ContactResponse mapToLead(Long contactId, Long leadId);

    ContactResponse mapToDeal(Long contactId, Long dealId);

    ContactResponse updateLeadDealMapping(Long contactId, LeadDealMappingRequest request);

    List<ContactResponse> getContactsByLead(Long leadId);

    List<ContactResponse> getContactsByDeal(Long dealId);

    // Statistics
    Long getContactCount(ContactStatus status);

    Long getContactsWithLeadCount();

    Long getContactsWithDealCount();
}

