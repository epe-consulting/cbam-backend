package com.cbam.backend.calculation_formula.persistence.entity;

import com.cbam.backend.question.persistence.entity.Question;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(
        name = "calculation_formula_input",
        uniqueConstraints = {
                @UniqueConstraint(name = "ux_formula_input", columnNames = {"formula_id", "variable_name"})
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CalculationFormulaInput {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "formula_id", nullable = false)
    private CalculationFormula formula;

    @Column(name = "variable_name", nullable = false, length = 128)
    private String variableName;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 0;
}
