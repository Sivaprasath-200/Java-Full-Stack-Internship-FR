package com.lms.repository;

import com.lms.model.Quiz;
import com.lms.model.QuizQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface QuizQuestionRepository extends JpaRepository<QuizQuestion, Long> {
    List<QuizQuestion> findByQuiz(Quiz quiz);
    List<QuizQuestion> findByQuizId(Long quizId);
}
