package com.cbam.backend.question.service;

import com.cbam.backend.common.exceptions.ConflictException;
import com.cbam.backend.common.exceptions.NotFoundException;
import com.cbam.backend.common.service.AbstractLoggingService;
import com.cbam.backend.question.persistence.entity.Question;
import com.cbam.backend.question.persistence.entity.QuestionOption;
import com.cbam.backend.question.repository.QuestionOptionRepository;
import com.cbam.backend.question.repository.QuestionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import web.dto.response.QuestionOptionDto;

import java.util.List;

@Service
public class QuestionOptionService extends AbstractLoggingService {

    @Autowired
    private QuestionOptionRepository questionOptionRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private QuestionTranslationService questionTranslationService;

    /** {@link #getById(Long)} with the label in {@code lang} (fallback: Bosnian base text). */
    @Transactional(readOnly = true)
    public QuestionOptionDto getByIdLocalized(Long id, String lang) {
        return questionTranslationService.localizeOption(getById(id), lang);
    }

    /** {@link #getByQuestionIdAndCode(Long, String)} with the label in {@code lang} (fallback: Bosnian base text). */
    @Transactional(readOnly = true)
    public QuestionOptionDto getByQuestionIdAndCodeLocalized(Long questionId, String code, String lang) {
        return questionTranslationService.localizeOption(getByQuestionIdAndCode(questionId, code), lang);
    }

    /** {@link #getByQuestionId(Long)} with labels in {@code lang} (fallback: Bosnian base text). */
    @Transactional(readOnly = true)
    public java.util.List<QuestionOptionDto> getByQuestionIdLocalized(Long questionId, String lang) {
        return questionTranslationService.localizeOptions(getByQuestionId(questionId), lang);
    }

    @Transactional
    public QuestionOption create(QuestionOption option) {
        logStart("QuestionOptionService#create");

        if (option == null) {
            log.warn("Create question option rejected: null payload");
            throw new IllegalArgumentException("Question option is required");
        }
        if (option.getQuestion() == null || option.getQuestion().getId() == null) {
            log.warn("Create question option rejected: missing question");
            throw new IllegalArgumentException("Question is required");
        }
        if (option.getCode() == null || option.getCode().isBlank()) {
            log.warn("Create question option rejected: blank code questionId={}", option.getQuestion().getId());
            throw new IllegalArgumentException("Option code is required");
        }
        if (option.getLabel() == null || option.getLabel().isBlank()) {
            log.warn("Create question option rejected: blank label questionId={} code={}", option.getQuestion().getId(), option.getCode());
            throw new IllegalArgumentException("Option label is required");
        }

        Long questionId = option.getQuestion().getId();
        Question questionRef = questionRepository.findById(questionId)
                .orElseThrow(() -> new NotFoundException("Question not found: " + questionId));

        String normalizedCode = option.getCode().trim().toUpperCase();
        option.setCode(normalizedCode);
        option.setQuestion(questionRef);

        if (option.getSortOrder() == null) {
            option.setSortOrder(0);
        }

        if (questionOptionRepository.existsByQuestion_IdAndCode(questionId, normalizedCode)) {
            log.info("Create question option rejected: code already exists questionId={} code={}", questionId, normalizedCode);
            throw new ConflictException("Option code already exists for question: " + normalizedCode);
        }

        QuestionOption saved = questionOptionRepository.save(option);
        log.info("Question option created: id={} questionId={} code={} sortOrder={}",
                saved.getId(), questionId, saved.getCode(), saved.getSortOrder());

        logEnd("QuestionOptionService#create");
        return saved;
    }

    @Transactional(readOnly = true)
    public QuestionOption getById(Long id) {
        logStart("QuestionOptionService#getById");
        log.debug("Fetching question option id={}", id);

        QuestionOption option = questionOptionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Question option not found: " + id));

        logEnd("QuestionOptionService#getById");
        return option;
    }

    @Transactional(readOnly = true)
    public QuestionOption getByQuestionIdAndCode(Long questionId, String code) {
        logStart("QuestionOptionService#getByQuestionIdAndCode");

        if (code == null || code.isBlank()) {
            log.warn("Get question option rejected: blank code questionId={}", questionId);
            throw new IllegalArgumentException("Option code is required");
        }

        String normalizedCode = code.trim().toUpperCase();
        log.debug("Fetching question option questionId={} code={}", questionId, normalizedCode);

        QuestionOption option = questionOptionRepository.findByQuestion_IdAndCode(questionId, normalizedCode)
                .orElseThrow(() -> new NotFoundException("Question option not found for questionId=" + questionId + " code=" + normalizedCode));

        logEnd("QuestionOptionService#getByQuestionIdAndCode");
        return option;
    }

    @Transactional(readOnly = true)
    public List<QuestionOption> getByQuestionId(Long questionId) {
        logStart("QuestionOptionService#getByQuestionId");
        log.debug("Fetching question options questionId={}", questionId);

        List<QuestionOption> list = questionOptionRepository.findByQuestion_IdOrderBySortOrderAsc(questionId);
        log.debug("Fetched question options questionId={}: count={}", questionId, list.size());

        logEnd("QuestionOptionService#getByQuestionId");
        return list;
    }
}
