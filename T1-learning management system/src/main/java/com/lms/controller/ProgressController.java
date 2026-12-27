package com.lms.controller;

import com.lms.model.Course;
import com.lms.model.Enrollment;
import com.lms.model.User;
import com.lms.service.*;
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
@RequestMapping("/progress")
@RequiredArgsConstructor
public class ProgressController {

    private final ProgressService progressService;
    private final EnrollmentService enrollmentService;
    private final CourseService courseService;
    private final LessonService lessonService;
    private final QuizService quizService;
    private final UserService userService;

    @GetMapping("/course/{courseId}")
    public String courseProgress(@PathVariable Long courseId, Authentication auth, Model model) {
        User student = userService.getByEmailOrThrow(auth.getName());
        Course course = courseService.getByIdOrThrow(courseId);
        Enrollment enrollment = enrollmentService.findByUserAndCourse(student.getId(), courseId)
                .orElseThrow(() -> new IllegalStateException("Not enrolled in this course."));

        model.addAttribute("course", course);
        model.addAttribute("enrollment", enrollment);
        model.addAttribute("progressStatus", progressService.getProgressStatus(enrollment));
        model.addAttribute("lessons", lessonService.findByCourseId(courseId));
        model.addAttribute("completedIds", progressService.getCompletedLessonIds(enrollment.getId()));
        model.addAttribute("quizPassed", quizService.hasUserPassedCourseQuiz(student.getId(), courseId));
        return "enrollments/progress";
    }

    @PostMapping("/lesson/{lessonId}/complete")
    public String completeLesson(@PathVariable Long lessonId,
                                 Authentication auth,
                                 RedirectAttributes redirectAttributes) {
        User student = userService.getByEmailOrThrow(auth.getName());
        Enrollment enrollment = progressService.markLessonCompleted(student, lessonId);
        redirectAttributes.addFlashAttribute("success",
                "Lesson marked as completed! Course progress: " + enrollment.getProgress() + "%");
        return "redirect:/lessons/" + lessonId + "/view";
    }
}
