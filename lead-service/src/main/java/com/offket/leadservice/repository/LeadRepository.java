package com.offket.leadservice.repository;

import com.offket.leadservice.model.Lead;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface LeadRepository extends JpaRepository<Lead, Long> {

    @Query("select l from Lead l where l.deleted = false")
    List<Lead> findAllActive();

    @Query("select l from Lead l where l.id = :id and l.deleted = false")
    Optional<Lead> findActiveById(Long id);
}

