package com.offket.dealservice.repository;

import com.offket.dealservice.model.Deal;
import com.offket.dealservice.model.DealRevenue;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DealRevenueRepository extends JpaRepository<DealRevenue, Long> {
    List<DealRevenue> findByDeal(Deal deal);
    List<DealRevenue> findByRecognizedDateBetween(LocalDate start, LocalDate end);
}

