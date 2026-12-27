package com.lms.controller;

import com.lms.dto.QuizDto;
import com.lms.model.Course;
import com.lms.model.Quiz;
import com.lms.model.QuizAttempt;
import com.lms.model.User;
import com.lms.service.CourseService;
import com.lms.service.QuizService;
import com.lms.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/quizzes")
@RequiredArgsConstructor
public class QuizController {

    private final QuizService quizService;
    private final CourseService courseService;
    private final UserService userService;

    @GetMapping("/course/{courseId}")
    public String listQuizzes(@PathVariable Long courseId, Model model) {
        Course course = courseService.getByIdOrThrow(courseId);
        model.addAttribute("course", course);
        model.addAttribute("quizzes", quizService.findByCourseId(courseId));
        model.addAttribute("quizDto", QuizDto.builder().courseId(courseId).passingScore(60).timeLimit(15).build());
        return "quizzes/list";
    }

    @PostMapping("/create/{courseId}")
    public String createQuiz(@PathVariable Long courseId,
                             @Valid @ModelAttribute("quizDto") QuizDto dto,
                             BindingResult result,
                             RedirectAttributes redirectAttributes) {
        dto.setCourseId(courseId);
        if (!result.hasErrors()) {
            quizService.createQuiz(dto);
            redirectAttributes.addFlashAttribute("success", "Quiz created!");
        }
        return "redirect:/quizzes/course/" + courseId;
    }

    @PostMapping("/{quizId}/questions")
    public String addQuestion(@PathVariable Long quizId,
                              @RequestParam String questionText,
                              @RequestParam String options,
                              @RequestParam String correctAnswer,
                              @RequestParam(defaultValue = "1") Integer points,
                              RedirectAttributes redirectAttributes) {
        Quiz quiz = quizService.getByIdOrThrow(quizId);
        quizService.addQuestion(quizId, questionText, options, correctAnswer, points);
        redirectAttributes.addFlashAttribute("success", "Question added!");
        return "redirect:/quizzes/course/" + quiz.getCourse().getId();
    }

    @GetMapping("/{id}/attempt")
    public String attemptQuiz(@PathVariable Long id, Model model) {
        Quiz quiz = quizService.getByIdOrThrow(id);
        model.addAttribute("quiz", quiz);
        return "quizzes/attempt";
    }

    @PostMapping("/{id}/submit")
    public String submitQuiz(@PathVariable Long id,
                             @RequestParam Map<String, String> allParams,
                             Authentication auth) {
        User user = userService.getByEmailOrThrow(auth.getName());
        Map<Long, String> answers = new HashMap<>();
        for (Map.Entry<String, String> entry : allParams.entrySet()) {
            if (entry.getKey().startsWith("question_")) {
                Long qId = Long.parseLong(entry.getKey().replace("question_", ""));
                answers.put(qId, entry.getValue());
            }
        }
        QuizAttempt attempt = quizService.submitAttempt(user, id, answers);
        return "redirect:/quizzes/result/" + attempt.getId();
    }

    @GetMapping("/result/{attemptId}")
    public String quizResult(@PathVariable Long attemptId, Model model) {
        QuizAttempt attempt = quizService.getAttemptByIdOrThrow(attemptId);
        model.addAttribute("attempt", attempt);
        return "quizzes/result";
    }
}
