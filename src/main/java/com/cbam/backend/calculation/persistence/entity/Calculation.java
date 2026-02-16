package com.cbam.backend.calculation.persistence.entity;

import com.cbam.backend.company.persistence.entity.Companies;
import com.cbam.backend.users.persistence.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;

@Entity
@Table(name = "calculation")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Calculation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // company_id BIGINT NOT NULL REFERENCES companies(id)
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Companies company;

    // created_by_user_id BIGINT NOT NULL REFERENCES users(id)
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "created_by_user_id", nullable = false)
    private User createdByUser;

    // status calculation_status NOT NULL DEFAULT 'DRAFT'
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM) // maps to Postgres enum type: calculation_status
    @Column(name = "status", nullable = false, columnDefinition = "calculation_status")
    private CalculationStatus status = CalculationStatus.DRAFT;

    // current_step VARCHAR(64) NOT NULL DEFAULT 'PRODUCT_INFO'
    @Column(name = "current_step", nullable = false, length = 64)
    private String currentStep = "PRODUCT_INFO";

    @Column(name = "current_pass_code", length = 128)
    private String currentPassCode;

    // created_at TIMESTAMPTZ NOT NULL DEFAULT now()
    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    // modified_at TIMESTAMPTZ NOT NULL DEFAULT now()
    @Column(name = "modified_at", nullable = false)
    private OffsetDateTime modifiedAt;

    @PrePersist
    protected void onCreate() {
        OffsetDateTime now = OffsetDateTime.now();
        createdAt = now;
        modifiedAt = now;

        if (status == null) {
            status = CalculationStatus.DRAFT;
        }
        if (currentStep == null || currentStep.isBlank()) {
            currentStep = "PRODUCT_INFO";
        }
    }

    @PreUpdate
    protected void onUpdate() {
        modifiedAt = OffsetDateTime.now();
    }

    public enum CalculationStatus {
        DRAFT,
        IN_PROGRESS,
        COMPLETED,
        CANCELLED
    }
}