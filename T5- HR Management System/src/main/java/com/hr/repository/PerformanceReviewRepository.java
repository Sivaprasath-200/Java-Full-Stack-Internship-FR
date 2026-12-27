package com.hr.repository;

import com.hr.model.PerformanceReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PerformanceReviewRepository extends JpaRepository<PerformanceReview, Long> {
    List<PerformanceReview> findByEmployeeIdOrderByReviewDateDesc(Long employeeId);
    List<PerformanceReview> findByReviewerIdOrderByReviewDateDesc(Long reviewerId);
    List<PerformanceReview> findAllByOrderByReviewDateDesc();

    @Query("SELECT COALESCE(AVG(p.rating), 0) FROM PerformanceReview p")
    Double findAverageRating();
}
