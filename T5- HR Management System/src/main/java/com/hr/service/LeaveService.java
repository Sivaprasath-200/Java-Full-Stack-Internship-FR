package com.hr.service;

import com.hr.dto.LeaveRequestDto;
import com.hr.model.*;
import com.hr.repository.*;
import com.hr.util.LeaveStatus;
import com.hr.util.LeaveType;
import com.hr.util.NotificationType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class LeaveService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;
    private final NotificationRepository notificationRepository;

    public LeaveService(LeaveRequestRepository leaveRequestRepository,
                        LeaveBalanceRepository leaveBalanceRepository,
                        NotificationRepository notificationRepository) {
        this.leaveRequestRepository = leaveRequestRepository;
        this.leaveBalanceRepository = leaveBalanceRepository;
        this.notificationRepository = notificationRepository;
    }

    public List<LeaveRequest> findAll() {
        return leaveRequestRepository.findAllByOrderByAppliedAtDesc();
    }

    public List<LeaveRequest> findByEmployeeId(Long employeeId) {
        return leaveRequestRepository.findByEmployeeIdOrderByAppliedAtDesc(employeeId);
    }

    public List<LeaveBalance> getBalancesForEmployee(Long employeeId, int year) {
        return leaveBalanceRepository.findByEmployeeIdAndYear(employeeId, year);
    }

    public long countPending() {
        return leaveRequestRepository.countByStatus(LeaveStatus.PENDING);
    }

    @Transactional
    public LeaveRequest submitLeaveRequest(Employee employee, LeaveRequestDto dto) {
        if (dto.getEndDate().isBefore(dto.getStartDate())) {
            throw new IllegalArgumentException("End date cannot be before start date.");
        }

        int daysRequested = (int) ChronoUnit.DAYS.between(dto.getStartDate(), dto.getEndDate()) + 1;
        int year = dto.getStartDate().getYear();

        if (dto.getLeaveType() != LeaveType.UNPAID) {
            LeaveBalance balance = leaveBalanceRepository
                    .findByEmployeeIdAndLeaveTypeAndYear(employee.getId(), dto.getLeaveType(), year)
                    .orElseThrow(() -> new IllegalStateException("No leave balance configured for " + dto.getLeaveType()));

            if (balance.getRemainingDays() < daysRequested) {
                throw new IllegalStateException("Insufficient " + dto.getLeaveType() + " leave balance. Available: "
                        + balance.getRemainingDays() + " days, requested: " + daysRequested + " days.");
            }
        }

        LeaveRequest request = new LeaveRequest();
        request.setEmployee(employee);
        request.setLeaveType(dto.getLeaveType());
        request.setStartDate(dto.getStartDate());
        request.setEndDate(dto.getEndDate());
        request.setReason(dto.getReason());
        request.setStatus(LeaveStatus.PENDING);
        return leaveRequestRepository.save(request);
    }

    @Transactional
    public LeaveRequest approveLeave(Long requestId, User approver, String remarks) {
        LeaveRequest request = leaveRequestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Leave request not found"));

        if (request.getStatus() != LeaveStatus.PENDING) {
            throw new IllegalStateException("Only pending leave requests can be approved.");
        }

        int days = request.getTotalDays();
        int year = request.getStartDate().getYear();

        if (request.getLeaveType() != LeaveType.UNPAID) {
            LeaveBalance balance = leaveBalanceRepository
                    .findByEmployeeIdAndLeaveTypeAndYear(request.getEmployee().getId(), request.getLeaveType(), year)
                    .orElseThrow(() -> new IllegalStateException("Leave balance not found"));

            if (balance.getRemainingDays() < days) {
                throw new IllegalStateException("Insufficient leave balance to approve.");
            }
            balance.setUsedDays(balance.getUsedDays() + days);
            balance.setRemainingDays(balance.getRemainingDays() - days);
            leaveBalanceRepository.save(balance);
        }

        request.setStatus(LeaveStatus.APPROVED);
        request.setApprovedBy(approver);
        request.setApprovedAt(LocalDateTime.now());
        request.setRemarks(remarks);

        if (request.getEmployee().getUser() != null) {
            notificationRepository.save(new Notification(
                    request.getEmployee().getUser(),
                    "Your " + request.getLeaveType() + " leave request (" + request.getStartDate() + " to " + request.getEndDate() + ") has been APPROVED.",
                    NotificationType.LEAVE
            ));
        }
        return leaveRequestRepository.save(request);
    }

    @Transactional
    public LeaveRequest rejectLeave(Long requestId, User approver, String remarks) {
        LeaveRequest request = leaveRequestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Leave request not found"));

        if (request.getStatus() != LeaveStatus.PENDING) {
            throw new IllegalStateException("Only pending leave requests can be rejected.");
        }

        request.setStatus(LeaveStatus.REJECTED);
        request.setApprovedBy(approver);
        request.setApprovedAt(LocalDateTime.now());
        request.setRemarks(remarks);

        if (request.getEmployee().getUser() != null) {
            notificationRepository.save(new Notification(
                    request.getEmployee().getUser(),
                    "Your " + request.getLeaveType() + " leave request has been REJECTED.",
                    NotificationType.LEAVE
            ));
        }
        return leaveRequestRepository.save(request);
    }
}
