package com.cbam.backend.aluminium2.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Aluminium II-only correction of a default value row by Implementing Regulation (EU) 2026/1740
 * (pre/040, seeded by post/content/047; docs/aluminium2-implementation-spec.md §2.3.2, BQ-1
 * option B). {@code total} null = only the route indicator is corrected.
 */
@Entity
@Table(name = "al2_default_value_override")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Al2DefaultValueOverride {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "country", nullable = false)
  private String country;

  @Column(name = "cn_code", nullable = false, length = 32)
  private String cnCode;

  @Column(name = "cn_code_digits", nullable = false, length = 16)
  private String cnCodeDigits;

  @Column(name = "description", columnDefinition = "TEXT")
  private String description;

  @Column(name = "total", precision = 12, scale = 4)
  private BigDecimal total;

  @Column(name = "bm_route", length = 32)
  private String bmRoute;

  @Column(name = "source", nullable = false, columnDefinition = "TEXT")
  private String source;

  @Column(name = "reason", nullable = false, columnDefinition = "TEXT")
  private String reason;
}
