package com.cbam.backend.emissions.repository;

import com.cbam.backend.emissions.persistence.entity.EmissionFactor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmissionFactorRepository extends JpaRepository<EmissionFactor, Long> {

    List<EmissionFactor> findBySector(String sector);

    List<EmissionFactor> findBySectorAndSubsector(String sector, String subsector);

    List<EmissionFactor> findByEmissionFactorName(String emissionFactorName);
}
