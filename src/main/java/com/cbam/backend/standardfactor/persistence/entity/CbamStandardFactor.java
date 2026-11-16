package com.cbam.backend.standardfactor.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Standard factor of Implementing Regulation (EU) 2025/2547, Annex II, point G, Tables 1-6.
 * Category is one of FUEL, CARBONATE, OXIDE, STEEL_MATERIAL, GWP.
 */
@Entity
@Table(name = "cbam_standard_factor")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CbamStandardFactor {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "code", nullable = false, unique = true, length = 128)
  private String code;

  /** Code used in the wizard JSON rows (spec §4.2/§5.4), e.g. NATURAL_GAS, CaCO3. */
  @Column(name = "wizard_code", length = 64)
  private String wizardCode;

  @Column(name = "category", nullable = false, length = 32)
  private String category;

  @Column(name = "description", nullable = false, columnDefinition = "TEXT")
  private String description;

  @Column(name = "emission_factor", nullable = false, precision = 14, scale = 6)
  private BigDecimal emissionFactor;

  @Column(name = "unit", nullable = false, length = 64)
  private String unit;

  @Column(name = "ncv", precision = 14, scale = 6)
  private BigDecimal ncv;

  @Column(name = "ncv_unit", length = 32)
  private String ncvUnit;

  @Column(name = "carbon_content", precision = 14, scale = 6)
  private BigDecimal carbonContent;

  @Column(name = "source", nullable = false, columnDefinition = "TEXT")
  private String source;

  @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
  private OffsetDateTime createdAt;
}
