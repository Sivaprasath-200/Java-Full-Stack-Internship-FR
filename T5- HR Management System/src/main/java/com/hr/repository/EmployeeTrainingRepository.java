package com.hr.repository;

import com.hr.model.EmployeeTraining;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeTrainingRepository extends JpaRepository<EmployeeTraining, Long> {
    List<EmployeeTraining> findByEmployeeId(Long employeeId);
    List<EmployeeTraining> findByTrainingId(Long trainingId);
    Optional<EmployeeTraining> findByEmployeeIdAndTrainingId(Long employeeId, Long trainingId);
    long countByTrainingId(Long trainingId);
}
