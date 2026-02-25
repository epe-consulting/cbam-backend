package com.cbam.backend.emissions.repository;

import com.cbam.backend.emissions.persistence.entity.EmissionFactorValue;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmissionFactorValueRepository extends JpaRepository<EmissionFactorValue, Long> {

    List<EmissionFactorValue> findByYear(Integer year);

    List<EmissionFactorValue> findBySourceName(String sourceName);

    List<EmissionFactorValue> findByLocation(String location);

    List<EmissionFactorValue> findByCreatedByUserIsNullOrCreatedByUser_IdOrderById(Long userId);

    Page<EmissionFactorValue> findByCreatedByUserIsNullOrCreatedByUser_IdOrderById(Long userId, Pageable pageable);

    List<EmissionFactorValue> findByYearAndCreatedByUserIsNullOrCreatedByUser_Id(Integer year, Long userId);

    List<EmissionFactorValue> findBySourceNameAndCreatedByUserIsNullOrCreatedByUser_Id(String sourceName, Long userId);

    List<EmissionFactorValue> findByLocationAndCreatedByUserIsNullOrCreatedByUser_Id(String location, Long userId);
}
