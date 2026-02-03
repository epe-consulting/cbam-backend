package com.cbam.backend.question.repository;

import com.cbam.backend.question.persistence.entity.StepRouteRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StepRouteRuleRepository extends JpaRepository<StepRouteRule, Long> {

    List<StepRouteRule> findByFromStepCodeOrderByPriorityAsc(String fromStepCode);

    List<StepRouteRule> findByFromStepCodeAndQuestion_IdOrderByPriorityAsc(String fromStepCode, Long questionId);

    List<StepRouteRule> findByQuestion_IdOrderByPriorityAsc(Long questionId);

    List<StepRouteRule> findByFromStepCodeAndSelectedOption_IdOrderByPriorityAsc(String fromStepCode, Long selectedOptionId);

    List<StepRouteRule> findByFromStepCodeAndValueTextEqualsOrderByPriorityAsc(String fromStepCode, String valueTextEquals);
}
