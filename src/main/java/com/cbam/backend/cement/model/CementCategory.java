package com.cbam.backend.cement.model;

import java.util.Arrays;
import java.util.Optional;

/**
 * Aggregated goods categories of the cement sector (Implementing Regulation (EU) 2025/2547
 * Annex I pt 2 Table 1, p. 15). {@code label} is the name printed in Table 1 and stored in
 * cn_codes.aggregated_goods_category (post/content/039).
 */
public enum CementCategory {
  CALCINED_CLAY("Calcined clay"),
  CEMENT_CLINKER("Cement clinker"),
  CEMENT("Cement"),
  ALUMINOUS_CEMENT("Aluminous cement");

  private final String label;

  CementCategory(String label) {
    this.label = label;
  }

  /** Table 1 label. */
  public String label() {
    return label;
  }

  /**
   * Only cement (2523 21 00, 2523 29 00, 2523 90 00) is a complex good with precursors (clinker,
   * calcined clay): Guidance 05a Table 2-2, p. 10; aluminous cement is simple (G05a §2.2.3.4,
   * p. 14).
   */
  public boolean complex() {
    return this == CEMENT;
  }

  /** Category by enum name, null-safe. */
  public static Optional<CementCategory> fromCode(String code) {
    if (code == null || code.isBlank()) {
      return Optional.empty();
    }
    return Arrays.stream(values()).filter(c -> c.name().equalsIgnoreCase(code.trim())).findFirst();
  }

  /** Category by its Table 1 label. */
  public static Optional<CementCategory> fromLabel(String label) {
    return Arrays.stream(values()).filter(c -> c.label.equalsIgnoreCase(label)).findFirst();
  }
}
