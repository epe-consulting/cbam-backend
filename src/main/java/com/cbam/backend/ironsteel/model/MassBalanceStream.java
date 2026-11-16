package com.cbam.backend.ironsteel.model;

import java.math.BigDecimal;

/**
 * Source stream of the mass balance method (2025/2547 Annex II B.3.2, Equations 12-15).
 *
 * @param quantity activity data AD [t], always entered positive
 * @param carbonContent carbon content CC [t C/t], positive
 * @param output true for output streams (products, by-products); their AD becomes negative
 * @param biomassFraction BF of the carbon, dimensionless; null means 0
 */
public record MassBalanceStream(
    BigDecimal quantity,
    BigDecimal carbonContent,
    boolean output,
    BigDecimal biomassFraction) {

  /** Fossil input stream. */
  public static MassBalanceStream input(BigDecimal quantity, BigDecimal carbonContent) {
    return new MassBalanceStream(quantity, carbonContent, false, null);
  }

  /** Output stream (carbon leaving in products). */
  public static MassBalanceStream output(BigDecimal quantity, BigDecimal carbonContent) {
    return new MassBalanceStream(quantity, carbonContent, true, null);
  }
}
