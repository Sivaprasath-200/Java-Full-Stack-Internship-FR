package com.lms.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuizDto {
    private Long id;
    private Long courseId;

    @NotBlank(message = "Quiz title is required")
    private String title;

    private String description;
    private Integer passingScore = 60;
    private Integer timeLimit = 15;
}
