package com.cbam.backend.fuel_type.repository;

import com.cbam.backend.fuel_type.persistence.entity.FuelType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FuelTypeRepository extends JpaRepository<FuelType, Long> {

    Optional<FuelType> findByCode(String code);

    boolean existsByCode(String code);

    List<FuelType> findByIsActiveTrueOrderBySortOrderAsc();

    List<FuelType> findAllByOrderBySortOrderAsc();
}