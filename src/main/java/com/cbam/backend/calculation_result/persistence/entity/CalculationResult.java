package com.cbam.backend.calculation_result.persistence.entity;

import com.cbam.backend.calculation.persistence.entity.Calculation;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "calculation_result")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CalculationResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "calculation_id", nullable = false, unique = true)
    private Calculation calculation;

    @Column(name = "total_emissions", precision = 20, scale = 8)
    private BigDecimal totalEmissions;

    /** Iron & steel warnings/errors as JSON array (null for aluminium). */
    @Column(name = "warnings_json", columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private String warningsJson;

    @Column(name = "status", nullable = false, length = 32)
    private String status = "COMPUTED";

    @Column(name = "report_year", nullable = false)
    private Integer reportYear = 2025;

    @Column(name = "computed_at", nullable = false)
    private OffsetDateTime computedAt;

    @OneToMany(mappedBy = "result", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CalculationResultItem> items = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        if (computedAt == null) computedAt = OffsetDateTime.now();
        if (status == null) status = "COMPUTED";
        if (reportYear == null) reportYear = 2025;
    }
}
