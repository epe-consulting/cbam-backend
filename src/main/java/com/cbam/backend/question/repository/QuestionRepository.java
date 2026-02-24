package com.cbam.backend.question.repository;

import com.cbam.backend.question.persistence.entity.Question;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {

    Optional<Question> findByCode(String code);

    boolean existsByCode(String code);

    @Query("SELECT q FROM Question q WHERE q.stepCode = :stepCode ORDER BY q.sortOrder ASC")
    List<Question> findByStepCodeOrderBySortOrderAsc(@Param("stepCode") String stepCode);

    @Query("SELECT q FROM Question q ORDER BY q.stepCode ASC, q.sortOrder ASC")
    List<Question> findAllByOrderByStepCodeAscSortOrderAsc();

    Page<Question> findAllByOrderByStepCodeAscSortOrderAsc(Pageable pageable);

    @Query(value = """
        SELECT
            q.id AS id,
            q.code AS code,
            q.label AS label,
            q.help_text AS helpText,
            q.question_type AS questionType,
            q.sort_order AS sortOrder,
            q.is_routing AS isRouting,
            q.required AS required,
            o.id AS optionId,
            o.code AS optionCode,
            o.label AS optionLabel,
            o.sort_order AS optionSortOrder
        FROM question q
        LEFT JOIN question_option o ON o.question_id = q.id
        WHERE q.step_code = :stepCode
        ORDER BY q.sort_order, o.sort_order
        """, nativeQuery = true)
    List<QuestionWithOptionRow> findQuestionsWithOptionsByStepCode(@Param("stepCode") String stepCode);
}
