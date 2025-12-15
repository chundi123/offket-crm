package com.offket.aiservice.repository;

import com.offket.aiservice.model.DealPrediction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DealPredictionRepository extends JpaRepository<DealPrediction, Long> {

    Optional<DealPrediction> findByDealId(Long dealId);

    @Query("SELECT dp FROM DealPrediction dp WHERE dp.winProbability >= :minProbability")
    List<DealPrediction> findByWinProbabilityGreaterThanEqual(@Param("minProbability") Double minProbability);

    @Query("SELECT dp FROM DealPrediction dp WHERE dp.winProbability >= :minProbability AND dp.winProbability <= :maxProbability")
    Page<DealPrediction> findByWinProbabilityBetween(
            @Param("minProbability") Double minProbability,
            @Param("maxProbability") Double maxProbability,
            Pageable pageable);

    void deleteByDealId(Long dealId);
}

