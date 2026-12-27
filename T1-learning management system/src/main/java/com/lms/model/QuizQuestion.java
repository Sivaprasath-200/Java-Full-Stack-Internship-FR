package com.lms.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Entity
@Table(name = "quiz_questions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuizQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quiz_id", nullable = false)
    private Quiz quiz;

    @NotBlank(message = "Question text is required")
    @Column(name = "question_text", nullable = false, columnDefinition = "TEXT")
    private String questionText;

    @NotBlank(message = "Options are required")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String options; // Pipe-delimited e.g. "Option A|Option B|Option C|Option D"

    @NotBlank(message = "Correct answer is required")
    @Column(name = "correct_answer", nullable = false, length = 255)
    private String correctAnswer;

    @Column(nullable = false)
    @Builder.Default
    private Integer points = 1;
}
