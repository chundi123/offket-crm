package com.offket.leadservice.service;

import com.offket.leadservice.dto.LeadSourceRequest;
import com.offket.leadservice.exception.BadRequestException;
import com.offket.leadservice.exception.ResourceNotFoundException;
import com.offket.leadservice.model.LeadSource;
import com.offket.leadservice.repository.LeadSourceRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LeadSourceService {

    private final LeadSourceRepository repository;

    @Transactional
    public LeadSource create(LeadSourceRequest request) {
        repository.findByName(request.getName()).ifPresent(s -> {
            throw new BadRequestException("Source name already exists");
        });
        LeadSource source = LeadSource.builder()
                .name(request.getName())
                .description(request.getDescription())
                .active(request.isActive())
                .build();
        return repository.save(source);
    }

    @Transactional
    public LeadSource update(Long id, LeadSourceRequest request) {
        LeadSource source = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Source not found"));
        source.setName(request.getName());
        source.setDescription(request.getDescription());
        source.setActive(request.isActive());
        return repository.save(source);
    }

    public List<LeadSource> list() {
        return repository.findAll();
    }

    public LeadSource getOrCreate(String name) {
        return repository.findByName(name)
                .orElseGet(() -> repository.save(LeadSource.builder()
                        .name(name)
                        .description("Auto-created from social sync")
                        .active(true)
                        .build()));
    }
}

