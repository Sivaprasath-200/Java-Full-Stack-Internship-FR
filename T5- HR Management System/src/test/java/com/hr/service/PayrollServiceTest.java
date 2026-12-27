package com.hr.service;

import com.hr.dto.PayrollDto;
import com.hr.model.Employee;
import com.hr.model.Payroll;
import com.hr.repository.EmployeeRepository;
import com.hr.repository.NotificationRepository;
import com.hr.repository.PayrollRepository;
import com.hr.util.PaymentMethod;
import com.hr.util.PayrollStatus;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PayrollServiceTest {

    @Mock
    private PayrollRepository payrollRepository;
    @Mock
    private EmployeeRepository employeeRepository;
    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private PayrollService payrollService;

    @Test
    void generatePayroll_calculatesNetSalaryCorrectly() {
        Employee emp = new Employee();
        emp.setId(1L);
        emp.setSalary(new BigDecimal("5000.00"));

        PayrollDto dto = new PayrollDto();
        dto.setEmployeeId(1L);
        dto.setPayPeriodStart(LocalDate.of(2026, 1, 1));
        dto.setPayPeriodEnd(LocalDate.of(2026, 1, 31));
        dto.setBonus(new BigDecimal("500.00"));
        dto.setOvertimePay(new BigDecimal("500.00"));
        dto.setDeductions(new BigDecimal("200.00"));
        dto.setPaymentMethod(PaymentMethod.BANK_TRANSFER);

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(emp));
        when(payrollRepository.save(any(Payroll.class))).thenAnswer(inv -> inv.getArgument(0));

        Payroll result = payrollService.generatePayroll(dto);

        // Gross = 5000 + 500 + 500 = 6000; Tax (20%) = 1200; Net = 6000 - 200 - 1200 = 4600
        assertEquals(new BigDecimal("1200.00"), result.getTax());
        assertEquals(new BigDecimal("4600.00"), result.getNetSalary());
        assertEquals(PayrollStatus.PROCESSED, result.getStatus());
    }
}
