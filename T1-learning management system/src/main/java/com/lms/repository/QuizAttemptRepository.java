package com.lms.repository;

import com.lms.model.QuizAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {
    List<QuizAttempt> findByUserIdOrderByAttemptedAtDesc(Long userId);
    List<QuizAttempt> findByUserIdAndQuizIdOrderByAttemptedAtDesc(Long userId, Long quizId);
    boolean existsByUserIdAndQuizCourseIdAndPassedTrue(Long userId, Long courseId);
    boolean existsByUserIdAndQuizIdAndPassedTrue(Long userId, Long quizId);
}
