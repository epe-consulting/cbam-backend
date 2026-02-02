package com.cbam.backend.question.persistence.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(
        name = "question_option",
        uniqueConstraints = {
                @UniqueConstraint(name = "ux_question_option_code", columnNames = {"question_id", "code"})
        },
        indexes = {
                @Index(name = "ix_question_option_sort", columnList = "question_id, sort_order")
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class QuestionOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // question_id BIGINT NOT NULL REFERENCES question(id) ON DELETE CASCADE
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @Column(name = "code", nullable = false, length = 128)
    private String code;

    @Column(name = "label", nullable = false, columnDefinition = "TEXT")
    private String label;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 0;
}
