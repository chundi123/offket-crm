package com.offket.contactservice.service;

import com.offket.contactservice.dto.ContactInteractionRequest;
import com.offket.contactservice.dto.ContactInteractionResponse;
import com.offket.contactservice.model.InteractionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;

public interface ContactInteractionService {

    ContactInteractionResponse create(ContactInteractionRequest request);

    ContactInteractionResponse getById(Long id);

    List<ContactInteractionResponse> getByContactId(Long contactId);

    Page<ContactInteractionResponse> getByContactId(Long contactId, Pageable pageable);

    List<ContactInteractionResponse> getByContactIdAndType(Long contactId, InteractionType type);

    List<ContactInteractionResponse> getRecentInteractions(Long contactId, int limit);

    List<ContactInteractionResponse> getByDateRange(Long contactId, Instant startDate, Instant endDate);

    List<ContactInteractionResponse> getByRelatedEntity(String entityType, Long entityId);

    void delete(Long id);

    Instant getLastInteractionDate(Long contactId);

    Long getInteractionCount(Long contactId);
}

