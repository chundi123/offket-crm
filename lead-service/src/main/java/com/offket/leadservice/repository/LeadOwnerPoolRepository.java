package com.offket.leadservice.repository;

import com.offket.leadservice.model.LeadOwnerPool;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface LeadOwnerPoolRepository extends JpaRepository<LeadOwnerPool, Long> {

    @Query("select p from LeadOwnerPool p where p.active = true order by p.lastAssignedAt nulls first, p.id asc")
    List<LeadOwnerPool> findActiveOrderByLeastRecent();

    Optional<LeadOwnerPool> findByOwnerUserId(Long ownerUserId);
}

