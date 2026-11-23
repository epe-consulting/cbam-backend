package com.cbam.backend.calculation_answer.service;

import com.cbam.backend.calculation_answer.persistence.entity.CalculationAnswer;
import com.cbam.backend.calculation_answer.repository.CalculationAnswerRepository;
import com.cbam.backend.common.exceptions.NotFoundException;
import com.cbam.backend.emissions.persistence.entity.EmissionFactor;
import com.cbam.backend.emissions.repository.EmissionFactorRepository;
import com.cbam.backend.question.persistence.entity.QuestionOption;
import com.cbam.backend.question.repository.QuestionOptionRepository;
import com.cbam.backend.question.service.QuestionTranslationService;
import com.cbam.backend.common.i18n.SupportedLanguages;
import com.cbam.backend.common.service.AbstractLoggingService;
import web.dto.response.ProductInfoSummaryResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class CalculationAnswerService extends AbstractLoggingService {

    @Autowired
    private CalculationAnswerRepository calculationAnswerRepository;

    @Autowired
    private EmissionFactorRepository emissionFactorRepository;

    @Autowired
    private QuestionOptionRepository questionOptionRepository;

    @Autowired
    private QuestionTranslationService questionTranslationService;

    /**
     * Creates or updates the answer for the (calculation, question) pair.
     * This matches the unique index: (calculation_id, question_id).
     */
    @Transactional
    public CalculationAnswer upsert(CalculationAnswer answer) {
        logStart("CalculationAnswerService#upsert");

        if (answer == null) {
            log.warn("Upsert calculation answer rejected: null payload");
            throw new IllegalArgumentException("Calculation answer is required");
        }
        if (answer.getCalculation() == null || answer.getCalculation().getId() == null) {
            log.warn("Upsert calculation answer rejected: missing calculation");
            throw new IllegalArgumentException("Calculation is required");
        }
        if (answer.getQuestion() == null || answer.getQuestion().getId() == null) {
            log.warn("Upsert calculation answer rejected: missing question");
            throw new IllegalArgumentException("Question is required");
        }
        if (answer.getValueText() == null) {
            log.warn("Upsert calculation answer rejected: null valueText calcId={} questionId={}",
                    answer.getCalculation().getId(), answer.getQuestion().getId());
            throw new IllegalArgumentException("valueText is required");
        }

        Long calculationId = answer.getCalculation().getId();
        Long questionId = answer.getQuestion().getId();
        String valueText = answer.getValueText();

        // Resolve emission_factor_id from API payload to entity reference for persistence
        if (answer.getEmissionFactorId() != null) {
            EmissionFactor ref = emissionFactorRepository.getReferenceById(answer.getEmissionFactorId());
            answer.setEmissionFactor(ref);
        }

        // When frontend sends valueText as option code (SINGLE_CHOICE), resolve selected_option_id so next-step routing works.
        // Constraint ck_answer_has_value requires exactly one of value_text or selected_option_id; store only selected_option_id.
        if (valueText != null && !valueText.isBlank()) {
            Optional<QuestionOption> option = questionOptionRepository.findByQuestion_IdAndCode(questionId, valueText.trim());
            if (option.isPresent()) {
                answer.setSelectedOption(option.get());
                answer.setValueText(null);
            }
        }

        // Pass-code-aware dedup: if passCode is set, find existing answer for (calc, question, passCode) and update it.
        // If passCode is null, always insert a new row (supports multi-entry fuel steps).
        CalculationAnswer saved;
        String passCode = answer.getPassCode();
        if (passCode != null && !passCode.isBlank()) {
            List<CalculationAnswer> existing = calculationAnswerRepository
                    .findByCalculationIdAndQuestionIdAndPassCode(calculationId, questionId, passCode);
            if (!existing.isEmpty()) {
                CalculationAnswer toUpdate = existing.get(existing.size() - 1);
                toUpdate.setValueText(answer.getValueText());
                toUpdate.setSelectedOption(answer.getSelectedOption());
                toUpdate.setEmissionFactor(answer.getEmissionFactor());
                toUpdate.setPassCode(passCode);
                saved = calculationAnswerRepository.save(toUpdate);
            } else {
                saved = calculationAnswerRepository.save(answer);
            }
        } else {
            saved = calculationAnswerRepository.save(answer);
        }

        String questionCode = saved.getQuestion() != null ? saved.getQuestion().getCode() : "?";
        String optionCode = saved.getSelectedOption() != null ? saved.getSelectedOption().getCode() : null;
        log.info("ANSWER SAVED: id={} calcId={} questionId={} questionCode={} valueText={} selectedOptionCode={} emissionFactorId={}",
                saved.getId(), calculationId, questionId, questionCode,
                saved.getValueText(), optionCode,
                saved.getEmissionFactor() != null ? saved.getEmissionFactor().getId() : null);

        logEnd("CalculationAnswerService#upsert");
        return saved;
    }

    @Transactional(readOnly = true)
    public CalculationAnswer getById(Long id) {
        logStart("CalculationAnswerService#getById");
        log.debug("Fetching calculation answer id={}", id);

        CalculationAnswer a = calculationAnswerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Calculation answer not found: " + id));

        logEnd("CalculationAnswerService#getById");
        return a;
    }

    @Transactional(readOnly = true)
    public CalculationAnswer getByCalculationIdAndQuestionId(Long calculationId, Long questionId) {
        logStart("CalculationAnswerService#getByCalculationIdAndQuestionId");
        log.debug("Fetching calculation answer calcId={} questionId={}", calculationId, questionId);

        CalculationAnswer a = calculationAnswerRepository.findFirstByCalculation_IdAndQuestion_Id(calculationId, questionId)
                .orElseThrow(() -> new NotFoundException(
                        "Calculation answer not found for calcId=" + calculationId + " questionId=" + questionId
                ));

        logEnd("CalculationAnswerService#getByCalculationIdAndQuestionId");
        return a;
    }

    /**
     * Deletes all calculation_answer rows for the given calculation and question IDs (e.g. when user presses Back from a step).
     */
    @Transactional
    public int deleteByCalculationIdAndQuestionIds(Long calculationId, List<Long> questionIds) {
        logStart("CalculationAnswerService#deleteByCalculationIdAndQuestionIds");
        if (calculationId == null || questionIds == null || questionIds.isEmpty()) {
            logEnd("CalculationAnswerService#deleteByCalculationIdAndQuestionIds");
            return 0;
        }
        int deleted = calculationAnswerRepository.deleteByCalculation_IdAndQuestion_IdIn(calculationId, questionIds);
        log.info("ANSWERS DELETED: calcId={} questionIds={} deletedCount={}", calculationId, questionIds, deleted);
        logEnd("CalculationAnswerService#deleteByCalculationIdAndQuestionIds");
        return deleted;
    }

    /**
     * Back on a step that is visited several times (aluminium flue gas: primary, secondary and products
     * stage): deletes only the answers of the latest visit, i.e. rows of the step's questions with
     * id >= the latest answer id of the anchor question (saved first on every visit). Earlier visits
     * are kept. No anchor answer: nothing is deleted.
     */
    @Transactional
    public int deleteLatestVisit(Long calculationId, List<Long> questionIds, Long anchorQuestionId) {
        logStart("CalculationAnswerService#deleteLatestVisit");
        if (calculationId == null || questionIds == null || questionIds.isEmpty() || anchorQuestionId == null) {
            logEnd("CalculationAnswerService#deleteLatestVisit");
            return 0;
        }
        Long minId = calculationAnswerRepository.findByCalculation_IdAndQuestion_IdOrderByIdAsc(calculationId, anchorQuestionId).stream()
                .filter(a -> a.getQuestion() != null && anchorQuestionId.equals(a.getQuestion().getId()))
                .map(CalculationAnswer::getId)
                .max(Long::compareTo)
                .orElse(null);
        if (minId == null) {
            logEnd("CalculationAnswerService#deleteLatestVisit");
            return 0;
        }
        int deleted = calculationAnswerRepository.deleteLatestVisit(calculationId, questionIds, minId);
        log.info("LATEST VISIT ANSWERS DELETED: calcId={} questionIds={} fromAnswerId={} deletedCount={}",
                calculationId, questionIds, minId, deleted);
        logEnd("CalculationAnswerService#deleteLatestVisit");
        return deleted;
    }

    @Transactional(readOnly = true)
    public List<CalculationAnswer> getByCalculationId(Long calculationId) {
        logStart("CalculationAnswerService#getByCalculationId");
        log.debug("Fetching calculation answers calcId={}", calculationId);

        List<CalculationAnswer> list = calculationAnswerRepository.findByCalculation_IdOrderByIdAsc(calculationId);
        log.debug("Fetched calculation answers calcId={}: count={}", calculationId, list.size());

        logEnd("CalculationAnswerService#getByCalculationId");
        return list;
    }

    /**
     * Returns all calculation_answer rows for the given calculation and question (e.g. multiple precursor entries).
     */
    @Transactional(readOnly = true)
    public List<CalculationAnswer> getByCalculationIdAndQuestionIdList(Long calculationId, Long questionId) {
        logStart("CalculationAnswerService#getByCalculationIdAndQuestionIdList");
        log.debug("Fetching calculation answers calcId={} questionId={}", calculationId, questionId);

        List<CalculationAnswer> list = calculationAnswerRepository.findByCalculation_IdAndQuestion_IdOrderByIdAsc(calculationId, questionId);
        log.debug("Fetched calculation answers: count={}", list.size());

        logEnd("CalculationAnswerService#getByCalculationIdAndQuestionIdList");
        return list;
    }

    /**
     * Returns calculation answers as flat maps with human-readable labels.
     * Runs inside a transaction so lazy-loaded emissionFactor can be accessed.
     */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getDetailsByCalculationId(Long calculationId) {
        return getDetailsByCalculationId(calculationId, SupportedLanguages.DEFAULT);
    }

    /**
     * Same as {@link #getDetailsByCalculationId(Long)}; questionLabel and the option label in answerValue
     * are in {@code lang} (fallback: Bosnian base text). Codes and stored values are unchanged.
     */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getDetailsByCalculationId(Long calculationId, String lang) {
        logStart("CalculationAnswerService#getDetailsByCalculationId");

        List<CalculationAnswer> list = calculationAnswerRepository.findByCalculation_IdOrderByIdAsc(calculationId);
        List<Map<String, Object>> details = new java.util.ArrayList<>();

        String language = SupportedLanguages.match(lang);
        if (language == null) {
            language = SupportedLanguages.DEFAULT;
        }
        Map<Long, QuestionTranslationService.QuestionText> questionTexts = questionTranslationService.findQuestionTexts(
                list.stream().filter(a -> a.getQuestion() != null).map(a -> a.getQuestion().getId()).toList(), language);
        Map<Long, String> optionLabels = questionTranslationService.findOptionLabels(
                list.stream().filter(a -> a.getSelectedOption() != null).map(a -> a.getSelectedOption().getId()).toList(), language);

        for (CalculationAnswer a : list) {
            Map<String, Object> row = new java.util.LinkedHashMap<>();
            row.put("id", a.getId());

            if (a.getQuestion() != null) {
                row.put("questionCode", a.getQuestion().getCode());
                QuestionTranslationService.QuestionText text = questionTexts.get(a.getQuestion().getId());
                row.put("questionLabel", QuestionTranslationService.firstNonBlank(
                        text != null ? text.label() : null, a.getQuestion().getLabel()));
            } else {
                row.put("questionCode", null);
                row.put("questionLabel", null);
            }

            if (a.getSelectedOption() != null) {
                row.put("answerType", "OPTION");
                row.put("answerValue", QuestionTranslationService.firstNonBlank(
                        optionLabels.get(a.getSelectedOption().getId()), a.getSelectedOption().getLabel()));
                row.put("answerCode", a.getSelectedOption().getCode());
            } else {
                row.put("answerType", "VALUE");
                row.put("answerValue", a.getValueText());
                row.put("answerCode", null);
            }

            // Lazy-load emission factor within this transaction
            if (a.getEmissionFactor() != null) {
                var ef = a.getEmissionFactor();
                row.put("emissionFactorId", ef.getId());
                row.put("emissionFactorName", ef.getEmissionFactorName());
                row.put("emissionFactorSector", ef.getSector());
                row.put("emissionFactorSubsector", ef.getSubsector());
            } else {
                row.put("emissionFactorId", null);
                row.put("emissionFactorName", null);
                row.put("emissionFactorSector", null);
                row.put("emissionFactorSubsector", null);
            }

            row.put("passCode", a.getPassCode());
            row.put("createdAt", a.getCreatedAt());
            details.add(row);
        }

        logEnd("CalculationAnswerService#getDetailsByCalculationId");
        return details;
    }

    @Transactional(readOnly = true)
    public List<CalculationAnswer> getByQuestionId(Long questionId) {
        logStart("CalculationAnswerService#getByQuestionId");
        log.debug("Fetching calculation answers questionId={}", questionId);

        List<CalculationAnswer> list = calculationAnswerRepository.findByQuestion_IdOrderByIdAsc(questionId);
        log.debug("Fetched calculation answers questionId={}: count={}", questionId, list.size());

        logEnd("CalculationAnswerService#getByQuestionId");
        return list;
    }

    /**
     * Returns compact PRODUCT_INFO values (category + reporting period) from calculation_answer.
     * If multiple rows exist per question, latest value wins.
     */
    @Transactional(readOnly = true)
    public ProductInfoSummaryResponse getProductInfoSummaryByCalculationId(Long calculationId) {
        logStart("CalculationAnswerService#getProductInfoSummaryByCalculationId");
        List<CalculationAnswer> list = calculationAnswerRepository.findByCalculation_IdOrderByIdAsc(calculationId);

        String productCategory = null;
        String reportingPeriodFrom = null;
        String reportingPeriodTo = null;

        for (CalculationAnswer answer : list) {
            if (answer.getQuestion() == null || answer.getQuestion().getCode() == null) {
                continue;
            }
            String questionCode = answer.getQuestion().getCode();
            String value = answer.getValueText();
            switch (questionCode) {
                case "CBAM_PRODUCT_CATEGORY":
                    productCategory = value;
                    break;
                case "CBAM_REPORTING_PERIOD_FROM":
                    reportingPeriodFrom = value;
                    break;
                case "CBAM_REPORTING_PERIOD_TO":
                    reportingPeriodTo = value;
                    break;
                default:
                    break;
            }
        }

        ProductInfoSummaryResponse summary = new ProductInfoSummaryResponse(
                productCategory,
                reportingPeriodFrom,
                reportingPeriodTo
        );
        logEnd("CalculationAnswerService#getProductInfoSummaryByCalculationId");
        return summary;
    }
}
