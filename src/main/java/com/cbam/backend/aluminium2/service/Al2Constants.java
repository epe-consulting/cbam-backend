package com.cbam.backend.aluminium2.service;

import com.cbam.backend.ironsteel.service.SteelCalculationService;
import java.math.BigDecimal;

/**
 * Regulatory constants of Aluminium II (docs/aluminium2-implementation-spec.md §2.4). The PFC
 * technology factors (Tables 2 and 3 of Implementing Regulation (EU) 2025/2547 Annex II B.7) are
 * in {@link com.cbam.backend.aluminium2.model.PfcTechnology}. GWP values are read from
 * cbam_standard_factor (GWP_CF4, GWP_C2F6; post/content/018, 2025/2547 Annex II G Table 6, p. 64).
 */
public final class Al2Constants {

  /** Ratio CO2/C f = 3,664 t CO2/t C (2025/2547 Annex II B.3.1.1 Equation 9, p. 35). */
  public static final BigDecimal F_CO2_C = SteelCalculationService.F_CO2_PER_C;

  /** Oxidation factor 1, "may always be used" (2025/2547 Annex II B.3.1.1, p. 34). */
  public static final BigDecimal OF_DEFAULT = BigDecimal.ONE;

  /** Conversion factor 1, "may always be used" (2025/2547 Annex II B.3.1.2, p. 35). */
  public static final BigDecimal CF_DEFAULT = BigDecimal.ONE;

  /**
   * EF of desulphurisation based on gypsum produced (Method B): 0,2558 t CO2/t dry gypsum
   * (2025/2547 Annex II B.9.1.1, p. 49).
   */
  public static final BigDecimal EF_GYPSUM_B = new BigDecimal("0.2558");

  /** EF of urea used in de-NOx units: 0,7328 t CO2/t urea (2025/2547 Annex II B.9.1.2, p. 49). */
  public static final BigDecimal EF_UREA_DENOX = new BigDecimal("0.7328");

  /** Factor 0,001 of Equation 24 (2025/2547 Annex II B.7.2, p. 47). */
  public static final BigDecimal EQ24_FACTOR = new BigDecimal("0.001");

  /** Divisor 1 000 (kg to t) of Equation 21 (2025/2547 Annex II B.7.1, p. 46). */
  public static final BigDecimal EQ21_KG_PER_T = new BigDecimal("1000");

  /** Codes of the GWP rows in cbam_standard_factor (wizard_code = description, post/021). */
  public static final String GWP_CF4_WIZARD_CODE = "CF4";

  /** See {@link #GWP_CF4_WIZARD_CODE}. */
  public static final String GWP_C2F6_WIZARD_CODE = "C2F6";

  private Al2Constants() {
  }
}
