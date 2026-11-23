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

/** Table monitoring_plan_process_link (pre/041-monitoring-plan-schema.sql). */
@Entity
@Table(name = "monitoring_plan_process_link")
@Data
@NoArgsConstructor
public class MonitoringPlanProcessLink {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "plan_id", nullable = false)
  private Long planId;

  @Column(name = "link_key", nullable = false, length = 128)
  private String linkKey;

  @Column(name = "from_node", nullable = false, length = 255)
  private String fromNode;

  @Column(name = "to_node", nullable = false, length = 255)
  private String toNode;

  @Column(name = "flow_type", nullable = false, length = 32)
  private String flowType;

  @Column(name = "material", length = 255)
  private String material;

  @Column(name = "cn_code", length = 32)
  private String cnCode;

  @Column(name = "origin", nullable = false, length = 16)
  private String origin;

  @Column(name = "sources_json", columnDefinition = "TEXT")
  private String sourcesJson;

  @Column(name = "confirmed", nullable = false)
  private Boolean confirmed = false;
}
