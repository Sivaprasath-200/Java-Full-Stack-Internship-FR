package com.lms.controller;

import com.lms.model.Enrollment;
import com.lms.model.User;
import com.lms.service.EnrollmentService;
import com.lms.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService enrollmentService;
    private final UserService userService;

    @GetMapping
    public String myEnrollments(Authentication auth, Model model) {
        User student = userService.getByEmailOrThrow(auth.getName());
        List<Enrollment> enrollments = enrollmentService.findByUser(student.getId());
        model.addAttribute("enrollments", enrollments);
        return "enrollments/list";
    }

    @PostMapping("/enroll/{courseId}")
    public String enroll(@PathVariable Long courseId,
                         Authentication auth,
                         RedirectAttributes redirectAttributes) {
        User student = userService.getByEmailOrThrow(auth.getName());
        try {
            enrollmentService.enrollStudent(student, courseId);
            redirectAttributes.addFlashAttribute("success", "Enrolled successfully!");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/courses/" + courseId;
    }
}
