package com.hr.service;

import com.hr.dto.PerformanceReviewDto;
import com.hr.model.Employee;
import com.hr.model.PerformanceReview;
import com.hr.model.User;
import com.hr.repository.EmployeeRepository;
import com.hr.repository.PerformanceReviewRepository;
import com.hr.util.ReviewStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class PerformanceReviewService {

    private final PerformanceReviewRepository reviewRepository;
    private final EmployeeRepository employeeRepository;

    public PerformanceReviewService(PerformanceReviewRepository reviewRepository,
                                    EmployeeRepository employeeRepository) {
        this.reviewRepository = reviewRepository;
        this.employeeRepository = employeeRepository;
    }

    public List<PerformanceReview> findAll() {
        return reviewRepository.findAllByOrderByReviewDateDesc();
    }

    public List<PerformanceReview> findByEmployeeId(Long employeeId) {
        return reviewRepository.findByEmployeeIdOrderByReviewDateDesc(employeeId);
    }

    public Double getAverageRating() {
        return reviewRepository.findAverageRating();
    }

    @Transactional
    public PerformanceReview submitReview(PerformanceReviewDto dto, User reviewer) {
        Employee employee = employeeRepository.findById(dto.getEmployeeId())
                .orElseThrow(() -> new IllegalArgumentException("Employee not found"));

        PerformanceReview review = new PerformanceReview();
        review.setEmployee(employee);
        review.setReviewer(reviewer);
        review.setReviewDate(LocalDate.now());
        review.setRating(dto.getRating());
        review.setStrengths(dto.getStrengths());
        review.setImprovements(dto.getImprovements());
        review.setOverallScore(dto.getOverallScore() != null ? dto.getOverallScore() : (double) dto.getRating());
        review.setReviewPeriod(dto.getReviewPeriod());
        review.setStatus(ReviewStatus.SUBMITTED);
        return reviewRepository.save(review);
    }
}
