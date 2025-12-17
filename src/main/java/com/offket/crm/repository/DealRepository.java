package com.offket.crm.repository;

import com.offket.crm.model.Deal;
import com.offket.crm.model.DealStage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DealRepository extends JpaRepository<Deal, Long> {
    List<Deal> findByOwnerId(Long ownerId);
    List<Deal> findByStage(DealStage stage);
    List<Deal> findByStageNotIn(List<DealStage> stages);
    Page<Deal> findByStage(DealStage stage, Pageable pageable);
    long countByStage(DealStage stage);
    long countByOwnerIdAndStage(Long ownerId, DealStage stage);
    
    @Query("SELECT d FROM Deal d WHERE d.createdAt BETWEEN :startDate AND :endDate")
    List<Deal> findByCreatedAtBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT d FROM Deal d WHERE d.stage = :stage AND d.createdAt BETWEEN :startDate AND :endDate")
    List<Deal> findByStageAndCreatedAtBetween(@Param("stage") DealStage stage, 
                                              @Param("startDate") LocalDateTime startDate, 
                                              @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT d FROM Deal d WHERE d.owner.id = :userId AND d.stage = :stage")
    List<Deal> findByOwnerIdAndStage(@Param("userId") Long userId, @Param("stage") DealStage stage);
    
    @EntityGraph(attributePaths = {"owner", "lead", "pipelineStage"})
    @Override
    Page<Deal> findAll(Pageable pageable);
    
    @EntityGraph(attributePaths = {"owner", "lead", "pipelineStage"})
    Page<Deal> findByOwnerId(Long ownerId, Pageable pageable);
    
    // New methods for automation
    List<Deal> findByStageInAndUpdatedAtBefore(List<DealStage> stages, LocalDateTime dateTime);
    
    // Admin context filtering methods
    @Query("SELECT d FROM Deal d WHERE d.owner.id IN :userIds")
    Page<Deal> findByAdminContextUserIds(@Param("userIds") java.util.List<Long> userIds, Pageable pageable);
    
    @Query("SELECT d FROM Deal d WHERE d.owner.id IN :userIds")
    List<Deal> findAllByAdminContextUserIds(@Param("userIds") java.util.List<Long> userIds);
    
    @Query("SELECT COUNT(d) FROM Deal d WHERE d.owner.id IN :userIds")
    long countByAdminContextUserIds(@Param("userIds") java.util.List<Long> userIds);
    
    @Query("SELECT d FROM Deal d WHERE d.owner.id IN :userIds AND d.stage = :stage")
    Page<Deal> findByAdminContextUserIdsAndStage(@Param("userIds") java.util.List<Long> userIds, @Param("stage") DealStage stage, Pageable pageable);
}