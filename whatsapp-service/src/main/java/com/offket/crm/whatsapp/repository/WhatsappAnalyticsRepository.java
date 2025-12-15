package com.offket.crm.whatsapp.repository;

import com.offket.crm.whatsapp.model.WhatsappAnalytics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface WhatsappAnalyticsRepository extends JpaRepository<WhatsappAnalytics, Long> {
    Optional<WhatsappAnalytics> findByDateAndOrganizationId(LocalDate date, Long organizationId);
    List<WhatsappAnalytics> findByDateBetween(LocalDate startDate, LocalDate endDate);
    List<WhatsappAnalytics> findByOrganizationIdAndDateBetween(Long organizationId, LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT a FROM WhatsappAnalytics a WHERE a.organizationId = :organizationId ORDER BY a.date DESC")
    List<WhatsappAnalytics> findLatestByOrganizationId(Long organizationId, org.springframework.data.domain.Pageable pageable);
}

