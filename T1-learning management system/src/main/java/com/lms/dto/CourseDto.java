package com.lms.dto;

import com.lms.util.CourseStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseDto {
    private Long id;

    @NotBlank(message = "Course title is required")
    private String title;

    private String description;
    private Long categoryId;
    private String level;

    @NotNull(message = "Price is required")
    private BigDecimal price = BigDecimal.ZERO;

    private String image;
    private CourseStatus status = CourseStatus.DRAFT;
}
