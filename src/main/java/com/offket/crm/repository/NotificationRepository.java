package com.offket.crm.repository;

import com.offket.crm.model.Notification;
import com.offket.crm.model.NotificationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUserId(Long userId);
    Page<Notification> findByUserId(Long userId, Pageable pageable);
    List<Notification> findByStatus(NotificationStatus status);
    Page<Notification> findByStatus(NotificationStatus status, Pageable pageable);
    
    @Query("SELECT n FROM Notification n WHERE n.user.id = :userId AND n.status = :status")
    List<Notification> findByUserIdAndStatus(@Param("userId") Long userId, @Param("status") NotificationStatus status);
    
    @Query("SELECT n FROM Notification n WHERE n.user.id = :userId AND n.status = :status")
    Page<Notification> findByUserIdAndStatus(@Param("userId") Long userId, @Param("status") NotificationStatus status, Pageable pageable);
    
    // Admin context filtering methods
    @Query("SELECT n FROM Notification n WHERE n.user.id IN :userIds ORDER BY n.createdAt DESC")
    Page<Notification> findByAdminContextUserIds(@Param("userIds") java.util.List<Long> userIds, Pageable pageable);
    
    @Query("SELECT n FROM Notification n WHERE n.user.id IN :userIds AND n.status = :status ORDER BY n.createdAt DESC")
    Page<Notification> findByAdminContextUserIdsAndStatus(@Param("userIds") java.util.List<Long> userIds, @Param("status") NotificationStatus status, Pageable pageable);
}