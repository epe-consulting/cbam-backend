package com.cbam.backend.question.repository;

import com.cbam.backend.question.persistence.entity.StepRouteRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StepRouteRuleRepository extends JpaRepository<StepRouteRule, Long> {

    @Query("SELECT s FROM StepRouteRule s WHERE s.fromStepCode = :fromStepCode ORDER BY s.priority ASC")
    List<StepRouteRule> findByFromStepCodeOrderByPriorityAsc(@Param("fromStepCode") String fromStepCode);

    @Query("SELECT s FROM StepRouteRule s WHERE s.fromStepCode = :fromStepCode AND s.question.id = :questionId ORDER BY s.priority ASC")
    List<StepRouteRule> findByFromStepCodeAndQuestion_IdOrderByPriorityAsc(@Param("fromStepCode") String fromStepCode, @Param("questionId") Long questionId);

    @Query("SELECT s FROM StepRouteRule s WHERE s.question.id = :questionId ORDER BY s.priority ASC")
    List<StepRouteRule> findByQuestion_IdOrderByPriorityAsc(@Param("questionId") Long questionId);

    @Query("SELECT s FROM StepRouteRule s WHERE s.fromStepCode = :fromStepCode AND s.selectedOption.id = :selectedOptionId ORDER BY s.priority ASC")
    List<StepRouteRule> findByFromStepCodeAndSelectedOption_IdOrderByPriorityAsc(@Param("fromStepCode") String fromStepCode, @Param("selectedOptionId") Long selectedOptionId);

    @Query("SELECT s FROM StepRouteRule s WHERE s.fromStepCode = :fromStepCode AND s.valueTextEquals = :valueTextEquals ORDER BY s.priority ASC")
    List<StepRouteRule> findByFromStepCodeAndValueTextEqualsOrderByPriorityAsc(@Param("fromStepCode") String fromStepCode, @Param("valueTextEquals") String valueTextEquals);

    /** Za SABIRNA_TACKA: traži red po value_text_equals = flowCode (enum odabere koji red). */
    @Query("SELECT s FROM StepRouteRule s WHERE s.fromStepCode = :fromStepCode AND s.valueTextEquals = :valueTextEquals")
    java.util.Optional<StepRouteRule> findByFromStepCodeAndValueTextEquals(@Param("fromStepCode") String fromStepCode, @Param("valueTextEquals") String valueTextEquals);
}
