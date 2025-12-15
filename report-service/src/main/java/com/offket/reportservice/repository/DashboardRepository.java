package com.offket.reportservice.repository;

import com.offket.reportservice.model.Dashboard;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DashboardRepository extends JpaRepository<Dashboard, Long> {

    Page<Dashboard> findByUserId(Long userId, Pageable pageable);

    Page<Dashboard> findByOrganizationId(Long organizationId, Pageable pageable);

    List<Dashboard> findByIsPublicTrue();

    Optional<Dashboard> findByUserIdAndIsDefaultTrue(Long userId);

    @Query("SELECT d FROM Dashboard d WHERE " +
           "(:userId IS NULL OR d.userId = :userId) AND " +
           "(:organizationId IS NULL OR d.organizationId = :organizationId) AND " +
           "(:isPublic IS NULL OR d.isPublic = :isPublic)")
    Page<Dashboard> searchDashboards(
            @Param("userId") Long userId,
            @Param("organizationId") Long organizationId,
            @Param("isPublic") Boolean isPublic,
            Pageable pageable
    );
}

