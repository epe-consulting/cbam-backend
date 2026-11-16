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
 * Default electricity emission factor of Implementing Regulation (EU) 2025/2621 Annex II
 * [t CO2e/MWh]; country names as printed there.
 */
@Entity
@Table(name = "cbam_grid_ef_default")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CbamGridEfDefault {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "country_name", nullable = false)
  private String countryName;

  @Column(name = "ef_t_per_mwh", nullable = false, precision = 8, scale = 3)
  private BigDecimal efPerMwh;

  @Column(name = "source_page", nullable = false)
  private Integer sourcePage;

  @Column(name = "source", nullable = false, columnDefinition = "TEXT")
  private String source;

  @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
  private OffsetDateTime createdAt;
}
