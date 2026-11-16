package com.cbam.backend.ironsteel.model;

import java.math.BigDecimal;
import java.util.List;

/**
 * Production process yielding goods g over the reporting period.
 *
 * @param name label, e.g. "Carbon steel screws and nuts"
 * @param attributedEmissions AttrEm_g,dir [t CO2e] (2025/2547 Annex III A.3, Equation 55)
 * @param attributedIndirectEmissions AttrEm_g,indir [t CO2e] (Equation 56); only sintered ore
 * @param activityLevel AL_g [t of goods g]
 * @param precursors precursors not covered by the same production process
 */
public record ProductionProcess(
    String name,
    BigDecimal attributedEmissions,
    BigDecimal attributedIndirectEmissions,
    BigDecimal activityLevel,
    List<PrecursorInput> precursors) {

  /** Defensive copy of the precursor list. */
  public ProductionProcess {
    precursors = precursors == null ? List.of() : List.copyOf(precursors);
  }

  /** Process with direct attributed emissions only. */
  public ProductionProcess(String name, BigDecimal attributedEmissions, BigDecimal activityLevel,
      List<PrecursorInput> precursors) {
    this(name, attributedEmissions, BigDecimal.ZERO, activityLevel, precursors);
  }
}
