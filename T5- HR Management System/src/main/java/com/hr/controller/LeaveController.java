package com.hr.controller;

import com.hr.dto.LeaveRequestDto;
import com.hr.model.Employee;
import com.hr.model.User;
import com.hr.repository.EmployeeRepository;
import com.hr.repository.UserRepository;
import com.hr.service.LeaveService;
import com.hr.util.LeaveType;
import com.hr.util.Role;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/leaves")
public class LeaveController {

    private final LeaveService leaveService;
    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;

    public LeaveController(LeaveService leaveService,
                           UserRepository userRepository,
                           EmployeeRepository employeeRepository) {
        this.leaveService = leaveService;
        this.userRepository = userRepository;
        this.employeeRepository = employeeRepository;
    }

    @GetMapping
    public String listLeaves(Authentication auth, Model model) {
        User user = userRepository.findByEmail(auth.getName()).orElseThrow();
        if (user.getRole() == Role.ADMIN || user.getRole() == Role.HR || user.getRole() == Role.MANAGER) {
            model.addAttribute("leaves", leaveService.findAll());
        } else {
            Employee emp = employeeRepository.findByUserId(user.getId()).orElse(null);
            model.addAttribute("leaves", emp != null ? leaveService.findByEmployeeId(emp.getId()) : java.util.List.of());
            if (emp != null) {
                model.addAttribute("balances", leaveService.getBalancesForEmployee(emp.getId(), LocalDate.now().getYear()));
            }
        }
        model.addAttribute("leaveDto", new LeaveRequestDto());
        model.addAttribute("leaveTypes", LeaveType.values());
        return "leaves/list";
    }

    @PostMapping("/apply")
    public String applyLeave(@Valid @ModelAttribute("leaveDto") LeaveRequestDto dto,
                             BindingResult result,
                             Authentication auth,
                             RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please fill in all required leave fields.");
            return "redirect:/leaves";
        }
        try {
            User user = userRepository.findByEmail(auth.getName()).orElseThrow();
            Employee emp = employeeRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new IllegalStateException("No employee profile linked to your account."));
            leaveService.submitLeaveRequest(emp, dto);
            redirectAttributes.addFlashAttribute("successMessage", "Leave request submitted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/leaves";
    }

    @PostMapping("/approve/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER')")
    public String approveLeave(@PathVariable Long id,
                               @RequestParam(required = false) String remarks,
                               Authentication auth,
                               RedirectAttributes redirectAttributes) {
        try {
            User approver = userRepository.findByEmail(auth.getName()).orElseThrow();
            leaveService.approveLeave(id, approver, remarks);
            redirectAttributes.addFlashAttribute("successMessage", "Leave request approved.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/leaves";
    }

    @PostMapping("/reject/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER')")
    public String rejectLeave(@PathVariable Long id,
                              @RequestParam(required = false) String remarks,
                              Authentication auth,
                              RedirectAttributes redirectAttributes) {
        try {
            User approver = userRepository.findByEmail(auth.getName()).orElseThrow();
            leaveService.rejectLeave(id, approver, remarks);
            redirectAttributes.addFlashAttribute("successMessage", "Leave request rejected.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/leaves";
    }
}
