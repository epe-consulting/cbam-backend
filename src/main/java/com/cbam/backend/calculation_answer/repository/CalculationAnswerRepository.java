package com.cbam.backend.calculation_answer.repository;

import com.cbam.backend.calculation_answer.persistence.entity.CalculationAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CalculationAnswerRepository extends JpaRepository<CalculationAnswer, Long> {

    Optional<CalculationAnswer> findByCalculation_IdAndQuestion_Id(Long calculationId, Long questionId);

    boolean existsByCalculation_IdAndQuestion_Id(Long calculationId, Long questionId);

    List<CalculationAnswer> findByCalculation_IdOrderByIdAsc(Long calculationId);

    List<CalculationAnswer> findByQuestion_IdOrderByIdAsc(Long questionId);
}
