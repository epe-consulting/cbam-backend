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

/** Table monitoring_plan_calc_link (pre/041-monitoring-plan-schema.sql). */
@Entity
@Table(name = "monitoring_plan_calc_link")
@Data
@NoArgsConstructor
public class MonitoringPlanCalcLink {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "plan_id", nullable = false)
  private Long planId;

  @Column(name = "calculation_id", nullable = false)
  private Long calculationId;

  @Column(name = "note", columnDefinition = "TEXT")
  private String note;

  @Column(name = "linked_by_user_id")
  private Long linkedByUserId;

  @Column(name = "linked_at", nullable = false)
  private OffsetDateTime linkedAt = OffsetDateTime.now();
}
