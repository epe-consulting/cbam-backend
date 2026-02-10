package com.cbam.backend.calculation_answer.repository;

import com.cbam.backend.calculation_answer.persistence.entity.CalculationAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CalculationAnswerRepository extends JpaRepository<CalculationAnswer, Long> {

    Optional<CalculationAnswer> findFirstByCalculation_IdAndQuestion_Id(Long calculationId, Long questionId);

    /** Returns the LATEST answer for (calculation, question) — useful when a step is visited multiple times. */
    Optional<CalculationAnswer> findTopByCalculation_IdAndQuestion_IdOrderByIdDesc(Long calculationId, Long questionId);

    @Modifying
    @Query("DELETE FROM CalculationAnswer c WHERE c.calculation.id = :calculationId AND c.question.id IN :questionIds")
    int deleteByCalculation_IdAndQuestion_IdIn(@Param("calculationId") Long calculationId, @Param("questionIds") List<Long> questionIds);

    boolean existsByCalculation_IdAndQuestion_Id(Long calculationId, Long questionId);

    @Query("SELECT c FROM CalculationAnswer c WHERE c.calculation.id = :calculationId ORDER BY c.id ASC")
    List<CalculationAnswer> findByCalculation_IdOrderByIdAsc(@Param("calculationId") Long calculationId);

    @Query("SELECT c FROM CalculationAnswer c WHERE c.calculation.id = :calculationId AND c.question.id = :questionId ORDER BY c.id ASC")
    List<CalculationAnswer> findByCalculation_IdAndQuestion_IdOrderByIdAsc(
            @Param("calculationId") Long calculationId,
            @Param("questionId") Long questionId);

    @Query("SELECT c FROM CalculationAnswer c WHERE c.question.id = :questionId ORDER BY c.id ASC")
    List<CalculationAnswer> findByQuestion_IdOrderByIdAsc(@Param("questionId") Long questionId);
}
