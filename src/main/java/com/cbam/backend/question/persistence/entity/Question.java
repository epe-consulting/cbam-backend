package com.cbam.backend.question.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Entity
@Table(
        name = "question",
        indexes = {
                @Index(name = "ix_question_step_sort", columnList = "step_code, sort_order")
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // stable key for code references + deterministic seeding
    @Column(name = "code", nullable = false, unique = true, length = 128)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(name = "question_type", nullable = false, length = 32)
    private QuestionType questionType = QuestionType.VALUE;

    @Column(name = "label", nullable = false, columnDefinition = "TEXT")
    private String label;

    @Column(name = "help_text", columnDefinition = "TEXT")
    private String helpText;

    @Column(name = "step_code", nullable = false, length = 128)
    private String stepCode;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 0;

    @Column(name = "is_routing", nullable = false)
    private Boolean isRouting = false;

    @Column(name = "required", nullable = false)
    private Boolean required = true;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = OffsetDateTime.now();
        }
        if (questionType == null) {
            questionType = QuestionType.VALUE;
        }
        if (sortOrder == null) {
            sortOrder = 0;
        }
        if (isRouting == null) {
            isRouting = false;
        }
        if (required == null) {
            required = true;
        }
    }

    public enum QuestionType {
        VALUE,
        SINGLE_CHOICE,
        MULTI_CHOICE
    }
}