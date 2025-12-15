package com.offket.leadservice.service.impl;

import com.offket.leadservice.dto.LeadRequest;
import com.offket.leadservice.dto.LeadResponse;
import com.offket.leadservice.dto.LeadUpdateRequest;
import com.offket.leadservice.exception.ResourceNotFoundException;
import com.offket.leadservice.model.Lead;
import com.offket.leadservice.model.LeadSource;
import com.offket.leadservice.model.LeadStatus;
import com.offket.leadservice.repository.LeadRepository;
import com.offket.leadservice.repository.LeadSourceRepository;
import com.offket.leadservice.repository.LeadStatusRepository;
import com.offket.leadservice.service.AiLeadScoringService;
import com.offket.leadservice.service.AutoAssignmentService;
import com.offket.leadservice.service.LeadMapper;
import com.offket.leadservice.service.LeadService;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LeadServiceImpl implements LeadService {

    private final LeadRepository leadRepository;
    private final LeadSourceRepository leadSourceRepository;
    private final LeadStatusRepository leadStatusRepository;
    private final AutoAssignmentService autoAssignmentService;
    private final AiLeadScoringService aiLeadScoringService;
    private final LeadMapper leadMapper;

    @Override
    @Transactional
    public LeadResponse create(LeadRequest request) {
        LeadSource source = resolveSource(request.getSourceId());
        LeadStatus status = resolveStatus(request.getStatusId());

        Lead lead = leadMapper.toEntity(request, source, status);
        lead.setOwnerUserId(autoAssignmentService.assignOwnerIfMissing(request.getOwnerUserId()));
        aiLeadScoringService.score(lead);

        Lead saved = leadRepository.save(lead);
        return leadMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public LeadResponse update(Long id, LeadUpdateRequest request) {
        Lead lead = leadRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lead not found"));

        LeadSource source = resolveSource(request.getSourceId());
        LeadStatus status = resolveStatus(request.getStatusId());

        leadMapper.updateEntity(lead, request, source, status);
        lead.setOwnerUserId(autoAssignmentService.assignOwnerIfMissing(request.getOwnerUserId()));
        aiLeadScoringService.score(lead);

        Lead saved = leadRepository.save(lead);
        return leadMapper.toResponse(saved);
    }

    @Override
    public LeadResponse get(Long id) {
        Lead lead = leadRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lead not found"));
        return leadMapper.toResponse(lead);
    }

    @Override
    public List<LeadResponse> list() {
        return leadRepository.findAllActive()
                .stream()
                .map(leadMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Lead lead = leadRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lead not found"));
        lead.setDeleted(true);
        leadRepository.save(lead);
    }

    private LeadSource resolveSource(Long sourceId) {
        if (sourceId == null) {
            return null;
        }
        return leadSourceRepository.findById(sourceId)
                .orElseThrow(() -> new ResourceNotFoundException("Source not found"));
    }

    private LeadStatus resolveStatus(Long statusId) {
        if (statusId == null) {
            return leadStatusRepository.findByDefaultStatusTrue()
                    .orElseThrow(() -> new ResourceNotFoundException("Default status not configured"));
        }
        return leadStatusRepository.findById(statusId)
                .orElseThrow(() -> new ResourceNotFoundException("Status not found"));
    }
}

