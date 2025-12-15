package com.offket.reportservice.repository;

import com.offket.reportservice.model.DashboardWidget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DashboardWidgetRepository extends JpaRepository<DashboardWidget, Long> {

    List<DashboardWidget> findByDashboardIdOrderByYPositionAscXPositionAsc(Long dashboardId);

    void deleteByDashboardId(Long dashboardId);
}

