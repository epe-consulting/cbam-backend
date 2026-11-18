package com.cbam.backend.cement.model;

import java.math.BigDecimal;

/**
 * One cement product term of Equation 27 (2025/2547 Annex II B.9.2.2, p. 50).
 *
 * @param deliveries Cem_deliv [t cement]
 * @param stockVariation Cem_SV [t cement], used with the sign as entered
 * @param clinkerCementRatio CCR [t clinker / t cement], fraction (not percent)
 */
public record CementDelivery(BigDecimal deliveries, BigDecimal stockVariation,
    BigDecimal clinkerCementRatio) {
}
