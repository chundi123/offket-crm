package com.offket.crm.repository;

import com.offket.crm.model.AiDealProbability;
import com.offket.crm.model.Deal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface AiDealProbabilityRepository extends JpaRepository<AiDealProbability, Long> {
    Optional<AiDealProbability> findByDeal(Deal deal);
    void deleteByDeal(Deal deal);
}