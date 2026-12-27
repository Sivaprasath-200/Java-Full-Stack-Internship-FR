package com.supplychain.service;

import com.supplychain.dto.SupplierDto;
import com.supplychain.model.RiskAssessment;
import com.supplychain.model.Supplier;
import com.supplychain.model.SupplierPerformance;
import com.supplychain.repository.RiskAssessmentRepository;
import com.supplychain.repository.SupplierPerformanceRepository;
import com.supplychain.repository.SupplierRepository;
import com.supplychain.util.SupplierStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SupplierService {

    private final SupplierRepository supplierRepository;
    private final SupplierPerformanceRepository performanceRepository;
    private final RiskAssessmentRepository riskAssessmentRepository;

    public List<Supplier> findAll() {
        return supplierRepository.findAll();
    }

    public List<Supplier> findByStatus(SupplierStatus status) {
        return supplierRepository.findByStatus(status);
    }

    public Optional<Supplier> findById(Long id) {
        return supplierRepository.findById(id);
    }

    @Transactional
    public Supplier save(Supplier supplier) {
        return supplierRepository.save(supplier);
    }

    @Transactional
    public void deleteById(Long id) {
        supplierRepository.deleteById(id);
    }

    public long countActiveSuppliers() {
        return supplierRepository.countByStatus(SupplierStatus.ACTIVE);
    }

    public List<SupplierPerformance> findAllPerformances() {
        return performanceRepository.findAllByOrderByOverallScoreDesc();
    }

    public Optional<SupplierPerformance> findPerformanceBySupplierId(Long supplierId) {
        return performanceRepository.findBySupplierId(supplierId);
    }

    @Transactional
    public SupplierPerformance savePerformance(SupplierPerformance performance) {
        performance.calculateOverallScore();
        SupplierPerformance saved = performanceRepository.save(performance);
        Supplier supplier = saved.getSupplier();
        if (supplier != null) {
            supplier.setPerformanceRating(saved.getOverallScore());
            supplierRepository.save(supplier);
        }
        return saved;
    }

    public List<RiskAssessment> findRisksBySupplierId(Long supplierId) {
        return riskAssessmentRepository.findBySupplierId(supplierId);
    }

    public List<RiskAssessment> findAllRisks() {
        return riskAssessmentRepository.findAll();
    }

    @Transactional
    public RiskAssessment saveRiskAssessment(RiskAssessment riskAssessment) {
        return riskAssessmentRepository.save(riskAssessment);
    }

    public List<SupplierDto> getSupplierSummaries() {
        return supplierRepository.findAll().stream().map(s -> {
            Optional<SupplierPerformance> perfOpt = performanceRepository.findBySupplierId(s.getId());
            BigDecimal overall = perfOpt.map(SupplierPerformance::getOverallScore).orElse(s.getPerformanceRating());
            String tier = perfOpt.map(SupplierPerformance::getPerformanceTier).orElse("Meeting Target");
            return new SupplierDto(
                    s.getId(), s.getName(), s.getContact(), s.getEmail(),
                    s.getPhone(), s.getAddress(), s.getPerformanceRating(),
                    s.getStatus(), overall, tier
            );
        }).collect(Collectors.toList());
    }
}
