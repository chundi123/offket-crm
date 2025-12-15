package com.offket.dealservice.repository;

import com.offket.dealservice.model.DealStage;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DealStageRepository extends JpaRepository<DealStage, Long> {
    Optional<DealStage> findByName(String name);
}

