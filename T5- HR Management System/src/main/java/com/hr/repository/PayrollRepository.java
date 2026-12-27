package com.hr.repository;

import com.hr.model.Payroll;
import com.hr.util.PayrollStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface PayrollRepository extends JpaRepository<Payroll, Long> {
    List<Payroll> findByEmployeeIdOrderByPayPeriodEndDesc(Long employeeId);
    List<Payroll> findAllByOrderByPayPeriodEndDesc();
    List<Payroll> findByStatus(PayrollStatus status);

    @Query("SELECT COALESCE(SUM(p.netSalary), 0) FROM Payroll p WHERE p.status = 'PROCESSED'")
    BigDecimal sumProcessedNetSalary();
}
