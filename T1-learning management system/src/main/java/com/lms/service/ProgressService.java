package com.lms.service;

import com.lms.model.*;
import com.lms.repository.EnrollmentRepository;
import com.lms.repository.LessonProgressRepository;
import com.lms.repository.LessonRepository;
import com.lms.util.ProgressStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProgressService {

    private final LessonProgressRepository lessonProgressRepository;
    private final LessonRepository lessonRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final QuizService quizService;

    @Transactional
    public Enrollment markLessonCompleted(User student, Long lessonId) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new IllegalArgumentException("Lesson not found: " + lessonId));

        Enrollment enrollment = enrollmentRepository
                .findByUserIdAndCourseId(student.getId(), lesson.getCourse().getId())
                .orElseThrow(() -> new IllegalStateException("Student is not enrolled in this course."));

        LessonProgress lp = lessonProgressRepository
                .findByEnrollmentIdAndLessonId(enrollment.getId(), lessonId)
                .orElse(LessonProgress.builder()
                        .enrollment(enrollment)
                        .lesson(lesson)
                        .build());

        lp.setCompleted(true);
        lp.setCompletedAt(LocalDateTime.now());
        lessonProgressRepository.save(lp);

        return recalculateProgress(enrollment);
    }

    @Transactional
    public Enrollment recalculateProgress(Enrollment enrollment) {
        long totalLessons = lessonRepository.countByCourseId(enrollment.getCourse().getId());
        long completedLessons = lessonProgressRepository.countByEnrollmentIdAndCompletedTrue(enrollment.getId());

        double progressPct = totalLessons > 0 ? Math.round(((completedLessons * 100.0) / totalLessons) * 100.0) / 100.0 : 0.0;
        enrollment.setProgress(progressPct);

        boolean quizPassed = quizService.hasUserPassedCourseQuiz(
                enrollment.getUser().getId(), enrollment.getCourse().getId());

        if (progressPct >= 100.0 && quizPassed && enrollment.getCompletedAt() == null) {
            enrollment.setCompletedAt(LocalDateTime.now());
        }

        return enrollmentRepository.save(enrollment);
    }

    public ProgressStatus getProgressStatus(Enrollment enrollment) {
        if (enrollment.getProgress() == null || enrollment.getProgress() <= 0.0) {
            return ProgressStatus.NOT_STARTED;
        }
        if (enrollment.getProgress() >= 100.0) {
            return ProgressStatus.COMPLETED;
        }
        return ProgressStatus.IN_PROGRESS;
    }

    public List<Long> getCompletedLessonIds(Long enrollmentId) {
        return lessonProgressRepository.findByEnrollmentId(enrollmentId).stream()
                .filter(LessonProgress::getCompleted)
                .map(lp -> lp.getLesson().getId())
                .toList();
    }
}
