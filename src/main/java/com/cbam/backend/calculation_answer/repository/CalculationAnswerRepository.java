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

    /** Deletes only rows with id >= minAnswerId: the latest visit of a step that is visited several times. */
    @Modifying
    @Query("DELETE FROM CalculationAnswer c WHERE c.calculation.id = :calculationId AND c.question.id IN :questionIds AND c.id >= :minAnswerId")
    int deleteLatestVisit(@Param("calculationId") Long calculationId, @Param("questionIds") List<Long> questionIds,
            @Param("minAnswerId") Long minAnswerId);

    boolean existsByCalculation_IdAndQuestion_Id(Long calculationId, Long questionId);

    @Query("SELECT c FROM CalculationAnswer c WHERE c.calculation.id = :calculationId ORDER BY c.id ASC")
    List<CalculationAnswer> findByCalculation_IdOrderByIdAsc(@Param("calculationId") Long calculationId);

    @Query("SELECT c FROM CalculationAnswer c WHERE c.calculation.id = :calculationId AND c.question.id = :questionId ORDER BY c.id ASC")
    List<CalculationAnswer> findByCalculation_IdAndQuestion_IdOrderByIdAsc(
            @Param("calculationId") Long calculationId,
            @Param("questionId") Long questionId);

    @Query("SELECT c FROM CalculationAnswer c WHERE c.question.id = :questionId ORDER BY c.id ASC")
    List<CalculationAnswer> findByQuestion_IdOrderByIdAsc(@Param("questionId") Long questionId);

    @Query("SELECT c FROM CalculationAnswer c WHERE c.calculation.id = :calculationId AND c.question.id = :questionId AND c.passCode = :passCode ORDER BY c.id ASC")
    List<CalculationAnswer> findByCalculationIdAndQuestionIdAndPassCode(
            @Param("calculationId") Long calculationId,
            @Param("questionId") Long questionId,
            @Param("passCode") String passCode);

    @Query("SELECT c FROM CalculationAnswer c WHERE c.calculation.id = :calculationId AND c.question.id = :questionId AND c.passCode IS NULL ORDER BY c.id ASC")
    List<CalculationAnswer> findByCalculationIdAndQuestionIdAndPassCodeIsNull(
            @Param("calculationId") Long calculationId,
            @Param("questionId") Long questionId);

    @Query("SELECT DISTINCT c.passCode FROM CalculationAnswer c WHERE c.calculation.id = :calculationId AND c.passCode IS NOT NULL")
    List<String> findDistinctPassCodesByCalculationId(@Param("calculationId") Long calculationId);
}
