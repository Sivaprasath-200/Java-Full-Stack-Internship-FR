package com.hr.repository;

import com.hr.model.Training;
import com.hr.util.TrainingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TrainingRepository extends JpaRepository<Training, Long> {
    List<Training> findByStatus(TrainingStatus status);
    List<Training> findAllByOrderByStartDateDesc();
}
