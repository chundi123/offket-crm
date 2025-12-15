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
}