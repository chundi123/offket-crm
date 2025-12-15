package com.offket.notificationservice.repository;

import com.offket.notificationservice.model.NotificationDelivery;
import com.offket.notificationservice.model.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationDeliveryRepository extends JpaRepository<NotificationDelivery, Long> {

    List<NotificationDelivery> findByNotificationIdOrderByAttemptedAtDesc(Long notificationId);

    List<NotificationDelivery> findByStatus(NotificationStatus status);
}

