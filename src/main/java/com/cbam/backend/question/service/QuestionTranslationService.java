package com.cbam.backend.question.service;

import com.cbam.backend.common.i18n.SupportedLanguages;
import com.cbam.backend.question.persistence.entity.Question;
import com.cbam.backend.question.persistence.entity.QuestionOption;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import web.dto.response.QuestionDto;
import web.dto.response.QuestionOptionDto;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Reads translated questionnaire texts (tables question_translation / question_option_translation,
 * pre/038) and builds localized DTOs. A missing translation, or a missing field of a translation,
 * falls back to the Bosnian base text in question / question_option.
 */
@Service
public class QuestionTranslationService {

    /** Translated label / help text of one question; either field may be null. */
    public record QuestionText(String label, String helpText) {
    }

    @Autowired
    private NamedParameterJdbcTemplate jdbc;

    @Transactional(readOnly = true)
    public Map<Long, QuestionText> findQuestionTexts(Collection<Long> questionIds, String lang) {
        Map<Long, QuestionText> result = new HashMap<>();
        List<Long> ids = questionIds == null ? List.of() : questionIds.stream().filter(Objects::nonNull).distinct().toList();
        if (ids.isEmpty() || lang == null) {
            return result;
        }
        jdbc.query("""
                SELECT question_id, label, help_text
                FROM question_translation
                WHERE lang = :lang AND question_id IN (:ids)
                """,
                new MapSqlParameterSource().addValue("lang", lang).addValue("ids", ids),
                rs -> {
                    result.put(rs.getLong("question_id"), new QuestionText(rs.getString("label"), rs.getString("help_text")));
                });
        return result;
    }

    @Transactional(readOnly = true)
    public Map<Long, String> findOptionLabels(Collection<Long> optionIds, String lang) {
        Map<Long, String> result = new HashMap<>();
        List<Long> ids = optionIds == null ? List.of() : optionIds.stream().filter(Objects::nonNull).distinct().toList();
        if (ids.isEmpty() || lang == null) {
            return result;
        }
        jdbc.query("""
                SELECT option_id, label
                FROM question_option_translation
                WHERE lang = :lang AND option_id IN (:ids)
                """,
                new MapSqlParameterSource().addValue("lang", lang).addValue("ids", ids),
                rs -> {
                    result.put(rs.getLong("option_id"), rs.getString("label"));
                });
        return result;
    }

    public List<QuestionDto> localizeQuestions(List<Question> questions, String lang) {
        Map<Long, QuestionText> texts = findQuestionTexts(questions.stream().map(Question::getId).toList(), normalize(lang));
        return questions.stream().map(q -> toDto(q, texts.get(q.getId()))).toList();
    }

    public QuestionDto localizeQuestion(Question question, String lang) {
        return localizeQuestions(List.of(question), lang).get(0);
    }

    public List<QuestionOptionDto> localizeOptions(List<QuestionOption> options, String lang) {
        Map<Long, String> labels = findOptionLabels(options.stream().map(QuestionOption::getId).toList(), normalize(lang));
        return options.stream().map(o -> toDto(o, labels.get(o.getId()))).toList();
    }

    public QuestionOptionDto localizeOption(QuestionOption option, String lang) {
        return localizeOptions(List.of(option), lang).get(0);
    }

    static QuestionDto toDto(Question q, QuestionText translation) {
        QuestionDto dto = new QuestionDto();
        dto.id = q.getId();
        dto.code = q.getCode();
        dto.questionType = q.getQuestionType() != null ? q.getQuestionType().name() : null;
        dto.label = firstNonBlank(translation != null ? translation.label() : null, q.getLabel());
        dto.helpText = firstNonBlank(translation != null ? translation.helpText() : null, q.getHelpText());
        dto.stepCode = q.getStepCode();
        dto.sortOrder = q.getSortOrder();
        dto.isRouting = q.getIsRouting();
        dto.required = q.getRequired();
        dto.createdAt = q.getCreatedAt();
        return dto;
    }

    static QuestionOptionDto toDto(QuestionOption o, String translatedLabel) {
        QuestionOptionDto dto = new QuestionOptionDto();
        dto.id = o.getId();
        dto.code = o.getCode();
        dto.label = firstNonBlank(translatedLabel, o.getLabel());
        dto.sortOrder = o.getSortOrder();
        return dto;
    }

    /** Translated value when present, otherwise the Bosnian base value. */
    public static String firstNonBlank(String translated, String base) {
        return translated != null && !translated.isBlank() ? translated : base;
    }

    private static String normalize(String lang) {
        String matched = SupportedLanguages.match(lang);
        return matched != null ? matched : SupportedLanguages.DEFAULT;
    }
}
