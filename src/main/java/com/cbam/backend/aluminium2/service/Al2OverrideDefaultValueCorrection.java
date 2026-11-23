package com.cbam.backend.aluminium2.service;

import com.cbam.backend.aluminium2.persistence.entity.Al2DefaultValueOverride;
import com.cbam.backend.aluminium2.repository.Al2DefaultValueOverrideRepository;
import java.util.Comparator;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * BQ-1 option B (user decision 2026-11-23): corrections of Implementing Regulation (EU) 2026/1740
 * read from al2_default_value_override (30 rows, post/content/047: Annex II p. 1889; Tunisia
 * p. 1527-1528; Kuwait p. 868-870). The most specific row whose code is a prefix of the requested
 * code is used, as for cbam_default_value.
 */
@Component
public class Al2OverrideDefaultValueCorrection implements Al2DefaultValueCorrection {

  private final Al2DefaultValueOverrideRepository repository;

  /** Creates the correction source. */
  public Al2OverrideDefaultValueCorrection(Al2DefaultValueOverrideRepository repository) {
    this.repository = repository;
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<Correction> find(String tableCountry, String cnDigits) {
    if (tableCountry == null || cnDigits == null) {
      return Optional.empty();
    }
    return repository.findByCountryIgnoreCase(tableCountry).stream()
        .filter(r -> r.getCnCodeDigits() != null && cnDigits.startsWith(r.getCnCodeDigits()))
        .max(Comparator.comparingInt(r -> r.getCnCodeDigits().length()))
        .map(Al2OverrideDefaultValueCorrection::toCorrection);
  }

  private static Correction toCorrection(Al2DefaultValueOverride r) {
    return new Correction(r.getCnCodeDigits(), r.getCnCode(), r.getTotal(), r.getBmRoute(),
        r.getSource());
  }
}
