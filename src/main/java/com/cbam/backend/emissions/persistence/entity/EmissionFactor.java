package com.cbam.backend.emissions.persistence.entity;

import com.cbam.backend.users.persistence.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "emission_factors")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmissionFactor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sector", nullable = false)
    private String sector;

    @Column(name = "subsector")
    private String subsector;

    @Column(name = "subsubsector")
    private String subsubsector;

    @Column(name = "emission_factor_name", nullable = false)
    private String emissionFactorName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "emission_factor_type_id")
    private EmissionFactorType emissionFactorType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nominator_id")
    private Nominator nominator;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "denominator_id")
    private Denominator denominator;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "emission_factor_value_id")
    private EmissionFactorValue emissionFactorValue;

    @Column(name = "renewable_pct")
    private java.math.BigDecimal renewablePct;

    @Column(name = "fossil_pct")
    private java.math.BigDecimal fossilPct;

    @Column(name = "nuclear_pct")
    private java.math.BigDecimal nuclearPct;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_user_id")
    private User createdByUser;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
