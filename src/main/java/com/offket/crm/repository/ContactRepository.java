package com.offket.crm.repository;

import com.offket.crm.model.Contact;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ContactRepository extends JpaRepository<Contact, Long> {
    List<Contact> findByOwnerId(Long ownerId);
    Page<Contact> findByOwnerId(Long ownerId, Pageable pageable);
    Page<Contact> findByStatus(String status, Pageable pageable);
    
    @Query("SELECT c FROM Contact c WHERE c.owner.id = :userId AND c.status = :status")
    List<Contact> findByOwnerIdAndStatus(@Param("userId") Long userId, @Param("status") String status);
    
    List<Contact> findByLeadId(Long leadId);
    
    List<Contact> findByDealId(Long dealId);
    
    java.util.Optional<Contact> findByEmail(String email);
    
    // Admin context filtering methods
    @Query("SELECT c FROM Contact c WHERE c.owner.id IN :userIds")
    Page<Contact> findByAdminContextUserIds(@Param("userIds") java.util.List<Long> userIds, Pageable pageable);
    
    @Query("SELECT c FROM Contact c WHERE c.owner.id IN :userIds")
    List<Contact> findAllByAdminContextUserIds(@Param("userIds") java.util.List<Long> userIds);
    
    @Query("SELECT COUNT(c) FROM Contact c WHERE c.owner.id IN :userIds")
    long countByAdminContextUserIds(@Param("userIds") java.util.List<Long> userIds);
}