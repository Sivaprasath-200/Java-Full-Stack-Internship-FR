package com.hr.controller;

import com.hr.dto.PayrollDto;
import com.hr.model.Employee;
import com.hr.model.User;
import com.hr.repository.EmployeeRepository;
import com.hr.repository.UserRepository;
import com.hr.service.EmployeeService;
import com.hr.service.PayrollService;
import com.hr.util.PaymentMethod;
import com.hr.util.Role;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/payroll")
public class PayrollController {

    private final PayrollService payrollService;
    private final EmployeeService employeeService;
    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;

    public PayrollController(PayrollService payrollService,
                             EmployeeService employeeService,
                             UserRepository userRepository,
                             EmployeeRepository employeeRepository) {
        this.payrollService = payrollService;
        this.employeeService = employeeService;
        this.userRepository = userRepository;
        this.employeeRepository = employeeRepository;
    }

    @GetMapping
    public String listPayroll(Authentication auth, Model model) {
        User user = userRepository.findByEmail(auth.getName()).orElseThrow();
        if (user.getRole() == Role.ADMIN || user.getRole() == Role.HR) {
            model.addAttribute("payrolls", payrollService.findAll());
            model.addAttribute("employees", employeeService.findAll());
        } else {
            Employee emp = employeeRepository.findByUserId(user.getId()).orElse(null);
            model.addAttribute("payrolls", emp != null ? payrollService.findByEmployeeId(emp.getId()) : java.util.List.of());
        }
        model.addAttribute("payrollDto", new PayrollDto());
        model.addAttribute("paymentMethods", PaymentMethod.values());
        return "payroll/list";
    }

    @PostMapping("/generate")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public String generatePayroll(@Valid @ModelAttribute("payrollDto") PayrollDto dto,
                                  BindingResult result,
                                  RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please fill in all required payroll fields.");
            return "redirect:/payroll";
        }
        payrollService.generatePayroll(dto);
        redirectAttributes.addFlashAttribute("successMessage", "Payroll generated successfully!");
        return "redirect:/payroll";
    }

    @GetMapping("/payslip/{id}")
    public ResponseEntity<byte[]> downloadPayslip(@PathVariable Long id) {
        byte[] pdfBytes = payrollService.generatePayslipPdf(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=payslip_" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }
}
