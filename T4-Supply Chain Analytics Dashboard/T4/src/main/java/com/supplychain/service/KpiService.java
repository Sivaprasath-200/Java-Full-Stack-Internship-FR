package com.supplychain.service;

import com.supplychain.dto.KpiDto;
import com.supplychain.model.KpiMetric;
import com.supplychain.repository.KpiMetricRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class KpiService {

    private final KpiMetricRepository kpiMetricRepository;

    public List<KpiMetric> findAll() {
        return kpiMetricRepository.findAll();
    }

    public List<KpiDto> getAllKpiDtos() {
        return kpiMetricRepository.findAll().stream()
                .map(k -> new KpiDto(
                        k.getId(),
                        k.getName(),
                        k.getValue(),
                        k.getTarget(),
                        k.getCategory(),
                        k.getStatusLabel(),
                        k.getUpdatedAt()
                ))
                .collect(Collectors.toList());
    }

    public Optional<KpiMetric> findByName(String name) {
        return kpiMetricRepository.findByNameIgnoreCase(name);
    }

    @Transactional
    public KpiMetric save(KpiMetric metric) {
        return kpiMetricRepository.save(metric);
    }
}
