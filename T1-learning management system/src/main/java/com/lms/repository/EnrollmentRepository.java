package com.lms.repository;

import com.lms.model.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    Optional<Enrollment> findByUserIdAndCourseId(Long userId, Long courseId);
    boolean existsByUserIdAndCourseId(Long userId, Long courseId);
    List<Enrollment> findByUserIdOrderByEnrolledAtDesc(Long userId);
    List<Enrollment> findByCourseId(Long courseId);
    long countByCourseId(Long courseId);
    long countByCourseInstructorId(Long instructorId);
    long countByCourseInstructorIdAndCompletedAtIsNotNull(Long instructorId);
}
