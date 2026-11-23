package com.cbam.backend.aluminium2.service;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Seam for the corrections of Implementing Regulation (EU) 2026/1740 to the shared default value
 * rows (docs/aluminium2-implementation-spec.md §2.3.2, §2.3.3 steps 2 and 5). BQ-1 was decided on
 * 2026-11-23 for option B (Aluminium II-only table): the implementation is
 * {@link Al2OverrideDefaultValueCorrection} over al2_default_value_override (pre/040,
 * post/content/047).
 */
public interface Al2DefaultValueCorrection {

  /**
   * One correction row.
   *
   * @param cnDigits digits of the corrected code (as printed in 2026/1740)
   * @param cnCode corrected code as printed
   * @param total corrected total, or null when only the route is corrected
   * @param route corrected route indicator, or null
   * @param source legal source (2026/1740 annex, country, page)
   */
  record Correction(String cnDigits, String cnCode, BigDecimal total, String route,
      String source) {
  }

  /**
   * Correction row for (table country, longest prefix of {@code cnDigits}), if any. Consulted
   * before the generic lookup (spec §2.3.3 step 2).
   */
  Optional<Correction> find(String tableCountry, String cnDigits);
}
