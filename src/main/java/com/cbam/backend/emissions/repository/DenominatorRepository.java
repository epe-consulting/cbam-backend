package com.cbam.backend.emissions.repository;

import com.cbam.backend.emissions.persistence.entity.Denominator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DenominatorRepository extends JpaRepository<Denominator, Long> {

    Optional<Denominator> findByDenominator(String denominator);

    boolean existsByDenominator(String denominator);

    List<Denominator> findByCreatedByUserIsNullOrCreatedByUser_IdOrderById(Long userId);

    Page<Denominator> findByCreatedByUserIsNullOrCreatedByUser_IdOrderById(Long userId, Pageable pageable);
}
