package com.offket.contactservice.repository;

import com.offket.contactservice.model.Contact;
import com.offket.contactservice.model.ContactStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ContactRepository extends JpaRepository<Contact, Long> {

    Optional<Contact> findByEmail(String email);

    Page<Contact> findByStatus(ContactStatus status, Pageable pageable);

    Page<Contact> findByOwnerUserId(Long ownerUserId, Pageable pageable);

    Page<Contact> findByOrganizationId(Long organizationId, Pageable pageable);

    Page<Contact> findByTeamId(Long teamId, Pageable pageable);

    List<Contact> findByLeadId(Long leadId);

    List<Contact> findByDealId(Long dealId);

    @Query("SELECT c FROM Contact c WHERE " +
           "(:status IS NULL OR c.status = :status) AND " +
           "(:ownerUserId IS NULL OR c.ownerUserId = :ownerUserId) AND " +
           "(:organizationId IS NULL OR c.organizationId = :organizationId) AND " +
           "(:teamId IS NULL OR c.teamId = :teamId) AND " +
           "(:searchTerm IS NULL OR " +
           "LOWER(c.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(c.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(c.company) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(c.phone) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<Contact> searchContacts(
            @Param("status") ContactStatus status,
            @Param("ownerUserId") Long ownerUserId,
            @Param("organizationId") Long organizationId,
            @Param("teamId") Long teamId,
            @Param("searchTerm") String searchTerm,
            Pageable pageable
    );

    @Query("SELECT COUNT(c) FROM Contact c WHERE c.status = :status")
    Long countByStatus(@Param("status") ContactStatus status);

    @Query("SELECT COUNT(c) FROM Contact c WHERE c.leadId IS NOT NULL")
    Long countWithLead();

    @Query("SELECT COUNT(c) FROM Contact c WHERE c.dealId IS NOT NULL")
    Long countWithDeal();
}

