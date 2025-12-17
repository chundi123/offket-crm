package com.offket.crm.serviceimpl;

import com.offket.crm.dto.PageResponse;
import com.offket.crm.dto.contact.ContactRequest;
import com.offket.crm.dto.contact.ContactResponse;
import com.offket.crm.model.Contact;
import com.offket.crm.model.User;
import com.offket.crm.repository.ContactRepository;
import com.offket.crm.repository.UserRepository;
import com.offket.crm.service.ContactService;
import com.offket.crm.service.SecurityService;
import com.offket.crm.service.AuditLogService;
import com.offket.crm.util.AuditLogHelper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

import com.offket.crm.exception.ResourceNotFoundException;

@Service
public class ContactServiceImpl implements ContactService {

    private final ContactRepository contactRepository;
    private final UserRepository userRepository;
    private final SecurityService securityService;
    private final AuditLogService auditLogService;

    public ContactServiceImpl(ContactRepository contactRepository, 
                             UserRepository userRepository,
                             SecurityService securityService,
                             AuditLogService auditLogService) {
        this.contactRepository = contactRepository;
        this.userRepository = userRepository;
        this.securityService = securityService;
        this.auditLogService = auditLogService;
    }

    @Override
    public PageResponse<ContactResponse> listContacts(Pageable pageable) {
        User currentUser = securityService.getCurrentUser();
        Page<Contact> contacts;
        
        if (securityService.isAdmin(currentUser)) {
            // Admin can see all contacts in their admin context
            java.util.List<Long> adminContextUserIds = securityService.getAdminContextUserIds();
            if (adminContextUserIds.isEmpty()) {
                // SUPER_ADMIN - can see all contacts
                contacts = contactRepository.findAll(pageable);
            } else {
                // Regular ADMIN - see only contacts from their admin context
                contacts = contactRepository.findByAdminContextUserIds(adminContextUserIds, pageable);
            }
        } else {
            // Users can see their own contacts
            contacts = contactRepository.findByOwnerId(currentUser.getId(), pageable);
        }

        return new PageResponse<ContactResponse>(
            contacts.getContent().stream().map(ContactResponse::from).collect(java.util.stream.Collectors.toList()),
            contacts.getNumber(),
            contacts.getSize(),
            contacts.getTotalElements(),
            contacts.getTotalPages()
        );
    }

    @Override
    public ContactResponse getContact(Long id) {
        Contact contact = getContactById(id);

        // Check ownership or admin context
        User currentUser = securityService.getCurrentUser();
        if (securityService.isAdmin(currentUser)) {
            // Admin can access contacts in their admin context
            Long adminContextId = securityService.getAdminContextId(currentUser);
            if (adminContextId != null && contact.getOwner() != null) {
                Long contactOwnerAdminId = securityService.getAdminContextId(contact.getOwner());
                if (!adminContextId.equals(contactOwnerAdminId)) {
                    throw new AccessDeniedException("You don't have permission to access this contact");
                }
            }
        } else if (contact.getOwner() == null || !contact.getOwner().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You don't have permission to access this contact");
        }

        return ContactResponse.from(contact);
    }

    @Override
    public ContactResponse createContact(ContactRequest contactRequest) {
        User currentUser = securityService.getCurrentUser();

        // Check if contact with this email already exists
        if (contactRequest.getEmail() != null && !contactRequest.getEmail().trim().isEmpty()) {
            java.util.Optional<Contact> existingContact = contactRepository.findByEmail(contactRequest.getEmail());
            if (existingContact.isPresent()) {
                throw new org.springframework.dao.DataIntegrityViolationException(
                    "Contact with email " + contactRequest.getEmail() + " already exists"
                );
            }
        }

        Contact contact = new Contact();
        contact.setName(contactRequest.getName());
        contact.setEmail(contactRequest.getEmail());
        contact.setPhone(contactRequest.getPhone());
        contact.setAddress(contactRequest.getAddress());
        contact.setCompany(contactRequest.getCompany());
        contact.setJobTitle(contactRequest.getJobTitle());
        contact.setStatus("ACTIVE");
        contact.setOwner(currentUser);
        
        // Set lead if provided
        if (contactRequest.getLeadId() != null) {
            // In a full implementation, we would fetch and set the lead
            // For now, we'll just acknowledge that this would be implemented
        }
        
        // Set deal if provided
        if (contactRequest.getDealId() != null) {
            // In a full implementation, we would fetch and set the deal
            // For now, we'll just acknowledge that this would be implemented
        }

        Contact saved = contactRepository.save(contact);
        return ContactResponse.from(saved);
    }

    @Override
    public ContactResponse updateContact(Long id, ContactRequest contactRequest) {
        Contact existing = getContactById(id);

        // Check ownership or admin context
        User currentUser = securityService.getCurrentUser();
        if (securityService.isAdmin(currentUser)) {
            // Admin can update contacts in their admin context
            Long adminContextId = securityService.getAdminContextId(currentUser);
            if (adminContextId != null && existing.getOwner() != null) {
                Long contactOwnerAdminId = securityService.getAdminContextId(existing.getOwner());
                if (!adminContextId.equals(contactOwnerAdminId)) {
                    throw new AccessDeniedException("You don't have permission to update this contact");
                }
            }
        } else if (existing.getOwner() == null || !existing.getOwner().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You don't have permission to update this contact");
        }

        // Store old contact state for audit logging
        Contact oldContact = new Contact();
        oldContact.setId(existing.getId());
        oldContact.setName(existing.getName());
        oldContact.setEmail(existing.getEmail());
        oldContact.setPhone(existing.getPhone());
        oldContact.setAddress(existing.getAddress());
        oldContact.setCompany(existing.getCompany());
        oldContact.setJobTitle(existing.getJobTitle());

        existing.setName(contactRequest.getName());
        existing.setEmail(contactRequest.getEmail());
        existing.setPhone(contactRequest.getPhone());
        existing.setAddress(contactRequest.getAddress());
        existing.setCompany(contactRequest.getCompany());
        existing.setJobTitle(contactRequest.getJobTitle());
        
        // Update lead if provided
        if (contactRequest.getLeadId() != null) {
            // In a full implementation, we would fetch and set the lead
            // For now, we'll just acknowledge that this would be implemented
        }
        
        // Update deal if provided
        if (contactRequest.getDealId() != null) {
            // In a full implementation, we would fetch and set the deal
            // For now, we'll just acknowledge that this would be implemented
        }

        Contact saved = contactRepository.save(existing);
        
        // Log audit trail
        AuditLogHelper.logUpdate("CONTACT", saved.getId(), oldContact, saved, auditLogService, securityService);
        
        return ContactResponse.from(saved);
    }

    @Override
    public void deleteContact(Long id) {
        Contact contact = getContactById(id);

        // Only admin can delete contacts
        User currentUser = securityService.getCurrentUser();
        if (!securityService.isAdmin(currentUser)) {
            throw new AccessDeniedException("Only admin users can delete contacts");
        }

        // Log audit trail before deletion
        AuditLogHelper.logDelete("CONTACT", id, contact, auditLogService, securityService);

        contactRepository.deleteById(id);
    }

    @Override
    public ContactResponse assignContactToUser(Long contactId, Long userId) {
        Contact contact = getContactById(contactId);

        // Only admin can assign contacts
        User currentUser = securityService.getCurrentUser();
        if (!securityService.isAdmin(currentUser)) {
            throw new AccessDeniedException("Only admin users can assign contacts");
        }

        User newOwner = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        
        // Verify new owner is in admin's context
        Long adminContextId = securityService.getAdminContextId(currentUser);
        if (adminContextId != null) {
            Long newOwnerAdminId = securityService.getAdminContextId(newOwner);
            if (!adminContextId.equals(newOwnerAdminId)) {
                throw new AccessDeniedException("Cannot assign contact to user outside your admin context");
            }
        }

        contact.setOwner(newOwner);
        Contact saved = contactRepository.save(contact);
        return ContactResponse.from(saved);
    }

    // Lead & Deal mapping
    @Override
    public List<Contact> getContactsWithLead(Long leadId) {
        return contactRepository.findByLeadId(leadId);
    }

    @Override
    public List<Contact> getContactsWithDeal(Long dealId) {
        return contactRepository.findByDealId(dealId);
    }

    @Override
    public Contact getContactById(Long id) {
        return contactRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found with id: " + id));
    }

    // Activity timeline tracking
    @Override
    public List<Object> getActivityTimeline(Long contactId) {
        // This would involve querying multiple entities (emails, calls, meetings, etc.) related to the contact
        // For now, returning empty list as this would require integrating with activity tracking entities
        return new ArrayList<>();
    }
}
