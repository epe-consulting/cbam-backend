package com.cbam.backend.standardfactor.repository;

import com.cbam.backend.standardfactor.persistence.entity.CbamStandardFactor;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for {@link CbamStandardFactor}.
 */
@Repository
public interface CbamStandardFactorRepository extends JpaRepository<CbamStandardFactor, Long> {

  /** Factor by its code, e.g. FUEL_NATURAL_GAS. */
  Optional<CbamStandardFactor> findByCode(String code);

  /** Factor by category and wizard code (e.g. FUEL / NATURAL_GAS). */
  Optional<CbamStandardFactor> findFirstByCategoryAndWizardCode(String category, String wizardCode);

  /** All factors ordered by code. */
  List<CbamStandardFactor> findAllByOrderByCodeAsc();

  /** All factors of one category (FUEL, CARBONATE, OXIDE, STEEL_MATERIAL, GWP). */
  List<CbamStandardFactor> findByCategoryOrderByCodeAsc(String category);
}
