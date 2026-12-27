package com.supplychain.repository;

import com.supplychain.model.CostAnalytics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CostAnalyticsRepository extends JpaRepository<CostAnalytics, Long> {
    List<CostAnalytics> findByCategory(String category);
    List<CostAnalytics> findByPeriod(String period);
}
