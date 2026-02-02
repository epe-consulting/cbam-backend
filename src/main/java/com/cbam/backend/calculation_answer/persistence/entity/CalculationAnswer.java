package com.cbam.backend.calculation_answer.persistence.entity;

import com.cbam.backend.calculation.persistence.entity.Calculation;
import com.cbam.backend.emissions.persistence.entity.EmissionFactor;
import com.cbam.backend.question.persistence.entity.Question;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Entity
@Table(
        name = "calculation_answer",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "ux_calc_answer_once",
                        columnNames = {"calculation_id", "question_id"}
                )
        },
        indexes = {
                @Index(name = "ix_calc_answer_calc", columnList = "calculation_id")
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CalculationAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // calculation_id BIGINT NOT NULL REFERENCES calculation(id) ON DELETE CASCADE
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "calculation_id", nullable = false)
    private Calculation calculation;

    // question_id BIGINT NOT NULL REFERENCES question(id) ON DELETE CASCADE
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    // everything stored as string
    @Column(name = "value_text", nullable = false, columnDefinition = "TEXT")
    private String valueText;

    /** Optional FK to emission_factors (e.g. selected fuel factor on fuel step). Set via emissionFactorId in API. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "emission_factor_id")
    private EmissionFactor emissionFactor;

    /** For API: client sends this; service resolves to emissionFactor before save. Not persisted. */
    @Transient
    private Long emissionFactorId;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "modified_at", nullable = false)
    private OffsetDateTime modifiedAt;

    @PrePersist
    protected void onCreate() {
        OffsetDateTime now = OffsetDateTime.now();
        if (createdAt == null) {
            createdAt = now;
        }
        modifiedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        modifiedAt = OffsetDateTime.now();
    }
}
