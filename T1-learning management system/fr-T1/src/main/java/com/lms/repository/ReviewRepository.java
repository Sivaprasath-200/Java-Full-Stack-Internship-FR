package com.lms.repository;

import com.lms.model.Course;
import com.lms.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByCourseOrderByCreatedAtDesc(Course course);
}
