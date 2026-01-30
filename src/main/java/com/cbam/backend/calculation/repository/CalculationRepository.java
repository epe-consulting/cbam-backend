package com.cbam.backend.calculation.repository;

import com.cbam.backend.calculation.persistence.entity.Calculation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CalculationRepository extends JpaRepository<Calculation, Long> {

    List<Calculation> findByCompany_Id(Long companyId);

    List<Calculation> findByCreatedByUser_Id(Long userId);

    List<Calculation> findByStatus(Calculation.CalculationStatus status);

    List<Calculation> findByCompany_IdAndStatus(Long companyId, Calculation.CalculationStatus status);
}