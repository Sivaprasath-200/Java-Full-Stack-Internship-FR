package com.hr.controller;

import com.hr.dto.PerformanceReviewDto;
import com.hr.model.Employee;
import com.hr.model.User;
import com.hr.repository.EmployeeRepository;
import com.hr.repository.UserRepository;
import com.hr.service.EmployeeService;
import com.hr.service.PerformanceReviewService;
import com.hr.util.Role;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/reviews")
public class PerformanceReviewController {

    private final PerformanceReviewService reviewService;
    private final EmployeeService employeeService;
    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;

    public PerformanceReviewController(PerformanceReviewService reviewService,
                                       EmployeeService employeeService,
                                       UserRepository userRepository,
                                       EmployeeRepository employeeRepository) {
        this.reviewService = reviewService;
        this.employeeService = employeeService;
        this.userRepository = userRepository;
        this.employeeRepository = employeeRepository;
    }

    @GetMapping
    public String listReviews(Authentication auth, Model model) {
        User user = userRepository.findByEmail(auth.getName()).orElseThrow();
        if (user.getRole() == Role.ADMIN || user.getRole() == Role.HR || user.getRole() == Role.MANAGER) {
            model.addAttribute("reviews", reviewService.findAll());
            model.addAttribute("employees", employeeService.findAll());
        } else {
            Employee emp = employeeRepository.findByUserId(user.getId()).orElse(null);
            model.addAttribute("reviews", emp != null ? reviewService.findByEmployeeId(emp.getId()) : java.util.List.of());
        }
        model.addAttribute("reviewDto", new PerformanceReviewDto());
        return "reviews/list";
    }

    @PostMapping("/save")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER')")
    public String submitReview(@Valid @ModelAttribute("reviewDto") PerformanceReviewDto dto,
                               BindingResult result,
                               Authentication auth,
                               RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please complete all required review fields.");
            return "redirect:/reviews";
        }
        User reviewer = userRepository.findByEmail(auth.getName()).orElseThrow();
        reviewService.submitReview(dto, reviewer);
        redirectAttributes.addFlashAttribute("successMessage", "Performance review submitted!");
        return "redirect:/reviews";
    }
}
