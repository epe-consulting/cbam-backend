package com.cbam.backend.ironsteel.model;

import java.math.BigDecimal;

/**
 * Precursor consumed by a production process (2025/2547 Annex III B, Equations 59-62).
 *
 * <p>Give either {@code mass} (M_i, t over the reporting period) or {@code specificMass}
 * (m_i, t precursor per t of good). The precursor's SEE comes from, in order: zero if
 * {@code originCountry} is an EU Member State or a CBAM-R Annex III exempt country/territory
 * (2547 Annex III B, p. 72); the recursive result of {@code producedBy}; or the given
 * direct/indirect SEE (actual verified or default value).
 *
 * @param name label, e.g. CN code or "carbon steel rods"
 * @param mass M_i [t], may be null if specificMass is given
 * @param specificMass m_i [t/t], may be null if mass is given
 * @param seeDirect SEE_i,dir [t CO2e/t]
 * @param seeIndirect SEE_i,indir [t CO2e/t]; null means 0
 * @param producedBy production process of the precursor (own / recursive precursors)
 * @param originCountry country (or territory) of production; null for own processes
 */
public record PrecursorInput(
    String name,
    BigDecimal mass,
    BigDecimal specificMass,
    BigDecimal seeDirect,
    BigDecimal seeIndirect,
    ProductionProcess producedBy,
    String originCountry) {

  /** Purchased precursor with total consumed mass M_i and known SEE_i (direct only). */
  public static PrecursorInput purchased(String name, BigDecimal mass, BigDecimal see,
      String originCountry) {
    return new PrecursorInput(name, mass, null, see, BigDecimal.ZERO, null, originCountry);
  }

  /** Purchased precursor with direct and indirect SEE_i. */
  public static PrecursorInput purchased(String name, BigDecimal mass, BigDecimal seeDirect,
      BigDecimal seeIndirect, String originCountry) {
    return new PrecursorInput(name, mass, null, seeDirect, seeIndirect, null, originCountry);
  }

  /** Purchased precursor given by specific mass consumption m_i and SEE_i (direct only). */
  public static PrecursorInput purchasedSpecific(String name, BigDecimal specificMass,
      BigDecimal see, String originCountry) {
    return new PrecursorInput(name, null, specificMass, see, BigDecimal.ZERO, null,
        originCountry);
  }

  /** Precursor whose SEE is computed recursively from its own production process. */
  public static PrecursorInput fromProcess(String name, BigDecimal mass,
      ProductionProcess process) {
    return new PrecursorInput(name, mass, null, null, null, process, null);
  }
}
