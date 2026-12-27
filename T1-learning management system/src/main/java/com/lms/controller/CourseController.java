package com.lms.controller;

import com.lms.dto.CourseDto;
import com.lms.model.*;
import com.lms.repository.DiscussionRepository;
import com.lms.repository.ReviewRepository;
import com.lms.service.*;
import com.lms.util.CourseStatus;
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
import java.util.List;

@Controller
@RequestMapping("/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;
    private final LessonService lessonService;
    private final QuizService quizService;
    private final EnrollmentService enrollmentService;
    private final UserService userService;
    private final ReviewRepository reviewRepository;
    private final DiscussionRepository discussionRepository;

    @GetMapping
    public String listCourses(@RequestParam(required = false) Long categoryId,
                              @RequestParam(required = false) String level,
                              @RequestParam(required = false) String keyword,
                              Model model) {
        List<Course> courses = courseService.searchPublished(categoryId, level, keyword);
        model.addAttribute("courses", courses);
        model.addAttribute("categories", courseService.findAllCategories());
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("selectedLevel", level);
        model.addAttribute("keyword", keyword);
        return "courses/list";
    }

    @GetMapping("/{id}")
    public String courseDetail(@PathVariable Long id, Authentication auth, Model model) {
        Course course = courseService.getByIdOrThrow(id);
        model.addAttribute("course", course);
        model.addAttribute("lessons", lessonService.findByCourseId(id));
        model.addAttribute("quizzes", quizService.findByCourseId(id));
        model.addAttribute("reviews", reviewRepository.findByCourseIdOrderByCreatedAtDesc(id));
        model.addAttribute("discussions", discussionRepository.findByCourseIdOrderByCreatedAtDesc(id));

        boolean enrolled = false;
        if (auth != null && auth.isAuthenticated()) {
            User user = userService.getByEmailOrThrow(auth.getName());
            enrolled = enrollmentService.isEnrolled(user.getId(), id);
            model.addAttribute("currentUser", user);
        }
        model.addAttribute("enrolled", enrolled);
        return "courses/detail";
    }

    @GetMapping("/create")
    public String createCourseForm(Model model) {
        model.addAttribute("courseDto", new CourseDto());
        model.addAttribute("categories", courseService.findAllCategories());
        model.addAttribute("statuses", CourseStatus.values());
        return "courses/create";
    }

    @PostMapping("/create")
    public String createCourse(@Valid @ModelAttribute("courseDto") CourseDto dto,
                               BindingResult result,
                               @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                               Authentication auth,
                               RedirectAttributes redirectAttributes,
                               Model model) throws IOException {
        if (result.hasErrors()) {
            model.addAttribute("categories", courseService.findAllCategories());
            model.addAttribute("statuses", CourseStatus.values());
            return "courses/create";
        }
        User instructor = userService.getByEmailOrThrow(auth.getName());
        Course created = courseService.createCourse(dto, instructor, imageFile);
        redirectAttributes.addFlashAttribute("success", "Course created successfully!");
        return "redirect:/courses/" + created.getId();
    }

    @GetMapping("/{id}/edit")
    public String editCourseForm(@PathVariable Long id, Model model) {
        Course course = courseService.getByIdOrThrow(id);
        CourseDto dto = CourseDto.builder()
                .id(course.getId())
                .title(course.getTitle())
                .description(course.getDescription())
                .categoryId(course.getCategory() != null ? course.getCategory().getId() : null)
                .level(course.getLevel())
                .price(course.getPrice())
                .image(course.getImage())
                .status(course.getStatus())
                .build();
        model.addAttribute("courseDto", dto);
        model.addAttribute("categories", courseService.findAllCategories());
        model.addAttribute("statuses", CourseStatus.values());
        return "courses/edit";
    }

    @PostMapping("/{id}/edit")
    public String updateCourse(@PathVariable Long id,
                               @Valid @ModelAttribute("courseDto") CourseDto dto,
                               BindingResult result,
                               @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                               RedirectAttributes redirectAttributes,
                               Model model) throws IOException {
        if (result.hasErrors()) {
            model.addAttribute("categories", courseService.findAllCategories());
            model.addAttribute("statuses", CourseStatus.values());
            return "courses/edit";
        }
        courseService.updateCourse(id, dto, imageFile);
        redirectAttributes.addFlashAttribute("success", "Course updated successfully!");
        return "redirect:/courses/" + id;
    }

    @PostMapping("/{id}/delete")
    public String deleteCourse(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        courseService.deleteCourse(id);
        redirectAttributes.addFlashAttribute("success", "Course deleted.");
        return "redirect:/dashboard";
    }

    @PostMapping("/{id}/reviews")
    public String addReview(@PathVariable Long id,
                            @RequestParam Integer rating,
                            @RequestParam String comment,
                            Authentication auth,
                            RedirectAttributes redirectAttributes) {
        User user = userService.getByEmailOrThrow(auth.getName());
        Course course = courseService.getByIdOrThrow(id);
        Review review = Review.builder()
                .user(user)
                .course(course)
                .rating(rating)
                .comment(comment)
                .build();
        reviewRepository.save(review);
        redirectAttributes.addFlashAttribute("success", "Review submitted!");
        return "redirect:/courses/" + id;
    }

    @PostMapping("/{id}/discussions")
    public String addDiscussion(@PathVariable Long id,
                                @RequestParam String title,
                                @RequestParam String content,
                                Authentication auth,
                                RedirectAttributes redirectAttributes) {
        User user = userService.getByEmailOrThrow(auth.getName());
        Course course = courseService.getByIdOrThrow(id);
        Discussion discussion = Discussion.builder()
                .user(user)
                .course(course)
                .title(title)
                .content(content)
                .build();
        discussionRepository.save(discussion);
        redirectAttributes.addFlashAttribute("success", "Discussion posted!");
        return "redirect:/courses/" + id;
    }
}
