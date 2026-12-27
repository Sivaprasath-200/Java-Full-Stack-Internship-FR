package com.lms.controller;

import com.lms.dto.LessonDto;
import com.lms.model.Course;
import com.lms.model.Enrollment;
import com.lms.model.Lesson;
import com.lms.model.User;
import com.lms.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/lessons")
@RequiredArgsConstructor
public class LessonController {

    private final LessonService lessonService;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final ProgressService progressService;
    private final UserService userService;

    @GetMapping("/course/{courseId}")
    public String listLessons(@PathVariable Long courseId, Model model) {
        Course course = courseService.getByIdOrThrow(courseId);
        model.addAttribute("course", course);
        model.addAttribute("lessons", lessonService.findByCourseId(courseId));
        return "lessons/list";
    }

    @GetMapping("/create/{courseId}")
    public String createLessonForm(@PathVariable Long courseId, Model model) {
        Course course = courseService.getByIdOrThrow(courseId);
        LessonDto dto = LessonDto.builder().courseId(courseId).lessonOrder(1).isFree(false).build();
        model.addAttribute("lessonDto", dto);
        model.addAttribute("course", course);
        model.addAttribute("isEdit", false);
        return "lessons/form";
    }

    @PostMapping("/create/{courseId}")
    public String createLesson(@PathVariable Long courseId,
                               @Valid @ModelAttribute("lessonDto") LessonDto dto,
                               BindingResult result,
                               @RequestParam(value = "videoFile", required = false) MultipartFile videoFile,
                               RedirectAttributes redirectAttributes,
                               Model model) throws IOException {
        dto.setCourseId(courseId);
        if (result.hasErrors()) {
            model.addAttribute("course", courseService.getByIdOrThrow(courseId));
            model.addAttribute("isEdit", false);
            return "lessons/form";
        }
        lessonService.createLesson(dto, videoFile);
        redirectAttributes.addFlashAttribute("success", "Lesson added successfully!");
        return "redirect:/lessons/course/" + courseId;
    }

    @GetMapping("/{id}/edit")
    public String editLessonForm(@PathVariable Long id, Model model) {
        Lesson lesson = lessonService.getByIdOrThrow(id);
        LessonDto dto = LessonDto.builder()
                .id(lesson.getId())
                .courseId(lesson.getCourse().getId())
                .title(lesson.getTitle())
                .description(lesson.getDescription())
                .videoUrl(lesson.getVideoUrl())
                .duration(lesson.getDuration())
                .lessonOrder(lesson.getLessonOrder())
                .isFree(lesson.getIsFree())
                .build();
        model.addAttribute("lessonDto", dto);
        model.addAttribute("course", lesson.getCourse());
        model.addAttribute("isEdit", true);
        return "lessons/form";
    }

    @PostMapping("/{id}/edit")
    public String updateLesson(@PathVariable Long id,
                               @Valid @ModelAttribute("lessonDto") LessonDto dto,
                               BindingResult result,
                               @RequestParam(value = "videoFile", required = false) MultipartFile videoFile,
                               RedirectAttributes redirectAttributes,
                               Model model) throws IOException {
        Lesson existing = lessonService.getByIdOrThrow(id);
        if (result.hasErrors()) {
            model.addAttribute("course", existing.getCourse());
            model.addAttribute("isEdit", true);
            return "lessons/form";
        }
        lessonService.updateLesson(id, dto, videoFile);
        redirectAttributes.addFlashAttribute("success", "Lesson updated!");
        return "redirect:/lessons/course/" + existing.getCourse().getId();
    }

    @PostMapping("/{id}/delete")
    public String deleteLesson(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Lesson lesson = lessonService.getByIdOrThrow(id);
        Long courseId = lesson.getCourse().getId();
        lessonService.deleteLesson(id);
        redirectAttributes.addFlashAttribute("success", "Lesson deleted.");
        return "redirect:/lessons/course/" + courseId;
    }

    @GetMapping("/{id}/view")
    public String viewLesson(@PathVariable Long id, Authentication auth, Model model) {
        Lesson lesson = lessonService.getByIdOrThrow(id);
        Course course = lesson.getCourse();
        List<Lesson> allLessons = lessonService.findByCourseId(course.getId());

        List<Long> completedIds = Collections.emptyList();
        boolean enrolled = false;
        if (auth != null && auth.isAuthenticated()) {
            User user = userService.getByEmailOrThrow(auth.getName());
            var enrollmentOpt = enrollmentService.findByUserAndCourse(user.getId(), course.getId());
            if (enrollmentOpt.isPresent()) {
                enrolled = true;
                Enrollment enrollment = enrollmentOpt.get();
                completedIds = progressService.getCompletedLessonIds(enrollment.getId());
                model.addAttribute("enrollment", enrollment);
            }
        }

        model.addAttribute("lesson", lesson);
        model.addAttribute("course", course);
        model.addAttribute("lessons", allLessons);
        model.addAttribute("completedIds", completedIds);
        model.addAttribute("enrolled", enrolled);
        return "lessons/view";
    }
}
