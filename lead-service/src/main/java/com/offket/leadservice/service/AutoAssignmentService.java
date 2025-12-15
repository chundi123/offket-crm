package com.offket.leadservice.service;

import com.offket.leadservice.model.LeadOwnerPool;
import com.offket.leadservice.repository.LeadOwnerPoolRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AutoAssignmentService {

    private final LeadOwnerPoolRepository ownerPoolRepository;

    public AutoAssignmentService(LeadOwnerPoolRepository ownerPoolRepository) {
        this.ownerPoolRepository = ownerPoolRepository;
    }

    @Transactional
    public Long assignOwnerIfMissing(Long existingOwnerId) {
        if (existingOwnerId != null) {
            touchOwner(existingOwnerId);
            return existingOwnerId;
        }

        List<LeadOwnerPool> pool = ownerPoolRepository.findActiveOrderByLeastRecent();
        Optional<LeadOwnerPool> next = pool.stream().findFirst();
        if (next.isEmpty()) {
            return null; // no pool configured; caller may keep null
        }
        LeadOwnerPool selected = next.get();
        selected.setLastAssignedAt(Instant.now());
        ownerPoolRepository.save(selected);
        return selected.getOwnerUserId();
    }

    private void touchOwner(Long ownerId) {
        ownerPoolRepository.findByOwnerUserId(ownerId).ifPresent(pool -> {
            pool.setLastAssignedAt(Instant.now());
            ownerPoolRepository.save(pool);
        });
    }
}

