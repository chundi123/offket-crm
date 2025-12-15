package com.offket.leadservice.service;

import com.offket.leadservice.dto.LeadRequest;
import com.offket.leadservice.dto.LeadResponse;
import com.offket.leadservice.dto.LeadUpdateRequest;
import com.offket.leadservice.model.Lead;
import com.offket.leadservice.model.LeadSource;
import com.offket.leadservice.model.LeadStatus;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class LeadMapper {

    public Lead toEntity(LeadRequest request, LeadSource source, LeadStatus status) {
        return Lead.builder()
                .title(request.getTitle())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .company(request.getCompany())
                .valueAmount(Optional.ofNullable(request.getValueAmount()).orElse(LeadDefaults.DEFAULT_VALUE))
                .probability(Optional.ofNullable(request.getProbability()).orElse(LeadDefaults.DEFAULT_PROBABILITY))
                .source(source)
                .status(status)
                .ownerUserId(request.getOwnerUserId())
                .country(request.getCountry())
                .city(request.getCity())
                .timezone(request.getTimezone())
                .socialPlatform(request.getSocialPlatform())
                .socialHandle(request.getSocialHandle())
                .build();
    }

    public void updateEntity(Lead lead, LeadUpdateRequest request, LeadSource source, LeadStatus status) {
        lead.setTitle(request.getTitle());
        lead.setFirstName(request.getFirstName());
        lead.setLastName(request.getLastName());
        lead.setEmail(request.getEmail());
        lead.setPhone(request.getPhone());
        lead.setCompany(request.getCompany());
        lead.setValueAmount(Optional.ofNullable(request.getValueAmount()).orElse(LeadDefaults.DEFAULT_VALUE));
        lead.setProbability(Optional.ofNullable(request.getProbability()).orElse(LeadDefaults.DEFAULT_PROBABILITY));
        lead.setSource(source);
        lead.setStatus(status);
        lead.setOwnerUserId(request.getOwnerUserId());
        lead.setCountry(request.getCountry());
        lead.setCity(request.getCity());
        lead.setTimezone(request.getTimezone());
        lead.setSocialPlatform(request.getSocialPlatform());
        lead.setSocialHandle(request.getSocialHandle());
    }

    public LeadResponse toResponse(Lead lead) {
        return LeadResponse.builder()
                .id(lead.getId())
                .title(lead.getTitle())
                .firstName(lead.getFirstName())
                .lastName(lead.getLastName())
                .email(lead.getEmail())
                .phone(lead.getPhone())
                .company(lead.getCompany())
                .valueAmount(lead.getValueAmount())
                .probability(lead.getProbability())
                .sourceId(lead.getSource() != null ? lead.getSource().getId() : null)
                .sourceName(lead.getSource() != null ? lead.getSource().getName() : null)
                .statusId(lead.getStatus() != null ? lead.getStatus().getId() : null)
                .statusName(lead.getStatus() != null ? lead.getStatus().getName() : null)
                .ownerUserId(lead.getOwnerUserId())
                .score(lead.getScore())
                .scoreReason(lead.getScoreReason())
                .country(lead.getCountry())
                .city(lead.getCity())
                .timezone(lead.getTimezone())
                .socialPlatform(lead.getSocialPlatform())
                .socialHandle(lead.getSocialHandle())
                .createdAt(lead.getCreatedAt())
                .updatedAt(lead.getUpdatedAt())
                .build();
    }
}

