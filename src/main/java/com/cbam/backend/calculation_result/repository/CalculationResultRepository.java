package com.cbam.backend.calculation_result.repository;

import com.cbam.backend.calculation_result.persistence.entity.CalculationResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CalculationResultRepository extends JpaRepository<CalculationResult, Long> {

    Optional<CalculationResult> findByCalculation_Id(Long calculationId);

    void deleteByCalculation_Id(Long calculationId);
}
