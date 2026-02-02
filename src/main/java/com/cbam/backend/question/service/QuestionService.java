package com.cbam.backend.question.service;

import com.cbam.backend.common.exceptions.ConflictException;
import com.cbam.backend.common.exceptions.NotFoundException;
import com.cbam.backend.common.service.AbstractLoggingService;
import com.cbam.backend.question.persistence.entity.Question;
import com.cbam.backend.question.repository.QuestionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class QuestionService extends AbstractLoggingService {

    @Autowired
    private QuestionRepository questionRepository;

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

        Question saved = questionRepository.save(question);
        log.info("Question created: id={} code={} type={} stepCode={} sortOrder={}",
                saved.getId(), saved.getCode(), saved.getQuestionType(), saved.getStepCode(), saved.getSortOrder());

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
}
