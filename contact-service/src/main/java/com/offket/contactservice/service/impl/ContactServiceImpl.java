package com.offket.contactservice.service.impl;

import com.offket.contactservice.dto.*;
import com.offket.contactservice.exception.BadRequestException;
import com.offket.contactservice.exception.ResourceNotFoundException;
import com.offket.contactservice.model.Contact;
import com.offket.contactservice.model.ContactStatus;
import com.offket.contactservice.repository.ContactRepository;
import com.offket.contactservice.service.ContactInteractionService;
import com.offket.contactservice.service.ContactMapper;
import com.offket.contactservice.service.ContactService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ContactServiceImpl implements ContactService {

    private final ContactRepository contactRepository;
    private final ContactMapper contactMapper;
    private final ContactInteractionService interactionService;

    @Override
    @Transactional
    public ContactResponse create(ContactRequest request) {
        // Check for duplicate email
        if (request.getEmail() != null && contactRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new BadRequestException("Contact with email " + request.getEmail() + " already exists");
        }

        Contact contact = contactMapper.toEntity(request);
        Contact saved = contactRepository.save(contact);
        return enrichWithInteractionData(contactMapper.toResponse(saved));
    }

    @Override
    @Transactional
    public ContactResponse update(Long id, ContactUpdateRequest request) {
        Contact contact = contactRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found with id: " + id));

        // Check for duplicate email if email is being updated
        if (request.getEmail() != null && !request.getEmail().equals(contact.getEmail())) {
            if (contactRepository.findByEmail(request.getEmail()).isPresent()) {
                throw new BadRequestException("Contact with email " + request.getEmail() + " already exists");
            }
        }

        contactMapper.updateEntity(contact, request);
        Contact saved = contactRepository.save(contact);
        return enrichWithInteractionData(contactMapper.toResponse(saved));
    }

    @Override
    public ContactResponse getById(Long id) {
        Contact contact = contactRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found with id: " + id));
        return enrichWithInteractionData(contactMapper.toResponse(contact));
    }

    @Override
    public Page<ContactResponse> list(ContactStatus status, Long ownerUserId, Long organizationId,
                                     Long teamId, String searchTerm, Pageable pageable) {
        Page<Contact> contacts = contactRepository.searchContacts(
                status, ownerUserId, organizationId, teamId, searchTerm, pageable);
        return contacts.map(contact -> enrichWithInteractionData(contactMapper.toResponse(contact)));
    }

    @Override
    public ContactDirectoryResponse getDirectory(ContactStatus status, Long ownerUserId,
                                                Long organizationId, Long teamId,
                                                String searchTerm, Pageable pageable) {
        Page<Contact> contacts = contactRepository.searchContacts(
                status, ownerUserId, organizationId, teamId, searchTerm, pageable);

        List<ContactResponse> contactResponses = contacts.getContent().stream()
                .map(contact -> enrichWithInteractionData(contactMapper.toResponse(contact)))
                .collect(Collectors.toList());

        return ContactDirectoryResponse.builder()
                .contacts(contactResponses)
                .totalCount(contacts.getTotalElements())
                .pageNumber(contacts.getNumber())
                .pageSize(contacts.getSize())
                .totalPages(contacts.getTotalPages())
                .activeCount(contactRepository.countByStatus(ContactStatus.ACTIVE))
                .inactiveCount(contactRepository.countByStatus(ContactStatus.INACTIVE))
                .archivedCount(contactRepository.countByStatus(ContactStatus.ARCHIVED))
                .withLeadCount(contactRepository.countWithLead())
                .withDealCount(contactRepository.countWithDeal())
                .build();
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Contact contact = contactRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found with id: " + id));
        contactRepository.delete(contact);
    }

    @Override
    @Transactional
    public ContactResponse assignToUser(Long contactId, Long userId) {
        Contact contact = contactRepository.findById(contactId)
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found with id: " + contactId));
        contact.setOwnerUserId(userId);
        Contact saved = contactRepository.save(contact);
        return enrichWithInteractionData(contactMapper.toResponse(saved));
    }

    @Override
    @Transactional
    public ContactResponse mapToLead(Long contactId, Long leadId) {
        Contact contact = contactRepository.findById(contactId)
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found with id: " + contactId));
        contact.setLeadId(leadId);
        Contact saved = contactRepository.save(contact);
        return enrichWithInteractionData(contactMapper.toResponse(saved));
    }

    @Override
    @Transactional
    public ContactResponse mapToDeal(Long contactId, Long dealId) {
        Contact contact = contactRepository.findById(contactId)
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found with id: " + contactId));
        contact.setDealId(dealId);
        Contact saved = contactRepository.save(contact);
        return enrichWithInteractionData(contactMapper.toResponse(saved));
    }

    @Override
    @Transactional
    public ContactResponse updateLeadDealMapping(Long contactId, LeadDealMappingRequest request) {
        Contact contact = contactRepository.findById(contactId)
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found with id: " + contactId));
        
        if (request.getLeadId() != null) {
            contact.setLeadId(request.getLeadId());
        }
        if (request.getDealId() != null) {
            contact.setDealId(request.getDealId());
        }
        
        Contact saved = contactRepository.save(contact);
        return enrichWithInteractionData(contactMapper.toResponse(saved));
    }

    @Override
    public List<ContactResponse> getContactsByLead(Long leadId) {
        List<Contact> contacts = contactRepository.findByLeadId(leadId);
        return contacts.stream()
                .map(contact -> enrichWithInteractionData(contactMapper.toResponse(contact)))
                .collect(Collectors.toList());
    }

    @Override
    public List<ContactResponse> getContactsByDeal(Long dealId) {
        List<Contact> contacts = contactRepository.findByDealId(dealId);
        return contacts.stream()
                .map(contact -> enrichWithInteractionData(contactMapper.toResponse(contact)))
                .collect(Collectors.toList());
    }

    @Override
    public Long getContactCount(ContactStatus status) {
        return contactRepository.countByStatus(status);
    }

    @Override
    public Long getContactsWithLeadCount() {
        return contactRepository.countWithLead();
    }

    @Override
    public Long getContactsWithDealCount() {
        return contactRepository.countWithDeal();
    }

    private ContactResponse enrichWithInteractionData(ContactResponse response) {
        Long interactionCount = interactionService.getInteractionCount(response.getId());
        Instant lastInteractionDate = interactionService.getLastInteractionDate(response.getId());
        
        response.setInteractionCount(interactionCount);
        response.setLastInteractionDate(lastInteractionDate);
        return response;
    }
}

