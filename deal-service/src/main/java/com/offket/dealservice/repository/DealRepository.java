package com.offket.dealservice.repository;

import com.offket.dealservice.model.Deal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface DealRepository extends JpaRepository<Deal, Long> {

    @Query("select d from Deal d where d.deleted = false")
    List<Deal> findAllActive();

    @Query("select d from Deal d where d.id = :id and d.deleted = false")
    Optional<Deal> findActiveById(Long id);

    @Query("select d from Deal d where d.deleted = false and d.expectedCloseDate between :start and :end")
    List<Deal> findByExpectedCloseDateBetween(LocalDate start, LocalDate end);
}

