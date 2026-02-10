package com.cbam.backend.question.service;

import com.cbam.backend.calculation_answer.persistence.entity.CalculationAnswer;
import com.cbam.backend.calculation_answer.repository.CalculationAnswerRepository;
import com.cbam.backend.question.persistence.entity.DefaultNextStep;
import com.cbam.backend.question.persistence.entity.StepRouteRule;
import com.cbam.backend.common.exceptions.ConflictException;
import com.cbam.backend.common.exceptions.NotFoundException;
import com.cbam.backend.common.flow.SabirnaTackaFlow;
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
            // No routing question on this step.
            // Check for cross-step routing rules (e.g. SABIRNA_TACKA referencing earlier questions).
            toStepCode = resolveCrossStepRouting(calculationId, normalizedFromStep);
            if (toStepCode == null) {
                // Fall back to default_next_step
                DefaultNextStep defaultNext = defaultNextStepRepository.findByFromStepCode(normalizedFromStep)
                        .orElseThrow(() -> new NotFoundException("No routing question and no default next step for: " + normalizedFromStep));
                toStepCode = defaultNext.getToStepCode();

                // ALU_PRODUCTS_FUEL_INPUT: prvi put (prije precursors) → ALU_ANODE_TYPE (full primary path);
                // drugi put (nakon precursors) → ALU_ELECTRICITY_SOURCE (direktno na el. energiju, bez anode/PFC/flue gas).
                if ("ALU_PRODUCTS_FUEL_INPUT".equals(normalizedFromStep) && hasPrecursorAnswer(calculationId)) {
                    toStepCode = "ALU_ELECTRICITY_SOURCE";
                    log.info("Products flow second pass: ALU_PRODUCTS_FUEL_INPUT -> ALU_ELECTRICITY_SOURCE (precursors done)");
                } else {
                    log.info("Default next step: fromStepCode={} -> toStepCode={}", normalizedFromStep, toStepCode);
                }
            }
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

            // Products put (vlastita, NE, primarni): "Imam stvarne podatke" vodi na formu goriva za proizvode
            // (ALU_PRODUCTS_FUEL_INPUT – vrsta, količina, jedinica), ne na unwrought FUEL_INPUT (sector/subsector/emission factor).
            if ("ALU_DATA".equals(normalizedFromStep) && "FUEL_INPUT".equals(toStepCode)
                    && isProductsOwnNoFlow(calculationId)) {
                toStepCode = "ALU_PRODUCTS_FUEL_INPUT";
                log.info("Products own+NE flow: ALU_DATA (stvarne podatke) -> ALU_PRODUCTS_FUEL_INPUT");
            } else {
                log.info("Routing resolved: calculationId={} fromStepCode={} -> toStepCode={} ruleId={}",
                        calculationId, normalizedFromStep, toStepCode, matchedRule.getId());
            }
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

    /**
     * Evaluate cross-step routing rules for a step that has NO routing question of its own
     * (e.g. SABIRNA_TACKA). Rules reference questions from earlier steps; we look up saved
     * answers for the current calculation and check if any rule matches.
     *
     * For SABIRNA_TACKA specifically, the {@link SabirnaTackaFlow} enum is evaluated first
     * (multi-condition checks). If no enum flow matches, DB step_route_rules are checked.
     *
     * @return the toStepCode if a rule matched, or null if no rule matched (caller falls back to default_next_step)
     */
    private String resolveCrossStepRouting(Long calculationId, String fromStepCode) {
        // ── SABIRNA_TACKA: evaluate enum-based multi-condition routing first ──
        if ("SABIRNA_TACKA".equals(fromStepCode)) {
            String enumResult = resolveSabirnaTackaFromEnum(calculationId);
            if (enumResult != null) {
                return enumResult;
            }
        }

        // ── Generic: evaluate DB step_route_rules referencing external questions ──
        List<StepRouteRule> rules = stepRouteRuleRepository.findByFromStepCodeOrderByPriorityAsc(fromStepCode);
        if (rules.isEmpty()) {
            return null;
        }
        log.debug("Evaluating {} cross-step routing rule(s) for fromStepCode={}", rules.size(), fromStepCode);

        for (StepRouteRule rule : rules) {
            Long ruleQuestionId = rule.getQuestion().getId();
            Optional<CalculationAnswer> answerOpt = calculationAnswerRepository
                    .findFirstByCalculation_IdAndQuestion_Id(calculationId, ruleQuestionId);
            if (answerOpt.isEmpty()) {
                continue; // no answer for this question – rule cannot match
            }
            CalculationAnswer answer = answerOpt.get();
            Long selectedOptionId = answer.getSelectedOption() != null ? answer.getSelectedOption().getId() : null;
            String valueText = answer.getValueText();

            // Resolve selectedOptionId from valueText (option code) if FE saved code as text
            if (selectedOptionId == null && valueText != null && !valueText.isBlank()) {
                Optional<QuestionOption> option = questionOptionRepository
                        .findByQuestion_IdAndCode(ruleQuestionId, valueText.trim());
                if (option.isPresent()) {
                    selectedOptionId = option.get().getId();
                }
            }

            // Check option-based match
            if (rule.getSelectedOption() != null && selectedOptionId != null
                    && rule.getSelectedOption().getId().equals(selectedOptionId)) {
                log.info("Cross-step routing matched: fromStepCode={} ruleId={} questionId={} optionId={} -> toStepCode={}",
                        fromStepCode, rule.getId(), ruleQuestionId, selectedOptionId, rule.getToStepCode());
                return rule.getToStepCode();
            }

            // Check value-text-based match
            if (rule.getValueTextEquals() != null && valueText != null
                    && rule.getValueTextEquals().equals(valueText)) {
                log.info("Cross-step routing matched (valueText): fromStepCode={} ruleId={} questionId={} valueText={} -> toStepCode={}",
                        fromStepCode, rule.getId(), ruleQuestionId, valueText, rule.getToStepCode());
                return rule.getToStepCode();
            }
        }

        log.debug("No cross-step routing rule matched for fromStepCode={}", fromStepCode);
        return null;
    }

    /**
     * Iterate all {@link SabirnaTackaFlow} enum values. For each flow, check whether
     * ALL conditions (question_code → expected option_code) match the saved answers
     * for this calculation. First match wins.
     *
     * @return the destination step code, or null if no flow matched.
     */
    private String resolveSabirnaTackaFromEnum(Long calculationId) {
        log.debug("Evaluating SabirnaTackaFlow enum for calculationId={}", calculationId);

        for (SabirnaTackaFlow flow : SabirnaTackaFlow.values()) {
            boolean allConditionsMet = true;

            for (Map.Entry<String, String> condition : flow.conditions().entrySet()) {
                String questionCode = condition.getKey();
                String expected = condition.getValue();

                // Look up question by code
                Optional<Question> questionOpt = questionRepository.findByCode(questionCode);
                if (questionOpt.isEmpty()) {
                    allConditionsMet = false;
                    break;
                }
                Long questionId = questionOpt.get().getId();

                // Look up saved answer
                Optional<CalculationAnswer> answerOpt = calculationAnswerRepository
                        .findFirstByCalculation_IdAndQuestion_Id(calculationId, questionId);
                boolean hasAnswer = answerOpt.isPresent();

                // "!" (NONE) = no answer must exist (user has NOT been through that step)
                if (SabirnaTackaFlow.NONE.equals(expected)) {
                    if (hasAnswer) { allConditionsMet = false; break; }
                    continue; // no answer = condition met
                }

                // "*" (ANY) = any answer must exist (user HAS been through that step)
                if (SabirnaTackaFlow.ANY.equals(expected)) {
                    if (!hasAnswer) { allConditionsMet = false; break; }
                    continue; // has answer = condition met
                }

                // Exact option code match
                if (!hasAnswer) { allConditionsMet = false; break; }
                if (!answerMatchesOptionCode(answerOpt.get(), questionId, expected)) {
                    allConditionsMet = false;
                    break;
                }
            }

            if (allConditionsMet) {
                // Red u step_route_rule ima value_text_equals = flowCode; to_step_code iz tog reda
                Optional<StepRouteRule> ruleOpt = stepRouteRuleRepository.findByFromStepCodeAndValueTextEquals("SABIRNA_TACKA", flow.flowCode());
                String toStep = ruleOpt.map(StepRouteRule::getToStepCode).orElse(flow.toStepCode());
                log.info("SabirnaTackaFlow matched: flow={} -> toStepCode={} (from {})", flow.flowCode(), toStep, ruleOpt.isPresent() ? "DB" : "enum fallback");
                return toStep;
            }
        }

        log.debug("No SabirnaTackaFlow matched for calculationId={}", calculationId);
        return null;
    }

    /** Provjeri da li su prekursori već popunjeni (ALU_PRECURSOR_ENTRY ima odgovor). */
    private boolean hasPrecursorAnswer(Long calculationId) {
        Optional<Question> q = questionRepository.findByCode("ALU_PRECURSOR_ENTRY");
        if (q.isEmpty()) return false;
        return calculationAnswerRepository.findFirstByCalculation_IdAndQuestion_Id(calculationId, q.get().getId()).isPresent();
    }

    /** Products put: vlastita proizvodnja + NE (nemam izračunate emisije). */
    private boolean isProductsOwnNoFlow(Long calculationId) {
        Optional<Question> qDecl = questionRepository.findByCode("ALU_DECLARATION_PRODUCT");
        Optional<Question> qOwn = questionRepository.findByCode("ALU_OWN_EMBEDDED_EMISSIONS");
        if (qDecl.isEmpty() || qOwn.isEmpty()) return false;
        Optional<CalculationAnswer> aDecl = calculationAnswerRepository.findFirstByCalculation_IdAndQuestion_Id(calculationId, qDecl.get().getId());
        Optional<CalculationAnswer> aOwn = calculationAnswerRepository.findFirstByCalculation_IdAndQuestion_Id(calculationId, qOwn.get().getId());
        if (aDecl.isEmpty() || aOwn.isEmpty()) return false;
        boolean isProducts = "ALU_PRODUCTS".equals(aDecl.get().getValueText())
                || (aDecl.get().getSelectedOption() != null && "ALU_PRODUCTS".equals(aDecl.get().getSelectedOption().getCode()));
        boolean isNo = "NO".equals(aOwn.get().getValueText())
                || (aOwn.get().getSelectedOption() != null && "NO".equals(aOwn.get().getSelectedOption().getCode()));
        return isProducts && isNo;
    }

    /**
     * Check whether a saved answer matches an expected option code.
     * Handles both cases: FE saved option code as valueText, or FE saved selectedOptionId.
     */
    private boolean answerMatchesOptionCode(CalculationAnswer answer, Long questionId, String expectedOptionCode) {
        // 1) Direct match: valueText equals the option code
        if (expectedOptionCode.equals(answer.getValueText())) {
            return true;
        }

        // 2) selectedOption match: look up the expected option by code and compare IDs
        if (answer.getSelectedOption() != null) {
            Optional<QuestionOption> expectedOpt = questionOptionRepository
                    .findByQuestion_IdAndCode(questionId, expectedOptionCode);
            if (expectedOpt.isPresent() && expectedOpt.get().getId().equals(answer.getSelectedOption().getId())) {
                return true;
            }
        }

        return false;
    }

}