package com.cbam.backend.calculation_formula.repository;

import com.cbam.backend.calculation_formula.persistence.entity.CalculationFormula;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CalculationFormulaRepository extends JpaRepository<CalculationFormula, Long> {

    Optional<CalculationFormula> findByCode(String code);

    List<CalculationFormula> findByFlowCodeAndIsActiveTrue(String flowCode);

    List<CalculationFormula> findByStepCodeAndIsActiveTrue(String stepCode);

    List<CalculationFormula> findByIsActiveTrue();
}
