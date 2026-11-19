package com.cbam.backend.defaultvalue.repository;

import com.cbam.backend.defaultvalue.persistence.entity.CbamDefaultValue;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for {@link CbamDefaultValue}.
 */
@Repository
public interface CbamDefaultValueRepository extends JpaRepository<CbamDefaultValue, Long> {

  /** All rows of one country table (case-insensitive country name). */
  List<CbamDefaultValue> findByCountryIgnoreCase(String country);

  /** All rows of one sector (all country tables incl. Annex IV). */
  List<CbamDefaultValue> findBySector(String sector);
}
