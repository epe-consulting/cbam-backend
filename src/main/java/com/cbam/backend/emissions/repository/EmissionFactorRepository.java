package com.cbam.backend.emissions.repository;

import com.cbam.backend.emissions.persistence.entity.EmissionFactor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmissionFactorRepository extends JpaRepository<EmissionFactor, Long> {

    List<EmissionFactor> findBySector(String sector);

    List<EmissionFactor> findBySectorAndSubsector(String sector, String subsector);

    List<EmissionFactor> findBySectorAndSubsectorAndSubsubsector(String sector, String subsector, String subsubsector);

    List<EmissionFactor> findByEmissionFactorName(String emissionFactorName);

    List<EmissionFactor> findByCreatedByUserIsNullOrCreatedByUser_IdOrderById(Long userId);

    List<EmissionFactor> findBySectorAndCreatedByUserIsNullOrCreatedByUser_Id(String sector, Long userId);

    List<EmissionFactor> findBySectorAndSubsectorAndCreatedByUserIsNullOrCreatedByUser_Id(String sector, String subsector, Long userId);

    List<EmissionFactor> findBySectorAndSubsectorAndSubsubsectorAndCreatedByUserIsNullOrCreatedByUser_Id(String sector, String subsector, String subsubsector, Long userId);

    List<EmissionFactor> findByEmissionFactorNameAndCreatedByUserIsNullOrCreatedByUser_Id(String emissionFactorName, Long userId);
}
