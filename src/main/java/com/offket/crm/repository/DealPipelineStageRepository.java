package com.offket.crm.repository;

import com.offket.crm.model.DealPipelineStage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DealPipelineStageRepository extends JpaRepository<DealPipelineStage, Long> {
    List<DealPipelineStage> findAllByOrderByOrderIndexAsc();
    List<DealPipelineStage> findByIsActiveTrueOrderByOrderIndexAsc();
    Optional<DealPipelineStage> findByName(String name);
    boolean existsByName(String name);
}