package com.cbam.backend.calculation_answer.persistence.entity;

import com.cbam.backend.calculation.persistence.entity.Calculation;
import com.cbam.backend.question.persistence.entity.Question;
import com.cbam.backend.question.persistence.entity.QuestionOption;
import com.cbam.backend.emissions.persistence.entity.EmissionFactor;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Entity
@Table(
        name = "calculation_answer",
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

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "calculation_id", nullable = false)
    private Calculation calculation;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    // value_text is nullable (SINGLE_CHOICE stores only selected_option_id; VALUE questions use value_text)
    @Column(name = "value_text", columnDefinition = "TEXT")
    @Getter(AccessLevel.NONE)
    @Setter
    private String valueText;

    // selected_option_id is nullable (SINGLE_CHOICE / MULTI_CHOICE use this)
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "selected_option_id")
    private QuestionOption selectedOption;

    /** API and internal: when value_text is null and selectedOption is set, return option code so clients get a value. */
    public String getValueText() {
        return valueText != null ? valueText : (selectedOption != null ? selectedOption.getCode() : null);
    }

    /** Optional FK to emission_factors (e.g. selected fuel factor on fuel step). Set via emissionFactorId in API. Not serialized to avoid LazyInitializationException. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "emission_factor_id")
    @JsonIgnore
    private EmissionFactor emissionFactor;

    /** For API: client sends this; service resolves to emissionFactor before save. Not persisted. */
    @Transient
    private Long emissionFactorId;

    @Column(name = "pass_code", length = 128)
    private String passCode;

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