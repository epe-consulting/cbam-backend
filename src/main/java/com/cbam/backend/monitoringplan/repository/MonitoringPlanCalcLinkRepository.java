package com.cbam.backend.monitoringplan.repository;

import com.cbam.backend.monitoringplan.persistence.entity.MonitoringPlanCalcLink;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MonitoringPlanCalcLinkRepository extends JpaRepository<MonitoringPlanCalcLink, Long> {

  List<MonitoringPlanCalcLink> findByPlanId(Long planId);

  Optional<MonitoringPlanCalcLink> findByPlanIdAndCalculationId(Long planId, Long calculationId);
}
