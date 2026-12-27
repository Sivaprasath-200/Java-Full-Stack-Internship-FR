package com.hr.service;

import com.hr.dto.LeaveRequestDto;
import com.hr.model.Employee;
import com.hr.model.LeaveBalance;
import com.hr.model.LeaveRequest;
import com.hr.model.User;
import com.hr.repository.LeaveBalanceRepository;
import com.hr.repository.LeaveRequestRepository;
import com.hr.repository.NotificationRepository;
import com.hr.util.LeaveStatus;
import com.hr.util.LeaveType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LeaveServiceTest {

    @Mock
    private LeaveRequestRepository leaveRequestRepository;
    @Mock
    private LeaveBalanceRepository leaveBalanceRepository;
    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private LeaveService leaveService;

    @Test
    void submitLeaveRequest_throwsWhenInsufficientBalance() {
        Employee emp = new Employee();
        emp.setId(1L);

        LeaveBalance balance = new LeaveBalance(emp, LeaveType.ANNUAL, 5, 4, LocalDate.now().getYear());
        when(leaveBalanceRepository.findByEmployeeIdAndLeaveTypeAndYear(1L, LeaveType.ANNUAL, LocalDate.now().getYear()))
                .thenReturn(Optional.of(balance));

        LeaveRequestDto dto = new LeaveRequestDto();
        dto.setLeaveType(LeaveType.ANNUAL);
        dto.setStartDate(LocalDate.now().plusDays(1));
        dto.setEndDate(LocalDate.now().plusDays(3));
        dto.setReason("Trip");

        assertThrows(IllegalStateException.class, () -> leaveService.submitLeaveRequest(emp, dto));
    }

    @Test
    void approveLeave_deductsBalanceAndSetsApproved() {
        Employee emp = new Employee();
        emp.setId(1L);
        User approver = new User();
        approver.setId(2L);

        LeaveRequest request = new LeaveRequest();
        request.setId(10L);
        request.setEmployee(emp);
        request.setLeaveType(LeaveType.ANNUAL);
        request.setStartDate(LocalDate.now().plusDays(1));
        request.setEndDate(LocalDate.now().plusDays(2));
        request.setStatus(LeaveStatus.PENDING);

        LeaveBalance balance = new LeaveBalance(emp, LeaveType.ANNUAL, 20, 0, LocalDate.now().getYear());

        when(leaveRequestRepository.findById(10L)).thenReturn(Optional.of(request));
        when(leaveBalanceRepository.findByEmployeeIdAndLeaveTypeAndYear(1L, LeaveType.ANNUAL, LocalDate.now().getYear()))
                .thenReturn(Optional.of(balance));
        when(leaveRequestRepository.save(any(LeaveRequest.class))).thenAnswer(inv -> inv.getArgument(0));

        LeaveRequest approved = leaveService.approveLeave(10L, approver, "Approved");

        assertEquals(LeaveStatus.APPROVED, approved.getStatus());
        assertEquals(2, balance.getUsedDays());
        assertEquals(18, balance.getRemainingDays());
        verify(leaveBalanceRepository).save(balance);
    }
}
