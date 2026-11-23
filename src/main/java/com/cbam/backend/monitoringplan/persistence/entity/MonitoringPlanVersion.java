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

/** Table monitoring_plan_version (pre/041-monitoring-plan-schema.sql). */
@Entity
@Table(name = "monitoring_plan_version")
@Data
@NoArgsConstructor
public class MonitoringPlanVersion {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "plan_id", nullable = false)
  private Long planId;

  @Column(name = "version_no", nullable = false)
  private Integer versionNo;

  @Column(name = "rule_version", nullable = false, length = 64)
  private String ruleVersion;

  /** Immutable copy of fields, links, diagram and rule version at confirmation. */
  @Column(name = "snapshot_json", nullable = false, columnDefinition = "TEXT", updatable = false)
  private String snapshotJson;

  @Column(name = "confirmed_by_user_id")
  private Long confirmedByUserId;

  @Column(name = "confirmed_at", nullable = false)
  private OffsetDateTime confirmedAt = OffsetDateTime.now();
}
