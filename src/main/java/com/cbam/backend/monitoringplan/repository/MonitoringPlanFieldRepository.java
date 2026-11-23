package com.cbam.backend.monitoringplan.repository;

import com.cbam.backend.monitoringplan.persistence.entity.MonitoringPlanField;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MonitoringPlanFieldRepository extends JpaRepository<MonitoringPlanField, Long> {

  List<MonitoringPlanField> findByPlanIdOrderByIdAsc(Long planId);

  Optional<MonitoringPlanField> findByPlanIdAndFieldKey(Long planId, String fieldKey);
}
