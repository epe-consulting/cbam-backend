package com.cbam.backend.question.repository;

import com.cbam.backend.question.persistence.entity.QuestionOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuestionOptionRepository extends JpaRepository<QuestionOption, Long> {

    Optional<QuestionOption> findByQuestion_IdAndCode(Long questionId, String code);

    boolean existsByQuestion_IdAndCode(Long questionId, String code);

    List<QuestionOption> findByQuestion_IdOrderBySortOrderAsc(Long questionId);
}