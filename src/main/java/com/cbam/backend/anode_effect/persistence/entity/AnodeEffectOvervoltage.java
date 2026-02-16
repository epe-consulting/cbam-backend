package com.cbam.backend.anode_effect.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "anode_effect_overvoltage")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnodeEffectOvervoltage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "technology_name", nullable = false)
    private String technologyName;

    @Column(name = "technology_code", nullable = false, unique = true, length = 32)
    private String technologyCode;

    @Column(name = "sef_cf4", precision = 20, scale = 8)
    private BigDecimal sefCf4;

    @Column(name = "fc2f6", precision = 20, scale = 8)
    private BigDecimal fc2f6;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "modified_at", nullable = false)
    private OffsetDateTime modifiedAt;
}
