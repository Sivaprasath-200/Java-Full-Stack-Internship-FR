package com.hr.controller;

import com.hr.model.Employee;
import com.hr.model.User;
import com.hr.repository.EmployeeRepository;
import com.hr.repository.UserRepository;
import com.hr.service.AttendanceService;
import com.hr.util.Role;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;
    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;

    public AttendanceController(AttendanceService attendanceService,
                                UserRepository userRepository,
                                EmployeeRepository employeeRepository) {
        this.attendanceService = attendanceService;
        this.userRepository = userRepository;
        this.employeeRepository = employeeRepository;
    }

    @GetMapping
    public String listAttendance(Authentication auth, Model model) {
        User user = userRepository.findByEmail(auth.getName()).orElseThrow();
        if (user.getRole() == Role.ADMIN || user.getRole() == Role.HR) {
            model.addAttribute("attendances", attendanceService.findAll());
        } else {
            Employee emp = employeeRepository.findByUserId(user.getId()).orElse(null);
            model.addAttribute("attendances", emp != null ? attendanceService.findByEmployeeId(emp.getId()) : java.util.List.of());
        }
        return "attendance/list";
    }

    @PostMapping("/check-in")
    public String checkIn(Authentication auth, RedirectAttributes redirectAttributes) {
        try {
            User user = userRepository.findByEmail(auth.getName()).orElseThrow();
            Employee emp = employeeRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new IllegalStateException("No employee profile linked."));
            attendanceService.checkIn(emp);
            redirectAttributes.addFlashAttribute("successMessage", "Checked in successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/attendance";
    }

    @PostMapping("/check-out")
    public String checkOut(Authentication auth, RedirectAttributes redirectAttributes) {
        try {
            User user = userRepository.findByEmail(auth.getName()).orElseThrow();
            Employee emp = employeeRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new IllegalStateException("No employee profile linked."));
            attendanceService.checkOut(emp);
            redirectAttributes.addFlashAttribute("successMessage", "Checked out successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/attendance";
    }
}
