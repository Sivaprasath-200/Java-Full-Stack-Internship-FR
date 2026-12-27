package com.hr.controller;

import com.hr.dto.DepartmentDto;
import com.hr.model.Department;
import com.hr.service.DepartmentService;
import com.hr.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/departments")
@PreAuthorize("hasAnyRole('ADMIN', 'HR')")
public class DepartmentController {

    private final DepartmentService departmentService;
    private final EmployeeService employeeService;

    public DepartmentController(DepartmentService departmentService, EmployeeService employeeService) {
        this.departmentService = departmentService;
        this.employeeService = employeeService;
    }

    @GetMapping
    public String listDepartments(Model model) {
        model.addAttribute("departments", departmentService.findAll());
        return "departments/list";
    }

    @GetMapping("/new")
    public String newDepartmentForm(Model model) {
        model.addAttribute("departmentDto", new DepartmentDto());
        model.addAttribute("employees", employeeService.findAll());
        return "departments/form";
    }

    @GetMapping("/edit/{id}")
    public String editDepartmentForm(@PathVariable Long id, Model model) {
        Department dept = departmentService.findById(id);
        model.addAttribute("departmentDto", departmentService.toDto(dept));
        model.addAttribute("employees", employeeService.findAll());
        return "departments/form";
    }

    @PostMapping("/save")
    public String saveDepartment(@Valid @ModelAttribute("departmentDto") DepartmentDto dto,
                                 BindingResult result,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("employees", employeeService.findAll());
            return "departments/form";
        }
        departmentService.saveFromDto(dto);
        redirectAttributes.addFlashAttribute("successMessage", "Department saved successfully!");
        return "redirect:/departments";
    }

    @GetMapping("/delete/{id}")
    public String deleteDepartment(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        departmentService.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Department deleted successfully!");
        return "redirect:/departments";
    }
}
