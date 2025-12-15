package com.offket.crm.controller;

import com.offket.crm.dto.PageResponse;
import com.offket.crm.dto.contact.ContactRequest;
import com.offket.crm.dto.contact.ContactResponse;
import com.offket.crm.service.ContactService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/contacts")
@PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_SALE', 'ROLE_SALES', 'ROLE_SUPPORT', 'ROLE_SUPER_ADMIN')")
public class ContactController {

    @Autowired
    private ContactService contactService;

    // CREATE
    @PostMapping
    public ResponseEntity<ContactResponse> createContact(@Valid @RequestBody ContactRequest request) {
        ContactResponse response = contactService.createContact(request);
        return ResponseEntity.status(201).body(response);
    }

    // GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<ContactResponse> getContactById(@PathVariable Long id) {
        ContactResponse response = contactService.getContact(id);
        return ResponseEntity.ok(response);
    }

    // GET ALL WITH PAGINATION
    @GetMapping
    public ResponseEntity<PageResponse<ContactResponse>> getAllContacts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortDir) {
        
        Pageable pageable;
        if (sortBy != null && !sortBy.isEmpty()) {
            Sort sort = (sortDir != null && sortDir.equalsIgnoreCase("ASC")) 
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
            pageable = PageRequest.of(page, size, sort);
        } else {
            pageable = PageRequest.of(page, size);
        }
        
        PageResponse<ContactResponse> response = contactService.listContacts(pageable);
        return ResponseEntity.ok(response);
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<ContactResponse> updateContact(
            @PathVariable Long id,
            @Valid @RequestBody ContactRequest request) {
        ContactResponse response = contactService.updateContact(id, request);
        return ResponseEntity.ok(response);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteContact(@PathVariable Long id) {
        contactService.deleteContact(id);
        return ResponseEntity.noContent().build();
    }

    // ASSIGN CONTACT TO USER
    @PutMapping("/{contactId}/assign/{userId}")
    public ResponseEntity<ContactResponse> assignContact(
            @PathVariable Long contactId,
            @PathVariable Long userId) {
        ContactResponse response = contactService.assignContactToUser(contactId, userId);
        return ResponseEntity.ok(response);
    }
}