package com.hr.service;

import com.hr.model.Attendance;
import com.hr.model.Employee;
import com.hr.repository.AttendanceRepository;
import com.hr.util.AttendanceStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;

    public AttendanceService(AttendanceRepository attendanceRepository) {
        this.attendanceRepository = attendanceRepository;
    }

    public List<Attendance> findAll() {
        return attendanceRepository.findAllByOrderByDateDesc();
    }

    public List<Attendance> findByEmployeeId(Long employeeId) {
        return attendanceRepository.findByEmployeeIdOrderByDateDesc(employeeId);
    }

    @Transactional
    public Attendance checkIn(Employee employee) {
        LocalDate today = LocalDate.now();
        if (attendanceRepository.findByEmployeeIdAndDate(employee.getId(), today).isPresent()) {
            throw new IllegalStateException("You have already checked in today.");
        }
        LocalTime now = LocalTime.now();
        Attendance att = new Attendance();
        att.setEmployee(employee);
        att.setDate(today);
        att.setCheckIn(now);
        att.setStatus(now.isAfter(LocalTime.of(9, 30)) ? AttendanceStatus.LATE : AttendanceStatus.PRESENT);
        return attendanceRepository.save(att);
    }

    @Transactional
    public Attendance checkOut(Employee employee) {
        LocalDate today = LocalDate.now();
        Attendance att = attendanceRepository.findByEmployeeIdAndDate(employee.getId(), today)
                .orElseThrow(() -> new IllegalStateException("No check-in record found for today."));
        if (att.getCheckOut() != null) {
            throw new IllegalStateException("You have already checked out today.");
        }
        LocalTime now = LocalTime.now();
        att.setCheckOut(now);
        long minutes = Duration.between(att.getCheckIn(), now).toMinutes();
        double hours = minutes / 60.0;
        att.setOvertimeHours(hours > 8.0 ? Math.round((hours - 8.0) * 100.0) / 100.0 : 0.0);
        return attendanceRepository.save(att);
    }
}
