package com.supplychain.repository;

import com.supplychain.model.RiskAssessment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RiskAssessmentRepository extends JpaRepository<RiskAssessment, Long> {
    List<RiskAssessment> findBySupplierId(Long supplierId);
    List<RiskAssessment> findByRiskLevel(String riskLevel);
}
