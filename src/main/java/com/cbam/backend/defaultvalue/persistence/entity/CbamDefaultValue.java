package com.cbam.backend.defaultvalue.persistence.entity;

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
 * One row of the legal CBAM default values (Implementing Regulation (EU) 2025/2621,
 * Annex I per country and Annex IV for precursors of unknown country of production).
 * All values in t CO2e per tonne of good; null means '–' / 'N/A' in the source.
 */
@Entity
@Table(name = "cbam_default_value")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CbamDefaultValue {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "cn_code", nullable = false, length = 32)
  private String cnCode;

  @Column(name = "cn_code_digits", nullable = false, length = 16)
  private String cnCodeDigits;

  @Column(name = "description", columnDefinition = "TEXT")
  private String description;

  @Column(name = "country", nullable = false)
  private String country;

  @Column(name = "sector", nullable = false, length = 64)
  private String sector;

  @Column(name = "direct", precision = 12, scale = 4)
  private BigDecimal direct;

  @Column(name = "indirect", precision = 12, scale = 4)
  private BigDecimal indirect;

  @Column(name = "total", precision = 12, scale = 4)
  private BigDecimal total;

  @Column(name = "value_2026", precision = 12, scale = 4)
  private BigDecimal value2026;

  @Column(name = "value_2027", precision = 12, scale = 4)
  private BigDecimal value2027;

  @Column(name = "value_2028_onwards", precision = 12, scale = 4)
  private BigDecimal value2028Onwards;

  @Column(name = "bm_route", length = 32)
  private String bmRoute;

  @Column(name = "source", nullable = false, columnDefinition = "TEXT")
  private String source;

  @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
  private OffsetDateTime createdAt;
}
