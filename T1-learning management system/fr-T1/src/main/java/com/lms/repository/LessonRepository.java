package com.lms.repository;

import com.lms.model.Course;
import com.lms.model.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LessonRepository extends JpaRepository<Lesson, Long> {
    List<Lesson> findByCourseOrderByLessonOrderAsc(Course course);
    List<Lesson> findByCourseIdOrderByLessonOrderAsc(Long courseId);
    long countByCourseId(Long courseId);
    long countByCourseInstructorId(Long instructorId);
}
