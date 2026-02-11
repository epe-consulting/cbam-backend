package com.cbam.backend.question.persistence.entity;

import com.cbam.backend.question.persistence.entity.Question;
import com.cbam.backend.question.persistence.entity.QuestionOption;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(
        name = "step_route_rule",
        indexes = {
                @Index(name = "ix_step_route_from", columnList = "from_step_code, priority"),
                @Index(name = "ix_step_route_question", columnList = "question_id")
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StepRouteRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // current step where the routing question exists
    @Column(name = "from_step_code", nullable = false, length = 128)
    private String fromStepCode;

    // question that decides routing
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    // condition (option-based)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "selected_option_id")
    private QuestionOption selectedOption;

    // condition (value-based, exact match)
    @Column(name = "value_text_equals", columnDefinition = "TEXT")
    private String valueTextEquals;

    // next step to show if rule matches
    @Column(name = "to_step_code", nullable = false, length = 128)
    private String toStepCode;

    // lower wins if multiple match
    @Column(name = "priority", nullable = false)
    private Integer priority = 0;
}
