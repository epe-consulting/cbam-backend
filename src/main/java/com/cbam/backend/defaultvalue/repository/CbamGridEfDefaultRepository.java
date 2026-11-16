package com.cbam.backend.defaultvalue.repository;

import com.cbam.backend.defaultvalue.persistence.entity.CbamGridEfDefault;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for {@link CbamGridEfDefault}.
 */
@Repository
public interface CbamGridEfDefaultRepository extends JpaRepository<CbamGridEfDefault, Long> {

  /** Row of one country (case-insensitive, name as printed in 2025/2621 Annex II). */
  Optional<CbamGridEfDefault> findFirstByCountryNameIgnoreCase(String countryName);
}
