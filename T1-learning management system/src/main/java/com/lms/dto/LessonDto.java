package com.lms.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LessonDto {
    private Long id;
    private Long courseId;

    @NotBlank(message = "Lesson title is required")
    private String title;

    private String description;
    private String videoUrl;
    private String duration;
    private Integer lessonOrder = 1;
    private Boolean isFree = false;
}
