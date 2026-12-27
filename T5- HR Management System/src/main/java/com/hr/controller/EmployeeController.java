package com.hr.controller;

import com.hr.dto.EmployeeDto;
import com.hr.model.Employee;
import com.hr.service.DepartmentService;
import com.hr.service.EmployeeService;
import com.hr.util.EmployeeStatus;
import com.hr.util.Gender;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeService employeeService;
    private final DepartmentService departmentService;

    public EmployeeController(EmployeeService employeeService, DepartmentService departmentService) {
        this.employeeService = employeeService;
        this.departmentService = departmentService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HR', 'MANAGER')")
    public String listEmployees(@RequestParam(required = false) String keyword, Model model) {
        model.addAttribute("employees", employeeService.search(keyword));
        model.addAttribute("keyword", keyword);
        return "employees/list";
    }

    @GetMapping("/new")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public String newEmployeeForm(Model model) {
        model.addAttribute("employeeDto", new EmployeeDto());
        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("genders", Gender.values());
        model.addAttribute("statuses", EmployeeStatus.values());
        return "employees/form";
    }

    @GetMapping("/edit/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public String editEmployeeForm(@PathVariable Long id, Model model) {
        Employee emp = employeeService.findById(id);
        model.addAttribute("employeeDto", employeeService.toDto(emp));
        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("genders", Gender.values());
        model.addAttribute("statuses", EmployeeStatus.values());
        return "employees/form";
    }

    @PostMapping("/save")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public String saveEmployee(@Valid @ModelAttribute("employeeDto") EmployeeDto dto,
                               BindingResult result,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("departments", departmentService.findAll());
            model.addAttribute("genders", Gender.values());
            model.addAttribute("statuses", EmployeeStatus.values());
            return "employees/form";
        }
        employeeService.saveFromDto(dto);
        redirectAttributes.addFlashAttribute("successMessage", "Employee saved successfully!");
        return "redirect:/employees";
    }

    @GetMapping("/delete/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public String deleteEmployee(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        employeeService.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Employee deleted successfully!");
        return "redirect:/employees";
    }
}
