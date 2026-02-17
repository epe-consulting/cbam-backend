package com.cbam.backend.calculation_result.repository;

import com.cbam.backend.calculation_result.persistence.entity.CalculationResultItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CalculationResultItemRepository extends JpaRepository<CalculationResultItem, Long> {

    List<CalculationResultItem> findByResult_IdOrderByIdAsc(Long resultId);

    List<CalculationResultItem> findByResult_IdAndOutputCode(Long resultId, String outputCode);
}
