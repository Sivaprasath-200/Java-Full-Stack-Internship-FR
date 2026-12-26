package com.lms.repository;

import com.lms.model.Course;
import com.lms.model.Discussion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DiscussionRepository extends JpaRepository<Discussion, Long> {
    List<Discussion> findByCourseOrderByCreatedAtDesc(Course course);
}
