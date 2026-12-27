package com.lms.service;

import com.lms.dto.LessonDto;
import com.lms.model.Course;
import com.lms.model.Lesson;
import com.lms.repository.LessonRepository;
import com.lms.util.FileUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LessonService {

    private final LessonRepository lessonRepository;
    private final CourseService courseService;

    @Value("${app.upload.path:uploads}")
    private String uploadPath;

    public List<Lesson> findByCourseId(Long courseId) {
        return lessonRepository.findByCourseIdOrderByLessonOrderAsc(courseId);
    }

    public Lesson getByIdOrThrow(Long id) {
        return lessonRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Lesson not found with id: " + id));
    }

    @Transactional
    public Lesson createLesson(LessonDto dto, MultipartFile videoFile) throws IOException {
        Course course = courseService.getByIdOrThrow(dto.getCourseId());
        String videoUrl = dto.getVideoUrl();

        if (videoFile != null && !videoFile.isEmpty()) {
            String saved = FileUtils.saveFile(videoFile, uploadPath);
            if (saved != null) {
                videoUrl = "/uploads/" + saved;
            }
        }

        Lesson lesson = Lesson.builder()
                .course(course)
                .title(dto.getTitle())
                .description(dto.getDescription())
                .videoUrl(videoUrl)
                .duration(dto.getDuration())
                .lessonOrder(dto.getLessonOrder() != null ? dto.getLessonOrder() : 1)
                .isFree(Boolean.TRUE.equals(dto.getIsFree()))
                .build();

        return lessonRepository.save(lesson);
    }

    @Transactional
    public Lesson updateLesson(Long id, LessonDto dto, MultipartFile videoFile) throws IOException {
        Lesson lesson = getByIdOrThrow(id);
        lesson.setTitle(dto.getTitle());
        lesson.setDescription(dto.getDescription());
        lesson.setDuration(dto.getDuration());
        lesson.setLessonOrder(dto.getLessonOrder() != null ? dto.getLessonOrder() : lesson.getLessonOrder());
        lesson.setIsFree(Boolean.TRUE.equals(dto.getIsFree()));

        if (videoFile != null && !videoFile.isEmpty()) {
            String saved = FileUtils.saveFile(videoFile, uploadPath);
            if (saved != null) {
                lesson.setVideoUrl("/uploads/" + saved);
            }
        } else if (dto.getVideoUrl() != null && !dto.getVideoUrl().isBlank()) {
            lesson.setVideoUrl(dto.getVideoUrl());
        }

        return lessonRepository.save(lesson);
    }

    @Transactional
    public void deleteLesson(Long id) {
        lessonRepository.deleteById(id);
    }

    public long countByInstructor(Long instructorId) {
        return lessonRepository.countByCourseInstructorId(instructorId);
    }
}
