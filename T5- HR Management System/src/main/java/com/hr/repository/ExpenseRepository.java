package com.hr.repository;

import com.hr.model.Expense;
import com.hr.util.ExpenseStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByEmployeeIdOrderByDateDesc(Long employeeId);
    List<Expense> findByStatusOrderByDateDesc(ExpenseStatus status);
    List<Expense> findAllByOrderByDateDesc();
    long countByStatus(ExpenseStatus status);
}
