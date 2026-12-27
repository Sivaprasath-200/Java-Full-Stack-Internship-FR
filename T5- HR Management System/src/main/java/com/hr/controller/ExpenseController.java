package com.hr.controller;

import com.hr.model.Employee;
import com.hr.model.Expense;
import com.hr.model.User;
import com.hr.repository.EmployeeRepository;
import com.hr.repository.ExpenseRepository;
import com.hr.repository.UserRepository;
import com.hr.util.ExpenseStatus;
import com.hr.util.Role;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/expenses")
public class ExpenseController {

    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;

    public ExpenseController(ExpenseRepository expenseRepository,
                             UserRepository userRepository,
                             EmployeeRepository employeeRepository) {
        this.expenseRepository = expenseRepository;
        this.userRepository = userRepository;
        this.employeeRepository = employeeRepository;
    }

    @GetMapping
    public String listExpenses(Authentication auth, Model model) {
        User user = userRepository.findByEmail(auth.getName()).orElseThrow();
        if (user.getRole() == Role.ADMIN || user.getRole() == Role.HR) {
            model.addAttribute("expenses", expenseRepository.findAllByOrderByDateDesc());
        } else {
            Employee emp = employeeRepository.findByUserId(user.getId()).orElse(null);
            model.addAttribute("expenses", emp != null ? expenseRepository.findByEmployeeIdOrderByDateDesc(emp.getId()) : java.util.List.of());
        }
        return "expenses/list";
    }

    @PostMapping("/submit")
    public String submitExpense(@RequestParam String category,
                                @RequestParam String description,
                                @RequestParam BigDecimal amount,
                                @RequestParam LocalDate date,
                                Authentication auth,
                                RedirectAttributes redirectAttributes) {
        User user = userRepository.findByEmail(auth.getName()).orElseThrow();
        Employee emp = employeeRepository.findByUserId(user.getId())
                .orElseThrow(() -> new IllegalStateException("No employee profile linked."));
        Expense exp = new Expense();
        exp.setEmployee(emp);
        exp.setCategory(category);
        exp.setDescription(description);
        exp.setAmount(amount);
        exp.setDate(date);
        exp.setStatus(ExpenseStatus.PENDING);
        expenseRepository.save(exp);
        redirectAttributes.addFlashAttribute("successMessage", "Expense claim submitted!");
        return "redirect:/expenses";
    }

    @PostMapping("/approve/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public String approveExpense(@PathVariable Long id, Authentication auth, RedirectAttributes redirectAttributes) {
        User approver = userRepository.findByEmail(auth.getName()).orElseThrow();
        Expense exp = expenseRepository.findById(id).orElseThrow();
        exp.setStatus(ExpenseStatus.APPROVED);
        exp.setApprovedBy(approver);
        exp.setApprovedAt(LocalDateTime.now());
        expenseRepository.save(exp);
        redirectAttributes.addFlashAttribute("successMessage", "Expense approved.");
        return "redirect:/expenses";
    }
}
