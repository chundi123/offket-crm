package com.offket.crm.repository;

import com.offket.crm.model.AiLeadScore;
import com.offket.crm.model.Lead;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface AiLeadScoreRepository extends JpaRepository<AiLeadScore, Long> {
    Optional<AiLeadScore> findByLead(Lead lead);
    void deleteByLead(Lead lead);
}