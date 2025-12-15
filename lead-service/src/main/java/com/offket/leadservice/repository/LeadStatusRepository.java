package com.offket.leadservice.repository;

import com.offket.leadservice.model.LeadStatus;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LeadStatusRepository extends JpaRepository<LeadStatus, Long> {
    Optional<LeadStatus> findByName(String name);
    Optional<LeadStatus> findByDefaultStatusTrue();
}

