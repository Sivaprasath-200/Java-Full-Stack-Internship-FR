package com.lms.controller;

import com.lms.model.Certificate;
import com.lms.model.Course;
import com.lms.model.User;
import com.lms.service.CertificateService;
import com.lms.service.CourseService;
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

@Controller
@RequestMapping("/certificates")
@RequiredArgsConstructor
public class CertificateController {

    private final CertificateService certificateService;
    private final CourseService courseService;
    private final UserService userService;

    @PostMapping("/generate/{courseId}")
    public String generateCertificate(@PathVariable Long courseId,
                                      Authentication auth,
                                      RedirectAttributes redirectAttributes) {
        User student = userService.getByEmailOrThrow(auth.getName());
        Course course = courseService.getByIdOrThrow(courseId);
        try {
            Certificate cert = certificateService.generateCertificateIfEligible(student, course);
            return "redirect:/certificates/" + cert.getId();
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/progress/course/" + courseId;
        }
    }

    @GetMapping("/{id}")
    public String viewCertificate(@PathVariable Long id, Model model) {
        Certificate certificate = certificateService.getByIdOrThrow(id);
        model.addAttribute("certificate", certificate);
        return "certificates/view";
    }
}
