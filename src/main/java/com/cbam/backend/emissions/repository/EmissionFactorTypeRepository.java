package com.cbam.backend.emissions.repository;

import com.cbam.backend.emissions.persistence.entity.EmissionFactorType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmissionFactorTypeRepository extends JpaRepository<EmissionFactorType, Long> {

    Optional<EmissionFactorType> findById(Long id);

    Optional<EmissionFactorType> findByEmissionFactorType(String emissionFactorType);

    boolean existsByEmissionFactorType(String emissionFactorType);

    List<EmissionFactorType> findByCreatedByUserIsNullOrCreatedByUser_IdOrderById(Long userId);

    Page<EmissionFactorType> findByCreatedByUserIsNullOrCreatedByUser_IdOrderById(Long userId, Pageable pageable);
}
