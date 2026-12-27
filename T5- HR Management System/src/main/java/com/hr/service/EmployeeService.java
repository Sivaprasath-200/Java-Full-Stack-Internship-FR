package com.hr.service;

import com.hr.dto.EmployeeDto;
import com.hr.model.Department;
import com.hr.model.Employee;
import com.hr.model.LeaveBalance;
import com.hr.repository.DepartmentRepository;
import com.hr.repository.EmployeeRepository;
import com.hr.repository.LeaveBalanceRepository;
import com.hr.util.EmployeeStatus;
import com.hr.util.LeaveType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;

    public EmployeeService(EmployeeRepository employeeRepository,
                           DepartmentRepository departmentRepository,
                           LeaveBalanceRepository leaveBalanceRepository) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.leaveBalanceRepository = leaveBalanceRepository;
    }

    public List<Employee> findAll() {
        return employeeRepository.findAll();
    }

    public List<Employee> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return employeeRepository.findAll();
        }
        return employeeRepository.searchByKeyword(keyword.trim());
    }

    public Employee findById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found with id: " + id));
    }

    public Employee findByEmail(String email) {
        return employeeRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found with email: " + email));
    }

    public long countAll() {
        return employeeRepository.count();
    }

    public long countActive() {
        return employeeRepository.countByStatus(EmployeeStatus.ACTIVE);
    }

    @Transactional
    public Employee saveFromDto(EmployeeDto dto) {
        Employee employee = (dto.getId() != null)
                ? findById(dto.getId())
                : new Employee();

        boolean isNew = (employee.getId() == null);

        employee.setEmployeeId(dto.getEmployeeId());
        employee.setFirstName(dto.getFirstName());
        employee.setLastName(dto.getLastName());
        employee.setEmail(dto.getEmail());
        employee.setPhone(dto.getPhone());
        employee.setDateOfBirth(dto.getDateOfBirth());
        employee.setGender(dto.getGender());
        employee.setAddress(dto.getAddress());
        employee.setPosition(dto.getPosition());
        employee.setJoinDate(dto.getJoinDate());
        employee.setStatus(dto.getStatus());
        employee.setSalary(dto.getSalary());
        employee.setBankAccount(dto.getBankAccount());

        if (dto.getDepartmentId() != null) {
            Department dept = departmentRepository.findById(dto.getDepartmentId())
                    .orElseThrow(() -> new IllegalArgumentException("Invalid department ID"));
            employee.setDepartment(dept);
        } else {
            employee.setDepartment(null);
        }

        Employee saved = employeeRepository.save(employee);

        if (isNew) {
            int year = LocalDate.now().getYear();
            leaveBalanceRepository.save(new LeaveBalance(saved, LeaveType.ANNUAL, 20, 0, year));
            leaveBalanceRepository.save(new LeaveBalance(saved, LeaveType.SICK, 10, 0, year));
            leaveBalanceRepository.save(new LeaveBalance(saved, LeaveType.CASUAL, 7, 0, year));
        }

        return saved;
    }

    @Transactional
    public void deleteById(Long id) {
        employeeRepository.deleteById(id);
    }

    public EmployeeDto toDto(Employee emp) {
        EmployeeDto dto = new EmployeeDto();
        dto.setId(emp.getId());
        dto.setEmployeeId(emp.getEmployeeId());
        dto.setFirstName(emp.getFirstName());
        dto.setLastName(emp.getLastName());
        dto.setEmail(emp.getEmail());
        dto.setPhone(emp.getPhone());
        dto.setDateOfBirth(emp.getDateOfBirth());
        dto.setGender(emp.getGender());
        dto.setAddress(emp.getAddress());
        dto.setDepartmentId(emp.getDepartment() != null ? emp.getDepartment().getId() : null);
        dto.setPosition(emp.getPosition());
        dto.setJoinDate(emp.getJoinDate());
        dto.setStatus(emp.getStatus());
        dto.setSalary(emp.getSalary());
        dto.setBankAccount(emp.getBankAccount());
        return dto;
    }
}
