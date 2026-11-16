package com.cbam.backend.ironsteel.model;

import java.math.BigDecimal;

/**
 * Specific embedded emissions of a production process (2025/2547 Annex III B), split into
 * direct and indirect parts.
 *
 * @param attributedDirect AttrEm_dir [t CO2e]
 * @param attributedIndirect AttrEm_indir [t CO2e]
 * @param activityLevel AL_g [t]
 * @param specificAttributedDirect ae_dir = AttrEm_dir / AL (Equation 63)
 * @param specificAttributedIndirect ae_indir = AttrEm_indir / AL
 * @param precursorEmbeddedDirect EE_InpMat,dir = sum M_i x SEE_i,dir (Equation 60)
 * @param precursorEmbeddedIndirect EE_InpMat,indir = sum M_i x SEE_i,indir
 * @param seeDirect SEE_dir [t CO2e/t] (Equation 59 / 62)
 * @param seeIndirect SEE_indir [t CO2e/t]
 */
public record SeeResult(
    BigDecimal attributedDirect,
    BigDecimal attributedIndirect,
    BigDecimal activityLevel,
    BigDecimal specificAttributedDirect,
    BigDecimal specificAttributedIndirect,
    BigDecimal precursorEmbeddedDirect,
    BigDecimal precursorEmbeddedIndirect,
    BigDecimal seeDirect,
    BigDecimal seeIndirect) {

  /** AttrEm_dir + AttrEm_indir [t CO2e]. */
  public BigDecimal attributedEmissions() {
    return attributedDirect.add(attributedIndirect);
  }

  /** Sum ae_dir + ae_indir [t CO2e/t]. */
  public BigDecimal specificAttributedEmissions() {
    return specificAttributedDirect.add(specificAttributedIndirect);
  }

  /** EE_InpMat dir + indir [t CO2e]. */
  public BigDecimal precursorEmbeddedEmissions() {
    return precursorEmbeddedDirect.add(precursorEmbeddedIndirect);
  }

  /** SEE total = SEE_dir + SEE_indir [t CO2e/t]. */
  public BigDecimal specificEmbeddedEmissions() {
    return seeDirect.add(seeIndirect);
  }

  /** SEE total x AL [t CO2e]. */
  public BigDecimal embeddedEmissions() {
    return specificEmbeddedEmissions().multiply(activityLevel);
  }
}
