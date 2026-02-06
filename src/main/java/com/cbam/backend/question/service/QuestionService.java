package com.cbam.backend.question.service;

import com.cbam.backend.calculation_answer.persistence.entity.CalculationAnswer;
import com.cbam.backend.calculation_answer.repository.CalculationAnswerRepository;
import com.cbam.backend.question.persistence.entity.DefaultNextStep;
import com.cbam.backend.question.persistence.entity.StepRouteRule;
import com.cbam.backend.common.exceptions.ConflictException;
import com.cbam.backend.common.exceptions.NotFoundException;
import com.cbam.backend.common.service.AbstractLoggingService;
import com.cbam.backend.question.persistence.entity.Question;
import com.cbam.backend.question.persistence.entity.QuestionOption;
import com.cbam.backend.question.repository.DefaultNextStepRepository;
import com.cbam.backend.question.repository.QuestionOptionRepository;
import com.cbam.backend.question.repository.QuestionRepository;
import com.cbam.backend.question.repository.QuestionWithOptionRow;
import com.cbam.backend.question.repository.StepRouteRuleRepository;
import web.dto.request.QuestionWithOptionsDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class QuestionService extends AbstractLoggingService {

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private CalculationAnswerRepository calculationAnswerRepository;

    @Autowired
    private StepRouteRuleRepository stepRouteRuleRepository;

    @Autowired
    private DefaultNextStepRepository defaultNextStepRepository;

    @Autowired
    private QuestionOptionRepository questionOptionRepository;

    @Transactional
    public Question create(Question question) {
        logStart("QuestionService#create");

        if (question == null) {
            log.warn("Create question rejected: null payload");
            throw new IllegalArgumentException("Question is required");
        }
        if (question.getCode() == null || question.getCode().isBlank()) {
            log.warn("Create question rejected: blank code");
            throw new IllegalArgumentException("Question code is required");
        }
        if (question.getLabel() == null || question.getLabel().isBlank()) {
            log.warn("Create question rejected: blank label code={}", question.getCode());
            throw new IllegalArgumentException("Question label is required");
        }
        if (question.getStepCode() == null || question.getStepCode().isBlank()) {
            log.warn("Create question rejected: blank stepCode code={}", question.getCode());
            throw new IllegalArgumentException("Question stepCode is required");
        }

        String normalizedCode = question.getCode().trim().toUpperCase();
        question.setCode(normalizedCode);

        if (questionRepository.existsByCode(normalizedCode)) {
            log.info("Create question rejected: code already exists code={}", normalizedCode);
            throw new ConflictException("Question code already exists: " + normalizedCode);
        }

        if (question.getIsRouting() == null) {
            question.setIsRouting(false);
        }

        Question saved = questionRepository.save(question);
        log.info("Question created: id={} code={} type={} stepCode={} sortOrder={} isRouting={}",
                saved.getId(),
                saved.getCode(),
                saved.getQuestionType(),
                saved.getStepCode(),
                saved.getSortOrder(),
                saved.getIsRouting());

        logEnd("QuestionService#create");
        return saved;
    }

    @Transactional(readOnly = true)
    public List<Question> getAll() {
        logStart("QuestionService#getAll");
        List<Question> list = questionRepository.findAllByOrderByStepCodeAscSortOrderAsc();
        log.debug("Fetched questions: count={}", list.size());
        logEnd("QuestionService#getAll");
        return list;
    }

    @Transactional(readOnly = true)
    public Question getById(Long id) {
        logStart("QuestionService#getById");
        log.debug("Fetching question id={}", id);

        Question q = questionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Question not found: " + id));

        logEnd("QuestionService#getById");
        return q;
    }

    @Transactional(readOnly = true)
    public Question getByCode(String code) {
        logStart("QuestionService#getByCode");

        if (code == null || code.isBlank()) {
            log.warn("Get question rejected: blank code");
            throw new IllegalArgumentException("Question code is required");
        }

        String normalizedCode = code.trim().toUpperCase();
        log.debug("Fetching question code={}", normalizedCode);

        Question q = questionRepository.findByCode(normalizedCode)
                .orElseThrow(() -> new NotFoundException("Question not found: " + normalizedCode));

        logEnd("QuestionService#getByCode");
        return q;
    }

    @Transactional(readOnly = true)
    public List<Question> getByStepCode(String stepCode) {
        logStart("QuestionService#getByStepCode");

        if (stepCode == null || stepCode.isBlank()) {
            log.warn("Get questions rejected: blank stepCode");
            throw new IllegalArgumentException("stepCode is required");
        }

        String normalizedStepCode = stepCode.trim().toUpperCase();
        log.debug("Fetching questions stepCode={}", normalizedStepCode);

        List<Question> list = questionRepository.findByStepCodeOrderBySortOrderAsc(normalizedStepCode);
        log.debug("Fetched questions stepCode={}: count={}", normalizedStepCode, list.size());

        logEnd("QuestionService#getByStepCode");
        return list;
    }

    public static class NextStepResult {
        public String fromStepCode;
        public String toStepCode;
        public List<QuestionWithOptionsDto> questions;
    }

    @Transactional(readOnly = true)
    public NextStepResult resolveNextStepWithQuestions(Long calculationId, String fromStepCode) {
        logStart("QuestionService#resolveNextStepWithQuestions");

        if (calculationId == null) {
            log.warn("Resolve next step rejected: calculationId is null");
            throw new IllegalArgumentException("calculationId is required");
        }
        if (fromStepCode == null || fromStepCode.isBlank()) {
            log.warn("Resolve next step rejected: blank fromStepCode");
            throw new IllegalArgumentException("fromStepCode is required");
        }

        String normalizedFromStep = fromStepCode.trim().toUpperCase();
        log.debug("Resolving next step: calculationId={} fromStepCode={}", calculationId, normalizedFromStep);

        // 1) find routing question in this step
        List<Question> stepQuestions = questionRepository.findByStepCodeOrderBySortOrderAsc(normalizedFromStep);
        var routingQuestionOpt = stepQuestions.stream()
                .filter(q -> Boolean.TRUE.equals(q.getIsRouting()))
                .findFirst();

        String toStepCode;
        if (routingQuestionOpt.isEmpty()) {
            // No routing question: use default_next_step (e.g. FUEL_INPUT, ALU_EMISSIONS_INPUT -> ALU_ANODE_TYPE)
            DefaultNextStep defaultNext = defaultNextStepRepository.findByFromStepCode(normalizedFromStep)
                    .orElseThrow(() -> new NotFoundException("No routing question and no default next step for: " + normalizedFromStep));
            toStepCode = defaultNext.getToStepCode();
            log.info("Default next step: fromStepCode={} -> toStepCode={}", normalizedFromStep, toStepCode);
        } else {
            Question routingQuestion = routingQuestionOpt.get();
            // 2) find the answer for that routing question
            CalculationAnswer answer = calculationAnswerRepository
                    .findFirstByCalculation_IdAndQuestion_Id(calculationId, routingQuestion.getId())
                    .orElseThrow(() -> new NotFoundException(
                            "No answer found for routing question. calculationId=" + calculationId + " questionId=" + routingQuestion.getId()
                    ));

            Long selectedOptionId = answer.getSelectedOption() != null ? answer.getSelectedOption().getId() : null;
            String valueText = answer.getValueText();

            // If frontend saved only valueText (option code), resolve selectedOptionId for rule lookup
            if (selectedOptionId == null && valueText != null && !valueText.isBlank()) {
                Optional<QuestionOption> option = questionOptionRepository.findByQuestion_IdAndCode(routingQuestion.getId(), valueText.trim());
                if (option.isPresent()) {
                    selectedOptionId = option.get().getId();
                }
            }

            // 3) find matching rule
            StepRouteRule matchedRule = null;

            if (selectedOptionId != null) {
                List<StepRouteRule> rules = stepRouteRuleRepository
                        .findByFromStepCodeAndSelectedOption_IdOrderByPriorityAsc(normalizedFromStep, selectedOptionId);
                if (!rules.isEmpty()) {
                    matchedRule = rules.get(0);
                }
            }
            if (matchedRule == null && valueText != null) {
                List<StepRouteRule> rules = stepRouteRuleRepository
                        .findByFromStepCodeAndValueTextEqualsOrderByPriorityAsc(normalizedFromStep, valueText);
                if (!rules.isEmpty()) {
                    matchedRule = rules.get(0);
                }
            }

            if (matchedRule == null) {
                log.warn("No StepRouteRule matched: calculationId={} fromStepCode={} questionId={} selectedOptionId={} valueText={}",
                        calculationId, normalizedFromStep, routingQuestion.getId(), selectedOptionId, valueText);
                throw new NotFoundException("No route rule matched for step: " + normalizedFromStep);
            }

            toStepCode = matchedRule.getToStepCode();
            log.info("Routing resolved: calculationId={} fromStepCode={} -> toStepCode={} ruleId={}",
                    calculationId, normalizedFromStep, toStepCode, matchedRule.getId());
        }

        // 4) fetch questions for next step (COMPLETE = no questions, wizard done)
        List<QuestionWithOptionsDto> nextStepQuestions = "COMPLETE".equalsIgnoreCase(toStepCode)
                ? List.of()
                : getQuestionsWithOptionsByStepCode(toStepCode);

        NextStepResult result = new NextStepResult();
        result.fromStepCode = normalizedFromStep;
        result.toStepCode = toStepCode;
        result.questions = nextStepQuestions;

        logEnd("QuestionService#resolveNextStepWithQuestions");
        return result;
    }

    @Transactional(readOnly = true)
    public List<QuestionWithOptionsDto> getQuestionsWithOptionsByStepCode(String stepCode) {
        logStart("QuestionService#getQuestionsWithOptionsByStepCode");

        if (stepCode == null || stepCode.isBlank()) {
            log.warn("Get questions with options rejected: blank stepCode");
            throw new IllegalArgumentException("stepCode is required");
        }

        String normalizedStepCode = stepCode.trim().toUpperCase();
        log.debug("Fetching questions with options stepCode={}", normalizedStepCode);

        List<QuestionWithOptionRow> rows = questionRepository.findQuestionsWithOptionsByStepCode(normalizedStepCode);

        Map<Long, QuestionWithOptionsDto> grouped = new LinkedHashMap<>();
        for (QuestionWithOptionRow r : rows) {
            QuestionWithOptionsDto q = grouped.computeIfAbsent(r.getId(), id -> {
                QuestionWithOptionsDto dto = new QuestionWithOptionsDto();
                dto.id = r.getId();
                dto.code = r.getCode();
                dto.label = r.getLabel();
                dto.helpText = r.getHelpText();
                dto.questionType = r.getQuestionType();
                dto.sortOrder = r.getSortOrder();
                dto.isRouting = r.getIsRouting();
                dto.required = r.getRequired() != null ? r.getRequired() : true;
                return dto;
            });

            if (r.getOptionId() != null) {
                QuestionWithOptionsDto.OptionDto opt = new QuestionWithOptionsDto.OptionDto();
                opt.id = r.getOptionId();
                opt.code = r.getOptionCode();
                opt.label = r.getOptionLabel();
                opt.sortOrder = r.getOptionSortOrder();
                q.options.add(opt);
            }
        }

        List<QuestionWithOptionsDto> result = List.copyOf(grouped.values());
        log.debug("Fetched questions with options stepCode={} count={}", normalizedStepCode, result.size());

        logEnd("QuestionService#getQuestionsWithOptionsByStepCode");
        return result;
    }

}