package com.cbam.backend.monitoringplan.repository;

import com.cbam.backend.monitoringplan.persistence.entity.MonitoringPlanProcessLink;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MonitoringPlanProcessLinkRepository extends JpaRepository<MonitoringPlanProcessLink, Long> {

  List<MonitoringPlanProcessLink> findByPlanIdOrderByIdAsc(Long planId);
}
