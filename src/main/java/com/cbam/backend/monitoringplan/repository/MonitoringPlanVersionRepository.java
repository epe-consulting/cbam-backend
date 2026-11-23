package com.cbam.backend.monitoringplan.repository;

import com.cbam.backend.monitoringplan.persistence.entity.MonitoringPlanVersion;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MonitoringPlanVersionRepository extends JpaRepository<MonitoringPlanVersion, Long> {

  List<MonitoringPlanVersion> findByPlanIdOrderByVersionNoAsc(Long planId);

  Optional<MonitoringPlanVersion> findByPlanIdAndVersionNo(Long planId, Integer versionNo);
}
