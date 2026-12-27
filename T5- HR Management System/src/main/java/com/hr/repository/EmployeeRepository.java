package com.hr.repository;

import com.hr.model.Employee;
import com.hr.util.EmployeeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findByEmployeeId(String employeeId);
    Optional<Employee> findByEmail(String email);
    Optional<Employee> findByUserId(Long userId);
    boolean existsByEmployeeId(String employeeId);
    boolean existsByEmail(String email);
    List<Employee> findByDepartmentId(Long departmentId);
    List<Employee> findByStatus(EmployeeStatus status);
    long countByStatus(EmployeeStatus status);
    long countByDepartmentId(Long departmentId);

    @Query("SELECT e FROM Employee e WHERE LOWER(e.firstName) LIKE LOWER(CONCAT('%', :kw, '%')) " +
           "OR LOWER(e.lastName) LIKE LOWER(CONCAT('%', :kw, '%')) " +
           "OR LOWER(e.employeeId) LIKE LOWER(CONCAT('%', :kw, '%')) " +
           "OR LOWER(e.email) LIKE LOWER(CONCAT('%', :kw, '%'))")
    List<Employee> searchByKeyword(@Param("kw") String keyword);
}
