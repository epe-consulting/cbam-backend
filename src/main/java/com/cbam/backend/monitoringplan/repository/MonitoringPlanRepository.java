package com.cbam.backend.monitoringplan.repository;

import com.cbam.backend.monitoringplan.persistence.entity.MonitoringPlan;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MonitoringPlanRepository extends JpaRepository<MonitoringPlan, Long> {

  List<MonitoringPlan> findByInstallationIdOrderByIdDesc(Long installationId);

  List<MonitoringPlan> findByCompanyIdOrderByIdDesc(Long companyId);
}
