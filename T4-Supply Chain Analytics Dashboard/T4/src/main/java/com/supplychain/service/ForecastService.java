package com.supplychain.service;

import com.supplychain.dto.ForecastDto;
import com.supplychain.model.Forecast;
import com.supplychain.repository.ForecastRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ForecastService {

    private final ForecastRepository forecastRepository;

    public List<Forecast> findAll() {
        return forecastRepository.findAll();
    }

    public Optional<Forecast> findById(Long id) {
        return forecastRepository.findById(id);
    }

    @Transactional
    public Forecast save(Forecast forecast) {
        return forecastRepository.save(forecast);
    }

    @Transactional
    public void deleteById(Long id) {
        forecastRepository.deleteById(id);
    }

    public List<ForecastDto> getAllForecastDtos() {
        return forecastRepository.findAll().stream()
                .map(f -> new ForecastDto(
                        f.getId(),
                        f.getProduct() != null ? f.getProduct().getId() : null,
                        f.getProduct() != null ? f.getProduct().getProductName() : "Unknown",
                        f.getProduct() != null ? f.getProduct().getSku() : "-",
                        f.getForecastPeriod(),
                        f.getPredictedDemand(),
                        f.getConfidenceScore(),
                        f.getActualDemand(),
                        f.getAccuracyPercentage()
                ))
                .collect(Collectors.toList());
    }

    public BigDecimal getAverageForecastAccuracy() {
        List<Forecast> completed = forecastRepository.findAll().stream()
                .filter(f -> f.getActualDemand() != null && f.getPredictedDemand() != null && f.getPredictedDemand() > 0)
                .toList();
        if (completed.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal sum = completed.stream()
                .map(Forecast::getAccuracyPercentage)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(completed.size()), 1, RoundingMode.HALF_UP);
    }
}
