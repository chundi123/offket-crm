package com.offket.notificationservice.repository;

import com.offket.notificationservice.model.NotificationChannel;
import com.offket.notificationservice.model.NotificationTemplate;
import com.offket.notificationservice.model.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface NotificationTemplateRepository extends JpaRepository<NotificationTemplate, Long> {

    Optional<NotificationTemplate> findByCode(String code);

    Optional<NotificationTemplate> findByTypeAndChannelAndIsActiveTrue(
            NotificationType type, NotificationChannel channel);

    Optional<NotificationTemplate> findByCodeAndIsActiveTrue(String code);

    Optional<NotificationTemplate> findByTypeAndChannelAndOrganizationIdAndIsActiveTrue(
            NotificationType type, NotificationChannel channel, Long organizationId);
}

