package com.lms.service;

import com.lms.model.Course;
import com.lms.model.Enrollment;
import com.lms.model.User;
import com.lms.repository.EnrollmentRepository;
import com.lms.util.CourseStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final CourseService courseService;
    private final NotificationService notificationService;

    @Transactional
    public Enrollment enrollStudent(User student, Long courseId) {
        Course course = courseService.getByIdOrThrow(courseId);
        if (course.getStatus() != CourseStatus.PUBLISHED) {
            throw new IllegalStateException("Cannot enroll in an unpublished course.");
        }
        Optional<Enrollment> existing = enrollmentRepository.findByUserIdAndCourseId(student.getId(), courseId);
        if (existing.isPresent()) {
            return existing.get();
        }

        Enrollment enrollment = Enrollment.builder()
                .user(student)
                .course(course)
                .progress(0.0)
                .build();

        Enrollment saved = enrollmentRepository.save(enrollment);
        notificationService.sendEnrollmentConfirmation(student.getEmail(), student.getName(), course.getTitle());
        return saved;
    }

    public boolean isEnrolled(Long userId, Long courseId) {
        return enrollmentRepository.existsByUserIdAndCourseId(userId, courseId);
    }

    public Optional<Enrollment> findByUserAndCourse(Long userId, Long courseId) {
        return enrollmentRepository.findByUserIdAndCourseId(userId, courseId);
    }

    public List<Enrollment> findByUser(Long userId) {
        return enrollmentRepository.findByUserIdOrderByEnrolledAtDesc(userId);
    }

    public long countByInstructor(Long instructorId) {
        return enrollmentRepository.countByCourseInstructorId(instructorId);
    }

    public long countCompletedByInstructor(Long instructorId) {
        return enrollmentRepository.countByCourseInstructorIdAndCompletedAtIsNotNull(instructorId);
    }
}
