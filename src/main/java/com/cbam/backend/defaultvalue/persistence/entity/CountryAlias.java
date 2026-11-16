package com.cbam.backend.defaultvalue.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Maps an app country name (countries.country) to the names printed in 2025/2621.
 */
@Entity
@Table(name = "is_country_alias")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CountryAlias {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "app_country", nullable = false)
  private String appCountry;

  @Column(name = "dva_annex1_name", nullable = false)
  private String dvaAnnex1Name;

  @Column(name = "dva_annex2_name", nullable = false)
  private String dvaAnnex2Name;

  @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
  private OffsetDateTime createdAt;
}
