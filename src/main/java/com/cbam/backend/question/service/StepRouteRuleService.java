package com.cbam.backend.question.service;

import com.cbam.backend.common.exceptions.NotFoundException;
import com.cbam.backend.common.service.AbstractLoggingService;
import com.cbam.backend.question.repository.StepRouteRuleRepository;
import com.cbam.backend.question.persistence.entity.StepRouteRule;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StepRouteRuleService extends AbstractLoggingService {

    @Autowired
    private StepRouteRuleRepository stepRouteRuleRepository;

    @Transactional
    public StepRouteRule create(StepRouteRule rule) {
        logStart("StepRouteRuleService#create");

        if (rule == null) {
            log.warn("Create step route rule rejected: null payload");
            throw new IllegalArgumentException("Step route rule is required");
        }
        if (rule.getFromStepCode() == null || rule.getFromStepCode().isBlank()) {
            log.warn("Create step route rule rejected: blank fromStepCode");
            throw new IllegalArgumentException("fromStepCode is required");
        }
        if (rule.getToStepCode() == null || rule.getToStepCode().isBlank()) {
            log.warn("Create step route rule rejected: blank toStepCode fromStepCode={}", rule.getFromStepCode());
            throw new IllegalArgumentException("toStepCode is required");
        }
        if (rule.getQuestion() == null || rule.getQuestion().getId() == null) {
            log.warn("Create step route rule rejected: missing question fromStepCode={}", rule.getFromStepCode());
            throw new IllegalArgumentException("question is required");
        }

        boolean hasOption = rule.getSelectedOption() != null && rule.getSelectedOption().getId() != null;
        boolean hasValue = rule.getValueTextEquals() != null;

        if (hasOption == hasValue) {
            log.warn("Create step route rule rejected: invalid condition (must set exactly one of selectedOption or valueTextEquals) fromStepCode={} questionId={}",
                    rule.getFromStepCode(), rule.getQuestion().getId());
            throw new IllegalArgumentException("Exactly one condition is required: selectedOption OR valueTextEquals");
        }

        rule.setFromStepCode(rule.getFromStepCode().trim().toUpperCase());
        rule.setToStepCode(rule.getToStepCode().trim().toUpperCase());

        if (rule.getPriority() == null) {
            rule.setPriority(0);
        }

        StepRouteRule saved = stepRouteRuleRepository.save(rule);

        log.info("Step route rule created: id={} fromStepCode={} toStepCode={} questionId={} selectedOptionId={} valueTextEquals={} priority={}",
                saved.getId(),
                saved.getFromStepCode(),
                saved.getToStepCode(),
                saved.getQuestion().getId(),
                saved.getSelectedOption() != null ? saved.getSelectedOption().getId() : null,
                saved.getValueTextEquals(),
                saved.getPriority());

        logEnd("StepRouteRuleService#create");
        return saved;
    }

    @Transactional(readOnly = true)
    public StepRouteRule getById(Long id) {
        logStart("StepRouteRuleService#getById");
        log.debug("Fetching step route rule id={}", id);

        StepRouteRule rule = stepRouteRuleRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Step route rule not found: " + id));

        logEnd("StepRouteRuleService#getById");
        return rule;
    }

    @Transactional(readOnly = true)
    public List<StepRouteRule> getByFromStepCode(String fromStepCode) {
        logStart("StepRouteRuleService#getByFromStepCode");

        if (fromStepCode == null || fromStepCode.isBlank()) {
            log.warn("Get step route rules rejected: blank fromStepCode");
            throw new IllegalArgumentException("fromStepCode is required");
        }

        String normalized = fromStepCode.trim().toUpperCase();
        log.debug("Fetching step route rules fromStepCode={}", normalized);

        List<StepRouteRule> list = stepRouteRuleRepository.findByFromStepCodeOrderByPriorityAsc(normalized);
        log.debug("Fetched step route rules fromStepCode={} count={}", normalized, list.size());

        logEnd("StepRouteRuleService#getByFromStepCode");
        return list;
    }

    @Transactional(readOnly = true)
    public Page<StepRouteRule> getAll(Pageable pageable) {
        logStart("StepRouteRuleService#getAll");
        Page<StepRouteRule> page = stepRouteRuleRepository.findAll(pageable);
        log.debug("Fetched step route rules: count={}", page.getNumberOfElements());
        logEnd("StepRouteRuleService#getAll");
        return page;
    }

    @Transactional
    public void deleteById(Long id) {
        logStart("StepRouteRuleService#deleteById");
        log.debug("Deleting step route rule id={}", id);

        if (!stepRouteRuleRepository.existsById(id)) {
            throw new NotFoundException("Step route rule not found: " + id);
        }

        stepRouteRuleRepository.deleteById(id);
        log.info("Step route rule deleted: id={}", id);

        logEnd("StepRouteRuleService#deleteById");
    }
}
