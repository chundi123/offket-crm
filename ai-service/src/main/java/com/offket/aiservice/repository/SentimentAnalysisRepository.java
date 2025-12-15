package com.offket.aiservice.repository;

import com.offket.aiservice.model.SentimentAnalysis;
import com.offket.aiservice.model.SentimentType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SentimentAnalysisRepository extends JpaRepository<SentimentAnalysis, Long> {

    Optional<SentimentAnalysis> findByTicketId(Long ticketId);

    Optional<SentimentAnalysis> findByCommentId(Long commentId);

    List<SentimentAnalysis> findByTicketIdOrderByCreatedAtDesc(Long ticketId);

    Page<SentimentAnalysis> findBySentimentType(SentimentType sentimentType, Pageable pageable);

    @Query("SELECT sa FROM SentimentAnalysis sa WHERE sa.sentimentScore <= :maxScore")
    List<SentimentAnalysis> findByNegativeSentiment(@Param("maxScore") Double maxScore);
}

