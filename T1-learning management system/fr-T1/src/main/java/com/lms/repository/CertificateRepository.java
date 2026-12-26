package com.lms.repository;

import com.lms.model.Certificate;
import com.lms.model.Course;
import com.lms.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CertificateRepository extends JpaRepository<Certificate, Long> {
    Optional<Certificate> findByUserAndCourse(User user, Course course);
    List<Certificate> findByUserOrderByIssuedAtDesc(User user);
    Optional<Certificate> findByCertificateCode(String certificateCode);
}
