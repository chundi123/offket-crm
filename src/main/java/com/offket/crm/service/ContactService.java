package com.offket.crm.service;

import com.offket.crm.dto.PageResponse;
import com.offket.crm.dto.contact.ContactRequest;
import com.offket.crm.dto.contact.ContactResponse;
import com.offket.crm.model.Contact;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ContactService {
    PageResponse<ContactResponse> listContacts(Pageable pageable);
    ContactResponse getContact(Long id);
    ContactResponse createContact(ContactRequest contactRequest);
    ContactResponse updateContact(Long id, ContactRequest contactRequest);
    void deleteContact(Long id);
    ContactResponse assignContactToUser(Long contactId, Long userId);
    Contact getContactById(Long id);
    
    // Lead & Deal mapping
    List<Contact> getContactsWithLead(Long leadId);
    List<Contact> getContactsWithDeal(Long dealId);
    
    // Activity timeline tracking
    List<Object> getActivityTimeline(Long contactId);
}