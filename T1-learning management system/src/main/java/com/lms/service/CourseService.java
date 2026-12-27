package com.lms.service;

import com.lms.dto.CourseDto;
import com.lms.model.Category;
import com.lms.model.Course;
import com.lms.model.User;
import com.lms.repository.CategoryRepository;
import com.lms.repository.CourseRepository;
import com.lms.util.CourseStatus;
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
public class CourseService {

    private final CourseRepository courseRepository;
    private final CategoryRepository categoryRepository;

    @Value("${app.upload.path:uploads}")
    private String uploadPath;

    public List<Course> findAllPublished() {
        return courseRepository.findByStatus(CourseStatus.PUBLISHED);
    }

    public List<Course> findAll() {
        return courseRepository.findAll();
    }

    public List<Course> searchPublished(Long categoryId, String level, String keyword) {
        return courseRepository.searchPublishedCourses(CourseStatus.PUBLISHED, categoryId, level, keyword);
    }

    public List<Course> findByInstructor(Long instructorId) {
        return courseRepository.findByInstructorId(instructorId);
    }

    public Course getByIdOrThrow(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Course not found with id: " + id));
    }

    @Transactional
    public Course createCourse(CourseDto dto, User instructor, MultipartFile imageFile) throws IOException {
        Category category = dto.getCategoryId() != null
                ? categoryRepository.findById(dto.getCategoryId()).orElse(null)
                : null;

        String imageName = dto.getImage();
        if (imageFile != null && !imageFile.isEmpty()) {
            String saved = FileUtils.saveFile(imageFile, uploadPath);
            if (saved != null) {
                imageName = "/uploads/" + saved;
            }
        }

        Course course = Course.builder()
                .title(dto.getTitle())
                .description(dto.getDescription())
                .instructor(instructor)
                .category(category)
                .level(dto.getLevel())
                .price(dto.getPrice())
                .image(imageName)
                .status(dto.getStatus() != null ? dto.getStatus() : CourseStatus.DRAFT)
                .build();

        return courseRepository.save(course);
    }

    @Transactional
    public Course updateCourse(Long id, CourseDto dto, MultipartFile imageFile) throws IOException {
        Course course = getByIdOrThrow(id);
        course.setTitle(dto.getTitle());
        course.setDescription(dto.getDescription());
        course.setLevel(dto.getLevel());
        course.setPrice(dto.getPrice());
        if (dto.getStatus() != null) {
            course.setStatus(dto.getStatus());
        }
        if (dto.getCategoryId() != null) {
            Category category = categoryRepository.findById(dto.getCategoryId()).orElse(null);
            course.setCategory(category);
        }
        if (imageFile != null && !imageFile.isEmpty()) {
            String saved = FileUtils.saveFile(imageFile, uploadPath);
            if (saved != null) {
                course.setImage("/uploads/" + saved);
            }
        }
        return courseRepository.save(course);
    }

    @Transactional
    public void deleteCourse(Long id) {
        courseRepository.deleteById(id);
    }

    public List<Category> findAllCategories() {
        return categoryRepository.findAll();
    }

    @Transactional
    public Category saveCategory(Category category) {
        return categoryRepository.save(category);
    }

    @Transactional
    public void deleteCategory(Long id) {
        categoryRepository.deleteById(id);
    }

    public long countByInstructor(Long instructorId) {
        return courseRepository.countByInstructorId(instructorId);
    }

    public long countByStatus(CourseStatus status) {
        return courseRepository.countByStatus(status);
    }
}
