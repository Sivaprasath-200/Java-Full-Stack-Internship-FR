package com.lms.repository;

import com.lms.model.Course;
import com.lms.model.User;
import com.lms.util.CourseStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByInstructor(User instructor);
    List<Course> findByStatus(CourseStatus status);
    List<Course> findByCategoryIdAndStatus(Long categoryId, CourseStatus status);

    @Query("SELECT c FROM Course c WHERE c.status = :status " +
           "AND (:categoryId IS NULL OR c.category.id = :categoryId) " +
           "AND (:level IS NULL OR :level = '' OR c.level = :level) " +
           "AND (:keyword IS NULL OR :keyword = '' OR LOWER(c.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(c.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Course> searchPublishedCourses(@Param("status") CourseStatus status,
                                        @Param("categoryId") Long categoryId,
                                        @Param("level") String level,
                                        @Param("keyword") String keyword);
}
