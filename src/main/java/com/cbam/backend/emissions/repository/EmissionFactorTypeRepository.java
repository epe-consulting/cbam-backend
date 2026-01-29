package com.cbam.backend.emissions.repository;

import com.cbam.backend.emissions.persistence.entity.EmissionFactorType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EmissionFactorTypeRepository extends JpaRepository<EmissionFactorType, Long> {

    Optional<EmissionFactorType> findByEmissionFactorType(String emissionFactorType);

    boolean existsByEmissionFactorType(String emissionFactorType);
}
