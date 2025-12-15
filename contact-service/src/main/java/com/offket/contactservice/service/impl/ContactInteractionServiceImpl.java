package com.offket.contactservice.service.impl;

import com.offket.contactservice.dto.ContactInteractionRequest;
import com.offket.contactservice.dto.ContactInteractionResponse;
import com.offket.contactservice.exception.ResourceNotFoundException;
import com.offket.contactservice.model.Contact;
import com.offket.contactservice.model.ContactInteraction;
import com.offket.contactservice.model.InteractionType;
import com.offket.contactservice.repository.ContactInteractionRepository;
import com.offket.contactservice.repository.ContactRepository;
import com.offket.contactservice.service.ContactInteractionMapper;
import com.offket.contactservice.service.ContactInteractionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ContactInteractionServiceImpl implements ContactInteractionService {

    private final ContactInteractionRepository interactionRepository;
    private final ContactRepository contactRepository;
    private final ContactInteractionMapper interactionMapper;

    @Override
    @Transactional
    public ContactInteractionResponse create(ContactInteractionRequest request) {
        Contact contact = contactRepository.findById(request.getContactId())
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found with id: " + request.getContactId()));

        ContactInteraction interaction = interactionMapper.toEntity(request, contact);
        ContactInteraction saved = interactionRepository.save(interaction);
        return interactionMapper.toResponse(saved);
    }

    @Override
    public ContactInteractionResponse getById(Long id) {
        ContactInteraction interaction = interactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Interaction not found with id: " + id));
        return interactionMapper.toResponse(interaction);
    }

    @Override
    public List<ContactInteractionResponse> getByContactId(Long contactId) {
        List<ContactInteraction> interactions = interactionRepository.findByContactIdOrderByInteractionDateDesc(contactId);
        return interactions.stream()
                .map(interactionMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public Page<ContactInteractionResponse> getByContactId(Long contactId, Pageable pageable) {
        Page<ContactInteraction> interactions = interactionRepository.findByContactId(contactId, pageable);
        return interactions.map(interactionMapper::toResponse);
    }

    @Override
    public List<ContactInteractionResponse> getByContactIdAndType(Long contactId, InteractionType type) {
        List<ContactInteraction> interactions = interactionRepository.findByContactIdAndInteractionType(contactId, type);
        return interactions.stream()
                .map(interactionMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ContactInteractionResponse> getRecentInteractions(Long contactId, int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        Page<ContactInteraction> interactions = interactionRepository.findRecentInteractions(contactId, pageable);
        return interactions.getContent().stream()
                .map(interactionMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ContactInteractionResponse> getByDateRange(Long contactId, Instant startDate, Instant endDate) {
        List<ContactInteraction> interactions = interactionRepository.findInteractionsByDateRange(contactId, startDate, endDate);
        return interactions.stream()
                .map(interactionMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ContactInteractionResponse> getByRelatedEntity(String entityType, Long entityId) {
        List<ContactInteraction> interactions = interactionRepository.findByRelatedEntity(entityType, entityId);
        return interactions.stream()
                .map(interactionMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        ContactInteraction interaction = interactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Interaction not found with id: " + id));
        interactionRepository.delete(interaction);
    }

    @Override
    public Instant getLastInteractionDate(Long contactId) {
        Instant lastDate = interactionRepository.findLastInteractionDate(contactId);
        return lastDate != null ? lastDate : null;
    }

    @Override
    public Long getInteractionCount(Long contactId) {
        Long count = interactionRepository.countByContactId(contactId);
        return count != null ? count : 0L;
    }
}

