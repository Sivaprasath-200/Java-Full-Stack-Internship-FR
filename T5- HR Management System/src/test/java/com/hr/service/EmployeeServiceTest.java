package com.hr.service;

import com.hr.dto.EmployeeDto;
import com.hr.model.Department;
import com.hr.model.Employee;
import com.hr.repository.DepartmentRepository;
import com.hr.repository.EmployeeRepository;
import com.hr.repository.LeaveBalanceRepository;
import com.hr.util.EmployeeStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;
    @Mock
    private DepartmentRepository departmentRepository;
    @Mock
    private LeaveBalanceRepository leaveBalanceRepository;

    @InjectMocks
    private EmployeeService employeeService;

    @Test
    void saveFromDto_createsNewEmployeeAndInitializesLeaveBalances() {
        Department dept = new Department("Engineering", "Tech");
        dept.setId(1L);

        EmployeeDto dto = new EmployeeDto();
        dto.setEmployeeId("EMP-100");
        dto.setFirstName("Jane");
        dto.setLastName("Doe");
        dto.setEmail("jane@hr.com");
        dto.setPosition("Developer");
        dto.setJoinDate(LocalDate.now());
        dto.setStatus(EmployeeStatus.ACTIVE);
        dto.setSalary(new BigDecimal("6000.00"));
        dto.setDepartmentId(1L);

        when(departmentRepository.findById(1L)).thenReturn(Optional.of(dept));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(inv -> {
            Employee e = inv.getArgument(0);
            e.setId(10L);
            return e;
        });

        Employee saved = employeeService.saveFromDto(dto);

        assertNotNull(saved);
        assertEquals("EMP-100", saved.getEmployeeId());
        assertEquals("Jane Doe", saved.getFullName());
        verify(leaveBalanceRepository, times(3)).save(any());
    }

    @Test
    void findById_throwsWhenNotFound() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> employeeService.findById(99L));
    }
}
