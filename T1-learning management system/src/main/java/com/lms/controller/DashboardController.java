package com.lms.controller;

import com.lms.model.Course;
import com.lms.model.User;
import com.lms.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final UserService userService;
    private final EnrollmentService enrollmentService;
    private final QuizService quizService;
    private final CertificateService certificateService;
    private final CourseService courseService;
    private final LessonService lessonService;

    @GetMapping("/dashboard")
    public String routeDashboard(Authentication auth) {
        User user = userService.getByEmailOrThrow(auth.getName());
        return switch (user.getRole().toUpperCase()) {
            case "ADMIN" -> "redirect:/admin/dashboard";
            case "INSTRUCTOR" -> "redirect:/dashboard/instructor";
            default -> "redirect:/dashboard/student";
        };
    }

    @GetMapping("/dashboard/student")
    public String studentDashboard(Authentication auth, Model model) {
        User student = userService.getByEmailOrThrow(auth.getName());
        model.addAttribute("student", student);
        model.addAttribute("enrollments", enrollmentService.findByUser(student.getId()));
        model.addAttribute("quizAttempts", quizService.findAttemptsByUser(student.getId()));
        model.addAttribute("certificates", certificateService.findByUser(student.getId()));
        return "dashboard/student";
    }

    @GetMapping("/dashboard/instructor")
    public String instructorDashboard(Authentication auth, Model model) {
        User instructor = userService.getByEmailOrThrow(auth.getName());
        List<Course> courses = courseService.findByInstructor(instructor.getId());
        long totalCourses = courseService.countByInstructor(instructor.getId());
        long totalEnrollments = enrollmentService.countByInstructor(instructor.getId());
        long totalLessons = lessonService.countByInstructor(instructor.getId());
        long completedEnrollments = enrollmentService.countCompletedByInstructor(instructor.getId());
        double completionRate = totalEnrollments > 0
                ? Math.round(((completedEnrollments * 100.0) / totalEnrollments) * 10.0) / 10.0
                : 0.0;

        model.addAttribute("instructor", instructor);
        model.addAttribute("courses", courses);
        model.addAttribute("totalCourses", totalCourses);
        model.addAttribute("totalEnrollments", totalEnrollments);
        model.addAttribute("totalLessons", totalLessons);
        model.addAttribute("completionRate", completionRate);
        return "dashboard/instructor";
    }
}
