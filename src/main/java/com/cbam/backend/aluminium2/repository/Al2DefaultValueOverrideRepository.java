package com.cbam.backend.aluminium2.repository;

import com.cbam.backend.aluminium2.persistence.entity.Al2DefaultValueOverride;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Repository for {@link Al2DefaultValueOverride}. */
@Repository
public interface Al2DefaultValueOverrideRepository
    extends JpaRepository<Al2DefaultValueOverride, Long> {

  /** All correction rows of one table country (case-insensitive). */
  List<Al2DefaultValueOverride> findByCountryIgnoreCase(String country);
}
