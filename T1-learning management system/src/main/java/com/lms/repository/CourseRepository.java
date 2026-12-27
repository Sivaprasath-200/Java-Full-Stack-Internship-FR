package com.lms.repository;

import com.lms.model.Course;
import com.lms.util.CourseStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findByStatus(CourseStatus status);

    List<Course> findByInstructorId(Long instructorId);

    List<Course> findByCategoryIdAndStatus(Long categoryId, CourseStatus status);

    @Query("SELECT c FROM Course c WHERE c.status = :status " +
           "AND (:categoryId IS NULL OR c.category.id = :categoryId) " +
           "AND (:level IS NULL OR :level = '' OR UPPER(c.level) = UPPER(:level)) " +
           "AND (:keyword IS NULL OR :keyword = '' OR LOWER(c.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(c.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Course> searchPublishedCourses(@Param("status") CourseStatus status,
                                        @Param("categoryId") Long categoryId,
                                        @Param("level") String level,
                                        @Param("keyword") String keyword);

    long countByInstructorId(Long instructorId);

    long countByStatus(CourseStatus status);
}
