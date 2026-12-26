package com.lms.repository;

import com.lms.model.LessonCompletion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LessonCompletionRepository extends JpaRepository<LessonCompletion, Long> {
    Optional<LessonCompletion> findByUserIdAndLessonId(Long userId, Long lessonId);
    boolean existsByUserIdAndLessonId(Long userId, Long lessonId);

    @Query("SELECT lc FROM LessonCompletion lc WHERE lc.user.id = :userId AND lc.lesson.course.id = :courseId")
    List<LessonCompletion> findByUserIdAndCourseId(@Param("userId") Long userId, @Param("courseId") Long courseId);

    @Query("SELECT COUNT(lc) FROM LessonCompletion lc WHERE lc.user.id = :userId AND lc.lesson.course.id = :courseId")
    long countByUserIdAndCourseId(@Param("userId") Long userId, @Param("courseId") Long courseId);
}
