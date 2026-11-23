package com.cbam.backend.aluminium2.model;

import java.util.Arrays;
import java.util.Optional;

/**
 * Production routes of unwrought aluminium (Implementing Regulation (EU) 2025/2547 Annex I
 * 3.17.2.1, p. 25 and 3.17.2.2, p. 26). Aluminium products have no route (3.18, p. 26).
 */
public enum Al2Route {
  /** "Primary (electrolytic) smelting", 2547 Annex I 3.17.2.1, p. 25. */
  PRIMARY_SMELTING,
  /** "Secondary melting (recycling)", 2547 Annex I 3.17.2.2, p. 26. */
  SECONDARY_MELTING;

  /** Route by enum name, null-safe. */
  public static Optional<Al2Route> fromCode(String code) {
    if (code == null || code.isBlank()) {
      return Optional.empty();
    }
    return Arrays.stream(values()).filter(c -> c.name().equalsIgnoreCase(code.trim())).findFirst();
  }
}
