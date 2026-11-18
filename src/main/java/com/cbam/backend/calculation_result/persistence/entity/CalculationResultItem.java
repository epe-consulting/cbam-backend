package com.cbam.backend.calculation_result.persistence.entity;

import com.cbam.backend.calculation_formula.persistence.entity.CalculationFormula;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "calculation_result_item")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CalculationResultItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "result_id", nullable = false)
    private CalculationResult result;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "formula_id")
    private CalculationFormula formula;

    @Column(name = "formula_code", nullable = false, length = 128)
    private String formulaCode;

    @Column(name = "output_code", length = 128)
    private String outputCode;

    @Column(name = "pass_code", length = 128)
    private String passCode;

    @Column(name = "entry_index")
    private Integer entryIndex;

    @Column(name = "expression", nullable = false, columnDefinition = "TEXT")
    private String expression;

    @Column(name = "input_snapshot", nullable = false, columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private String inputSnapshot = "{}";

    @Column(name = "result_value", nullable = false, precision = 20, scale = 8)
    private BigDecimal resultValue;

    /**
     * Unit of {@link #resultValue}: "t CO2e" (emissions), "t CO2e/t" (specific embedded
     * emissions), "t" (mass), "%" (shares); steel items also "t CO2" (docs/steel-api-contract.md
     * §4.1). NULL for rows computed before pre-037 / post-026 (mixed units).
     */
    @Column(name = "unit", length = 32)
    private String unit;

    @Column(name = "computed_at", nullable = false)
    private OffsetDateTime computedAt;

    @PrePersist
    protected void onCreate() {
        if (computedAt == null) computedAt = OffsetDateTime.now();
        if (inputSnapshot == null) inputSnapshot = "{}";
    }
}
