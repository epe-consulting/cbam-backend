package com.cbam.backend.aluminium2.model;

import java.util.Arrays;
import java.util.Optional;

/**
 * Aggregated goods categories of the aluminium sector (Implementing Regulation (EU) 2025/2547
 * Annex I pt 2 Table 1, p. 17-18). {@code label} is the name printed in Table 1.
 */
public enum Al2Category {
  UNWROUGHT_ALUMINIUM("Unwrought aluminium"),
  ALUMINIUM_PRODUCTS("Aluminium products");

  private final String label;

  Al2Category(String label) {
    this.label = label;
  }

  /** Table 1 label. */
  public String label() {
    return label;
  }

  /**
   * Aluminium products are complex goods (precursor unwrought aluminium); unwrought aluminium is a
   * simple good on the primary route (CBAM-R Annex IV pt 1(a)/(b), p. 53; Guidance 05e p. 11).
   */
  public boolean complex() {
    return this == ALUMINIUM_PRODUCTS;
  }

  /** Category by enum name, null-safe. */
  public static Optional<Al2Category> fromCode(String code) {
    if (code == null || code.isBlank()) {
      return Optional.empty();
    }
    return Arrays.stream(values()).filter(c -> c.name().equalsIgnoreCase(code.trim())).findFirst();
  }
}
