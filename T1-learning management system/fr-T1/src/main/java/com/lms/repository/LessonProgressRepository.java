package com.lms.repository;

import com.lms.model.Lesson;
import com.lms.model.LessonProgress;
import com.lms.model.User;
import com.lms.util.ProgressStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface LessonProgressRepository extends JpaRepository<LessonProgress, Long> {
    Optional<LessonProgress> findByUserAndLesson(User user, Lesson lesson);
    List<LessonProgress> findByUserAndLessonCourseId(User user, Long courseId);
    long countByUserAndLessonCourseIdAndStatus(User user, Long courseId, ProgressStatus status);
}
