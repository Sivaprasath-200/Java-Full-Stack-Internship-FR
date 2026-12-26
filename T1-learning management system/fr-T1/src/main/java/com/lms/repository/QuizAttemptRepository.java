package com.lms.repository;

import com.lms.model.Quiz;
import com.lms.model.QuizAttempt;
import com.lms.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {
    List<QuizAttempt> findByUserOrderByAttemptedAtDesc(User user);
    List<QuizAttempt> findByUserAndQuiz(User user, Quiz quiz);
    boolean existsByUserAndQuizCourseIdAndPassedTrue(User user, Long courseId);
}
