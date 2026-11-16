package com.cbam.backend.ironsteel.model;

import java.math.BigDecimal;

/**
 * Resolved precursor term of Equation 60: mass M_i and SEE_i split into direct/indirect.
 *
 * @param mass M_i [t]
 * @param seeDirect SEE_i,dir [t CO2e/t]
 * @param seeIndirect SEE_i,indir [t CO2e/t]
 */
public record PrecursorContribution(BigDecimal mass, BigDecimal seeDirect,
    BigDecimal seeIndirect) {
}
