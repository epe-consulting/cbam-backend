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

/** Table monitoring_plan_field (pre/041-monitoring-plan-schema.sql). */
@Entity
@Table(name = "monitoring_plan_field")
@Data
@NoArgsConstructor
public class MonitoringPlanField {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "plan_id", nullable = false)
  private Long planId;

  @Column(name = "field_key", nullable = false, length = 128)
  private String fieldKey;

  @Column(name = "element_no", nullable = false)
  private Integer elementNo;

  @Column(name = "value_json", columnDefinition = "TEXT")
  private String valueJson;

  /** APP | SUGGESTION | USER. */
  @Column(name = "origin", nullable = false, length = 16)
  private String origin;

  @Column(name = "sources_json", columnDefinition = "TEXT")
  private String sourcesJson;

  @Column(name = "confirmed", nullable = false)
  private Boolean confirmed = false;

  @Column(name = "conflict", nullable = false)
  private Boolean conflict = false;

  @Column(name = "conflict_json", columnDefinition = "TEXT")
  private String conflictJson;

  @Column(name = "modified_at", nullable = false)
  private OffsetDateTime modifiedAt = OffsetDateTime.now();
}
