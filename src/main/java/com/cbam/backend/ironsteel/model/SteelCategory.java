package com.cbam.backend.ironsteel.model;

import java.util.Arrays;
import java.util.Optional;

/**
 * Aggregated goods categories of the iron and steel sector (2025/2547 Annex I pt 2 Table 1,
 * pp. 15-17) plus hydrogen as a possible precursor (p. 18). {@code label} is the name printed
 * in Table 1 and stored in cn_codes.aggregated_goods_category; {@code rank} orders categories
 * from upstream to downstream (spec §5.4).
 */
public enum SteelCategory {
  SINTERED_ORE("Sintered Ore", 0),
  FEMN("FeMn", 1),
  FECR("FeCr", 1),
  FENI("FeNi", 1),
  PIG_IRON("Pig Iron", 2),
  DRI("DRI", 2),
  CRUDE_STEEL("Crude steel", 3),
  IRON_STEEL_PRODUCTS("Iron or steel products", 4),
  HYDROGEN("Hydrogen", -1);

  private final String label;
  private final int rank;

  SteelCategory(String label, int rank) {
    this.label = label;
    this.rank = rank;
  }

  /** Table 1 label. */
  public String label() {
    return label;
  }

  /** Upstream-to-downstream rank. */
  public int rank() {
    return rank;
  }

  /**
   * Only sintered ore is not listed in CBAM-R Annex II (p. 49-51), so only it has indirect
   * emissions (CBAM-R Art. 7(1)).
   */
  public boolean directOnly() {
    return this != SINTERED_ORE;
  }

  /** Mass balance is mandatory (2547 Annex I pts 3.12-3.15, spec §3.1). */
  public boolean massBalanceMandatory() {
    return this == FEMN || this == FECR || this == FENI || this == PIG_IRON || this == DRI
        || this == CRUDE_STEEL;
  }

  /** Category by its Table 1 label. */
  public static Optional<SteelCategory> fromLabel(String label) {
    return Arrays.stream(values()).filter(c -> c.label.equalsIgnoreCase(label)).findFirst();
  }

  /** Category by enum name, null-safe. */
  public static Optional<SteelCategory> fromCode(String code) {
    if (code == null || code.isBlank()) {
      return Optional.empty();
    }
    return Arrays.stream(values()).filter(c -> c.name().equalsIgnoreCase(code.trim())).findFirst();
  }
}
