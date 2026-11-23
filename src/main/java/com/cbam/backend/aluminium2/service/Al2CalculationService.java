package com.cbam.backend.aluminium2.service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import org.springframework.stereotype.Service;

/**
 * Aluminium II formulas (docs/aluminium2-implementation-spec.md §3.3). Side-effect free. Generic
 * formulas (combustion Eq. 5-10, Eq. 11, heat, Eq. 55, Eq. 59-61) are reused from
 * {@link com.cbam.backend.ironsteel.service.SteelCalculationService}. Equation numbers refer to
 * Implementing Regulation (EU) 2025/2547 (docs/cbam-sources/OJ-L-202502547.pdf).
 */
@Service
public class Al2CalculationService {

  private static final MathContext MC = new MathContext(20, RoundingMode.HALF_UP);
  private static final BigDecimal HUNDRED = new BigDecimal("100");

  // ----------------------------------------------------------------- anodes (§3.3(2))

  /**
   * Net anode consumption AD = input - stubs returned ("the difference of anode input and anode
   * stumps recycled result in the activity data of anode consumption", Guidance 05e p. 25).
   *
   * @param stubs null counts as 0
   * @throws Al2CalculationException AL2_E_QTY (negative input) or AL2_E_ANODE_NET_NEGATIVE
   */
  public BigDecimal netAnodeConsumption(BigDecimal input, BigDecimal stubs) {
    BigDecimal in = required(input, "ulaz_t", "AL2_E_QTY");
    BigDecimal out = stubs == null ? BigDecimal.ZERO : stubs;
    if (in.signum() < 0 || out.signum() < 0) {
      throw new Al2CalculationException("AL2_E_QTY", "ulaz_t / ostaci_t must be >= 0");
    }
    BigDecimal net = in.subtract(out);
    if (net.signum() < 0) {
      throw new Al2CalculationException("AL2_E_ANODE_NET_NEGATIVE", "ulaz_t - ostaci_t < 0");
    }
    return net;
  }

  /**
   * EF from the carbon content: EF = CC x 3,664 t CO2/t C (2547 Annex II B.3.1.1 Eq. 9, p. 35).
   *
   * @param carbonContentPercent CC in % (0-100)
   */
  public BigDecimal efFromCarbonContent(BigDecimal carbonContentPercent) {
    BigDecimal cc = percent(carbonContentPercent, "cc_posto");
    return cc.divide(HUNDRED, MC).multiply(Al2Constants.F_CO2_C, MC);
  }

  /** Anode / electrode process emissions Em = AD x EF x CF (Eq. 11, B.3.1.2, p. 35) [t CO2]. */
  public BigDecimal anodeEmissions(BigDecimal netConsumption, BigDecimal ef, BigDecimal cf) {
    return required(netConsumption, "AD", "AL2_E_QTY").multiply(nonNegative(ef, "ef"), MC)
        .multiply(cf == null ? Al2Constants.CF_DEFAULT : cf, MC);
  }

  // ---------------------------------------------------------------- flue gas (§3.3(3))

  /**
   * Carbonate consumed, Method A: Em = quantity x share x EF x CF (2547 Annex II B.9.1.1, p. 49;
   * Eq. 11; EF of Table 3, Annex II G, p. 63) [t CO2].
   *
   * @param sharePercent carbonate share of the material in % (null = 100)
   */
  public BigDecimal carbonateEmissions(BigDecimal quantity, BigDecimal sharePercent,
      BigDecimal ef, BigDecimal cf) {
    BigDecimal share = sharePercent == null ? HUNDRED : percent(sharePercent, "udio_posto");
    return required(quantity, "kolicina", "AL2_E_QTY").multiply(share, MC).divide(HUNDRED, MC)
        .multiply(nonNegative(ef, "ef"), MC)
        .multiply(cf == null ? Al2Constants.CF_DEFAULT : cf, MC);
  }

  /** Desulphurisation Method B: gypsum x 0,2558 t CO2/t (2547 Annex II B.9.1.1, p. 49). */
  public BigDecimal gypsumEmissions(BigDecimal gypsumTonnes) {
    return required(gypsumTonnes, "kolicina", "AL2_E_QTY").multiply(Al2Constants.EF_GYPSUM_B, MC);
  }

  /** Urea in de-NOx units: urea x 0,7328 t CO2/t (2547 Annex II B.9.1.2, p. 49). */
  public BigDecimal ureaEmissions(BigDecimal ureaTonnes) {
    return required(ureaTonnes, "kolicina", "AL2_E_QTY").multiply(Al2Constants.EF_UREA_DENOX,
        MC);
  }

  // --------------------------------------------------------------------- PFC (§3.3(4))

  /** AEM = frequency x average duration (Equation 23, 2547 Annex II B.7.1, p. 46). */
  public BigDecimal anodeEffectMinutes(BigDecimal frequency, BigDecimal duration) {
    return nonNegative(frequency, "frekvencija").multiply(nonNegative(duration, "trajanje"), MC);
  }

  /**
   * Slope method: CF4 [t] = AEM x (SEF_CF4 / 1 000) x PrAl (Equation 21, B.7.1, p. 46).
   *
   * @param sefCf4 (kg CF4/t Al)/(AE-min/cell-day)
   */
  public BigDecimal cf4Slope(BigDecimal aem, BigDecimal sefCf4, BigDecimal primaryAluminium) {
    return nonNegative(aem, "aem")
        .multiply(nonNegative(sefCf4, "sef_cf4").divide(Al2Constants.EQ21_KG_PER_T, MC), MC)
        .multiply(positive(primaryAluminium, "PrAl"), MC);
  }

  /**
   * Overvoltage method: CF4 [t] = OVC x (AEO / CE) x PrAl x 0,001 (Equation 24, B.7.2, p. 47). CE
   * is used as the percent number as entered, e.g. 94,5 ("CE ... [%]"; OPEN QUESTION OQ-AL2-4).
   */
  public BigDecimal cf4Overvoltage(BigDecimal ovc, BigDecimal aeoMv, BigDecimal cePercent,
      BigDecimal primaryAluminium) {
    BigDecimal ce = cePercent;
    if (ce == null || ce.signum() <= 0 || ce.compareTo(HUNDRED) > 0) {
      throw new Al2CalculationException("AL2_E_PERCENT_RANGE", "0 < CE <= 100 %");
    }
    return nonNegative(ovc, "ovc").multiply(positive(aeoMv, "aeo_mv").divide(ce, MC), MC)
        .multiply(positive(primaryAluminium, "PrAl"), MC).multiply(Al2Constants.EQ24_FACTOR, MC);
  }

  /** C2F6 [t] = CF4 x F_C2F6 (Equations 22 and 25, B.7.1/B.7.2, p. 46-47). */
  public BigDecimal c2f6(BigDecimal cf4, BigDecimal fC2f6) {
    return nonNegative(cf4, "cf4").multiply(nonNegative(fC2f6, "f_c2f6"), MC);
  }

  /**
   * PFC [t CO2e] = CF4 x GWP_CF4 + C2F6 x GWP_C2F6 (Equation 26, B.7.3, p. 48; GWP Annex II G
   * Table 6, p. 64).
   */
  public BigDecimal pfcCo2e(BigDecimal cf4, BigDecimal c2f6, BigDecimal gwpCf4,
      BigDecimal gwpC2f6) {
    return nonNegative(cf4, "cf4").multiply(nonNegative(gwpCf4, "GWP CF4"), MC)
        .add(nonNegative(c2f6, "c2f6").multiply(nonNegative(gwpC2f6, "GWP C2F6"), MC), MC);
  }

  /**
   * Total PFC = duct emissions / collection efficiency (Equation 20, B.7, p. 45). A null
   * collection efficiency means no gross-up (OPEN QUESTION OQ-AL2-3).
   *
   * @param collectionEfficiencyPercent 0 &lt; eta &lt;= 100 %, or null
   */
  public BigDecimal pfcTotal(BigDecimal ductCo2e, BigDecimal collectionEfficiencyPercent) {
    BigDecimal duct = nonNegative(ductCo2e, "PFC duct");
    if (collectionEfficiencyPercent == null) {
      return duct;
    }
    BigDecimal eta = collectionEfficiencyPercent;
    if (eta.signum() <= 0 || eta.compareTo(HUNDRED) > 0) {
      throw new Al2CalculationException("AL2_E_PERCENT_RANGE",
          "0 < collection efficiency <= 100 %");
    }
    return duct.divide(eta.divide(HUNDRED, MC), MC);
  }

  // ------------------------------------------------------------------- results

  /** Emel,prod = MWh x EF (Equation 38, 2547 Annex II D.4.1, p. 57) [t CO2]. */
  public BigDecimal electricityProducedEmissions(BigDecimal mwh, BigDecimal ef) {
    return nonNegative(mwh, "mwh").multiply(nonNegative(ef, "ef"), MC);
  }

  /**
   * Default share = default precursor emissions / (AL x SEE) x 100 (2547 Annex IV pt 1.1 item
   * 15(d), p. 79); 0 when SEE is 0.
   */
  public BigDecimal defaultShare(BigDecimal defaultEmbedded, BigDecimal activityLevel,
      BigDecimal see) {
    BigDecimal denom = positive(activityLevel, "AL").multiply(nonNegative(see, "SEE"), MC);
    return denom.signum() == 0 ? BigDecimal.ZERO
        : nonNegative(defaultEmbedded, "EE default").divide(denom, MC).multiply(HUNDRED, MC);
  }

  /**
   * Tonnes of scrap used per tonne of product = scrap consumed / AL (2547 Annex IV pt 2, p. 85;
   * OPEN QUESTION OQ-AL2-19).
   */
  public BigDecimal scrapPerTonne(BigDecimal scrapTonnes, BigDecimal activityLevel) {
    return nonNegative(scrapTonnes, "otpad_t").divide(positive(activityLevel, "AL"), MC);
  }

  /** Embedded emissions quantity x SEE [t CO2e] (CBAM-R Annex IV pt 4.1, p. 55). */
  public BigDecimal embedded(BigDecimal quantity, BigDecimal see) {
    return positive(quantity, "quantity").multiply(nonNegative(see, "SEE"), MC);
  }

  // ------------------------------------------------------------------- helpers

  static BigDecimal percent(BigDecimal v, String field) {
    if (v == null) {
      throw new Al2CalculationException("AL2_E_PERCENT_RANGE", field + " is required");
    }
    if (v.signum() < 0 || v.compareTo(HUNDRED) > 0) {
      throw new Al2CalculationException("AL2_E_PERCENT_RANGE", field + " must be in [0, 100]");
    }
    return v;
  }

  static BigDecimal nonNegative(BigDecimal v, String field) {
    if (v == null || v.signum() < 0) {
      throw new Al2CalculationException("AL2_E_FACTOR_RANGE", field + " must be >= 0");
    }
    return v;
  }

  static BigDecimal positive(BigDecimal v, String field) {
    if (v == null || v.signum() <= 0) {
      throw new Al2CalculationException("AL2_E_QTY", field + " must be > 0");
    }
    return v;
  }

  private static BigDecimal required(BigDecimal v, String field, String code) {
    if (v == null) {
      throw new Al2CalculationException(code, field + " is required");
    }
    return v;
  }
}
