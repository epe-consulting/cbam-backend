package com.cbam.backend.question.repository;

import com.cbam.backend.question.persistence.entity.DefaultNextStep;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DefaultNextStepRepository extends JpaRepository<DefaultNextStep, String> {

    Optional<DefaultNextStep> findByFromStepCode(String fromStepCode);
}
