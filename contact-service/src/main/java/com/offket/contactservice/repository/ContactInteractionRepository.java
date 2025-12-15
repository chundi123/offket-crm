package com.offket.contactservice.repository;

import com.offket.contactservice.model.ContactInteraction;
import com.offket.contactservice.model.InteractionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface ContactInteractionRepository extends JpaRepository<ContactInteraction, Long> {

    @Query("SELECT i FROM ContactInteraction i WHERE i.contact.id = :contactId ORDER BY i.interactionDate DESC")
    List<ContactInteraction> findByContactIdOrderByInteractionDateDesc(@Param("contactId") Long contactId);

    @Query("SELECT i FROM ContactInteraction i WHERE i.contact.id = :contactId")
    Page<ContactInteraction> findByContactId(@Param("contactId") Long contactId, Pageable pageable);

    @Query("SELECT i FROM ContactInteraction i WHERE i.contact.id = :contactId AND i.interactionType = :interactionType")
    List<ContactInteraction> findByContactIdAndInteractionType(@Param("contactId") Long contactId, @Param("interactionType") InteractionType interactionType);

    @Query("SELECT i FROM ContactInteraction i WHERE i.contact.id = :contactId " +
           "ORDER BY i.interactionDate DESC")
    Page<ContactInteraction> findRecentInteractions(@Param("contactId") Long contactId, Pageable pageable);

    @Query("SELECT i FROM ContactInteraction i WHERE i.contact.id = :contactId " +
           "AND i.interactionDate >= :startDate AND i.interactionDate <= :endDate " +
           "ORDER BY i.interactionDate DESC")
    List<ContactInteraction> findInteractionsByDateRange(
            @Param("contactId") Long contactId,
            @Param("startDate") Instant startDate,
            @Param("endDate") Instant endDate
    );

    @Query("SELECT i FROM ContactInteraction i WHERE i.relatedEntityType = :entityType " +
           "AND i.relatedEntityId = :entityId ORDER BY i.interactionDate DESC")
    List<ContactInteraction> findByRelatedEntity(
            @Param("entityType") String entityType,
            @Param("entityId") Long entityId
    );

    @Query("SELECT MAX(i.interactionDate) FROM ContactInteraction i WHERE i.contact.id = :contactId")
    Instant findLastInteractionDate(@Param("contactId") Long contactId);

    @Query("SELECT COUNT(i) FROM ContactInteraction i WHERE i.contact.id = :contactId")
    Long countByContactId(@Param("contactId") Long contactId);
}

