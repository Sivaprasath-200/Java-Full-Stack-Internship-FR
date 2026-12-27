package com.lms.service;

import com.lms.dto.QuizDto;
import com.lms.model.*;
import com.lms.repository.QuizAttemptRepository;
import com.lms.repository.QuizQuestionRepository;
import com.lms.repository.QuizRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class QuizService {

    private final QuizRepository quizRepository;
    private final QuizQuestionRepository questionRepository;
    private final QuizAttemptRepository attemptRepository;
    private final CourseService courseService;

    public List<Quiz> findByCourseId(Long courseId) {
        return quizRepository.findByCourseId(courseId);
    }

    public Quiz getByIdOrThrow(Long id) {
        return quizRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Quiz not found with id: " + id));
    }

    @Transactional
    public Quiz createQuiz(QuizDto dto) {
        Course course = courseService.getByIdOrThrow(dto.getCourseId());
        Quiz quiz = Quiz.builder()
                .course(course)
                .title(dto.getTitle())
                .description(dto.getDescription())
                .passingScore(dto.getPassingScore() != null ? dto.getPassingScore() : 60)
                .timeLimit(dto.getTimeLimit() != null ? dto.getTimeLimit() : 15)
                .build();
        return quizRepository.save(quiz);
    }

    @Transactional
    public QuizQuestion addQuestion(Long quizId, String questionText, String options, String correctAnswer, Integer points) {
        Quiz quiz = getByIdOrThrow(quizId);
        QuizQuestion question = QuizQuestion.builder()
                .quiz(quiz)
                .questionText(questionText)
                .options(options)
                .correctAnswer(correctAnswer)
                .points(points != null ? points : 1)
                .build();
        return questionRepository.save(question);
    }

    @Transactional
    public QuizAttempt submitAttempt(User user, Long quizId, Map<Long, String> answers) {
        Quiz quiz = getByIdOrThrow(quizId);
        List<QuizQuestion> questions = questionRepository.findByQuizId(quizId);

        int totalPoints = 0;
        int earnedPoints = 0;

        for (QuizQuestion q : questions) {
            totalPoints += q.getPoints();
            String submitted = answers.get(q.getId());
            if (submitted != null && submitted.trim().equalsIgnoreCase(q.getCorrectAnswer().trim())) {
                earnedPoints += q.getPoints();
            }
        }

        int percentage = totalPoints > 0 ? (int) Math.round((earnedPoints * 100.0) / totalPoints) : 0;
        boolean passed = percentage >= quiz.getPassingScore();

        QuizAttempt attempt = QuizAttempt.builder()
                .user(user)
                .quiz(quiz)
                .score(percentage)
                .passed(passed)
                .build();

        return attemptRepository.save(attempt);
    }

    public List<QuizAttempt> findAttemptsByUser(Long userId) {
        return attemptRepository.findByUserIdOrderByAttemptedAtDesc(userId);
    }

    public QuizAttempt getAttemptByIdOrThrow(Long attemptId) {
        return attemptRepository.findById(attemptId)
                .orElseThrow(() -> new IllegalArgumentException("Quiz attempt not found: " + attemptId));
    }

    public boolean hasUserPassedCourseQuiz(Long userId, Long courseId) {
        List<Quiz> quizzes = quizRepository.findByCourseId(courseId);
        if (quizzes.isEmpty()) {
            return true; // No quiz required if instructor hasn't added one
        }
        return attemptRepository.existsByUserIdAndQuizCourseIdAndPassedTrue(userId, courseId);
    }
}
