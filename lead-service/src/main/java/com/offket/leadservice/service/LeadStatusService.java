package com.offket.leadservice.service;

import com.offket.leadservice.dto.LeadStatusRequest;
import com.offket.leadservice.exception.BadRequestException;
import com.offket.leadservice.exception.ResourceNotFoundException;
import com.offket.leadservice.model.LeadStatus;
import com.offket.leadservice.repository.LeadStatusRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LeadStatusService {

    private final LeadStatusRepository repository;

    @Transactional
    public LeadStatus create(LeadStatusRequest request) {
        repository.findByName(request.getName()).ifPresent(s -> {
            throw new BadRequestException("Status name already exists");
        });

        LeadStatus status = LeadStatus.builder()
                .name(request.getName())
                .defaultStatus(request.isDefaultStatus())
                .active(request.isActive())
                .sortOrder(request.getSortOrder())
                .build();

        if (status.isDefaultStatus()) {
            repository.findByDefaultStatusTrue().ifPresent(existing -> {
                existing.setDefaultStatus(false);
                repository.save(existing);
            });
        }

        return repository.save(status);
    }

    @Transactional
    public LeadStatus update(Long id, LeadStatusRequest request) {
        LeadStatus status = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Status not found"));

        status.setName(request.getName());
        status.setActive(request.isActive());
        status.setSortOrder(request.getSortOrder());
        status.setDefaultStatus(request.isDefaultStatus());

        if (status.isDefaultStatus()) {
            repository.findByDefaultStatusTrue()
                    .filter(existing -> !existing.getId().equals(status.getId()))
                    .ifPresent(existing -> {
                        existing.setDefaultStatus(false);
                        repository.save(existing);
                    });
        }

        return repository.save(status);
    }

    public List<LeadStatus> list() {
        return repository.findAll();
    }

    public LeadStatus getDefaultStatus() {
        return repository.findByDefaultStatusTrue()
                .orElseGet(() -> repository.findByName("NEW").orElse(null));
    }
}

