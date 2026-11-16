package com.cbam.backend.ironsteel.model;

import java.math.BigDecimal;

/**
 * Fuel source stream for the standard combustion method (2025/2547 Annex II B.3.1.1).
 *
 * @param quantity fuel quantity FQ [t]
 * @param ncv net calorific value [TJ/t]
 * @param emissionFactor (preliminary) emission factor [t CO2/TJ]
 * @param oxidationFactor OF, dimensionless; null means the conservative value 1
 * @param biomassFraction BF, dimensionless; null means 0 (fossil)
 */
public record FuelStream(
    BigDecimal quantity,
    BigDecimal ncv,
    BigDecimal emissionFactor,
    BigDecimal oxidationFactor,
    BigDecimal biomassFraction) {

  /** Fossil fuel with OF = 1 and BF = 0. */
  public static FuelStream of(BigDecimal quantity, BigDecimal ncv, BigDecimal emissionFactor) {
    return new FuelStream(quantity, ncv, emissionFactor, null, null);
  }
}
