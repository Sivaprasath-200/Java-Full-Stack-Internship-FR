package com.lms.dto;

import com.lms.util.ProgressStatus;
import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EnrollmentDto {
    private Long id;
    private Long userId;
    private String userName;
    private Long courseId;
    private String courseTitle;
    private LocalDateTime enrolledAt;
    private Double progress;
    private ProgressStatus progressStatus;
    private LocalDateTime completedAt;
}
