package com.offket.aiservice.repository;

import com.offket.aiservice.model.LeadScore;
import com.offket.aiservice.model.ScoreLevel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LeadScoreRepository extends JpaRepository<LeadScore, Long> {

    Optional<LeadScore> findByLeadId(Long leadId);

    Page<LeadScore> findByScoreLevel(ScoreLevel scoreLevel, Pageable pageable);

    @Query("SELECT ls FROM LeadScore ls WHERE ls.score >= :minScore")
    List<LeadScore> findByScoreGreaterThanEqual(@Param("minScore") Double minScore);

    @Query("SELECT ls FROM LeadScore ls WHERE ls.score >= :minScore AND ls.score <= :maxScore")
    List<LeadScore> findByScoreBetween(@Param("minScore") Double minScore, @Param("maxScore") Double maxScore);

    void deleteByLeadId(Long leadId);
}

