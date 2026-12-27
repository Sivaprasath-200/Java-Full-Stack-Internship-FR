package com.supplychain.repository;

import com.supplychain.model.Forecast;
import com.supplychain.util.ForecastConfidence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ForecastRepository extends JpaRepository<Forecast, Long> {
    List<Forecast> findByProductId(Long productId);
    List<Forecast> findByForecastPeriod(String forecastPeriod);
    List<Forecast> findByConfidenceScore(ForecastConfidence confidenceScore);
}
