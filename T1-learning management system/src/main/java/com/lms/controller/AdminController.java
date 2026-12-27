package com.lms.controller;

import com.lms.model.Category;
import com.lms.service.CourseService;
import com.lms.service.UserService;
import com.lms.util.CourseStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;
    private final CourseService courseService;

    @GetMapping("/dashboard")
    public String adminDashboard(Model model) {
        model.addAttribute("totalUsers", userService.findAllUsers().size());
        model.addAttribute("totalStudents", userService.countByRole("STUDENT"));
        model.addAttribute("totalInstructors", userService.countByRole("INSTRUCTOR"));
        model.addAttribute("totalCourses", courseService.findAll().size());
        model.addAttribute("publishedCourses", courseService.countByStatus(CourseStatus.PUBLISHED));
        model.addAttribute("categories", courseService.findAllCategories());
        model.addAttribute("courses", courseService.findAll());
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String manageUsers(Model model) {
        model.addAttribute("users", userService.findAllUsers());
        return "admin/users";
    }

    @PostMapping("/users/{id}/role")
    public String updateUserRole(@PathVariable Long id,
                                 @RequestParam String role,
                                 RedirectAttributes redirectAttributes) {
        userService.updateUserRole(id, role);
        redirectAttributes.addFlashAttribute("success", "User role updated.");
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        userService.deleteUser(id);
        redirectAttributes.addFlashAttribute("success", "User deleted.");
        return "redirect:/admin/users";
    }

    @PostMapping("/categories")
    public String createCategory(@RequestParam String name,
                                 @RequestParam(required = false) String description,
                                 @RequestParam(defaultValue = "bi-folder") String icon,
                                 RedirectAttributes redirectAttributes) {
        Category category = Category.builder()
                .name(name)
                .description(description)
                .icon(icon)
                .build();
        courseService.saveCategory(category);
        redirectAttributes.addFlashAttribute("success", "Category created!");
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/categories/{id}/delete")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        courseService.deleteCategory(id);
        redirectAttributes.addFlashAttribute("success", "Category deleted.");
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/reports")
    public String reports(Model model) {
        model.addAttribute("courses", courseService.findAll());
        model.addAttribute("totalStudents", userService.countByRole("STUDENT"));
        model.addAttribute("totalInstructors", userService.countByRole("INSTRUCTOR"));
        model.addAttribute("publishedCourses", courseService.countByStatus(CourseStatus.PUBLISHED));
        model.addAttribute("draftCourses", courseService.countByStatus(CourseStatus.DRAFT));
        return "admin/reports";
    }
}
