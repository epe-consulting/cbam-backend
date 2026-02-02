package com.cbam.backend.question.repository;

import com.cbam.backend.question.persistence.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {

    Optional<Question> findByCode(String code);

    boolean existsByCode(String code);

    List<Question> findByStepCodeOrderBySortOrderAsc(String stepCode);

    List<Question> findAllByOrderByStepCodeAscSortOrderAsc();
}
