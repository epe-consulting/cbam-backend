package com.cbam.backend.monitoringplan.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Table monitoring_plan (pre/041-monitoring-plan-schema.sql). */
@Entity
@Table(name = "monitoring_plan")
@Data
@NoArgsConstructor
public class MonitoringPlan {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "company_id", nullable = false)
  private Long companyId;

  @Column(name = "installation_id", nullable = false)
  private Long installationId;

  /** DRAFT | INTERNALLY_CONFIRMED (internal status, not independent verification). */
  @Column(name = "status", nullable = false, length = 32)
  private String status = "DRAFT";

  @Column(name = "version_no", nullable = false)
  private Integer versionNo = 1;

  @Column(name = "rule_version", nullable = false, length = 64)
  private String ruleVersion;

  @Column(name = "profile_json", columnDefinition = "TEXT")
  private String profileJson;

  @Column(name = "created_by_user_id")
  private Long createdByUserId;

  @Column(name = "modified_by_user_id")
  private Long modifiedByUserId;

  @Column(name = "created_at", nullable = false)
  private OffsetDateTime createdAt = OffsetDateTime.now();

  @Column(name = "modified_at", nullable = false)
  private OffsetDateTime modifiedAt = OffsetDateTime.now();
}
