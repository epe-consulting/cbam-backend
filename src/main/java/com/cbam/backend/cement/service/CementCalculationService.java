package com.cbam.backend.cement.service;

import com.cbam.backend.cement.model.CementDelivery;
import com.cbam.backend.defaultvalue.service.CbamDefaultValueService;
import com.cbam.backend.ironsteel.service.SteelCalculationService;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Cement-specific formulas (docs/cement-implementation-spec.md §3.3). Side-effect free.
 * Generic formulas (combustion, Equation 11, heat, Equations 55-63) are reused from
 * {@link SteelCalculationService}. Equation numbers refer to Implementing Regulation (EU)
 * 2025/2547 (docs/cbam-sources/OJ-L-202502547.pdf).
 */
@Service
public class CementCalculationService {

  /**
   * Standard EF of clinker, 0,525 t CO2/t clinker – "minimum requirement" of Method B
   * (2547 Annex II B.9.2.2, p. 50; G05a p. 18, fn 22 p. 26).
   */
  public static final BigDecimal EF_CLINKER_STD = new BigDecimal("0.525");

  /**
   * Standard EF of discarded CKD / bypass dust, 0,525 t CO2/t dust – "minimum requirement"
   * (2547 Annex II B.9.2.3, p. 50; G05a p. 17).
   */
  public static final BigDecimal EF_CKD_STD = new BigDecimal("0.525");

  /** EF of urea used in de-NOx, 0,7328 t CO2/t urea (2547 Annex II B.9.1.2, p. 49). */
  public static final BigDecimal EF_UREA_DENOX = new BigDecimal("0.7328");

  /** Conversion factor CF = 1, always allowed (2547 Annex II B.3.1.2 Eq. 11, p. 35). */
  public static final BigDecimal CF_DEFAULT = BigDecimal.ONE;

  /** Ratio CO2/C 3,664 t CO2/t C (2547 Annex II B.3.1.1 Eq. 9, p. 35). */
  public static final BigDecimal F_CO2_C = SteelCalculationService.F_CO2_PER_C;

  private static final MathContext MC = new MathContext(20, RoundingMode.HALF_UP);
  private static final BigDecimal HUNDRED = new BigDecimal("100");

  /**
   * Clinker produced from cement deliveries (Equation 27, 2547 Annex II B.9.2.2, p. 50):
   * Cli_prod = sum_k (Cem_deliv,k - Cem_SV,k) x CCR_k - Cli_s + Cli_d - Cli_SV. The sum over
   * several cement products is an app generalisation (CCR "derived separately for each of the
   * different cement products", same page). OPEN QUESTION OQ-CE-2: sign convention of the
   * stock variations is not defined in the sources; the formula is applied exactly as printed.
   */
  public BigDecimal clinkerFromCementBalance(List<CementDelivery> cement, BigDecimal supplied,
      BigDecimal dispatched, BigDecimal clinkerStockVariation) {
    if (cement == null || cement.isEmpty()) {
      throw new CementCalculationException("CE_E_BALANCE_INCOMPLETE", "no cement rows");
    }
    BigDecimal sum = BigDecimal.ZERO;
    for (CementDelivery c : cement) {
      sum = sum.add(required(c.deliveries(), "Cem_deliv")
          .subtract(required(c.stockVariation(), "Cem_SV"))
          .multiply(required(c.clinkerCementRatio(), "CCR"), MC), MC);
    }
    return sum.subtract(required(supplied, "Cli_s")).add(required(dispatched, "Cli_d"))
        .subtract(required(clinkerStockVariation, "Cli_SV"));
  }

  /** Method B process emissions Em = Cli_prod x EF x CF (Equation 11; B.9.2.2, p. 50). */
  public BigDecimal clinkerOutputEmissions(BigDecimal clinkerProduced, BigDecimal ef,
      BigDecimal cf) {
    return required(clinkerProduced, "Cli_prod").multiply(required(ef, "EF"), MC)
        .multiply(cf == null ? CF_DEFAULT : cf, MC);
  }

  /**
   * EF of partially calcined CKD (Equation 28, 2547 Annex II B.9.2.3, p. 51):
   * x = EF_Cli / (1 + EF_Cli) x d; EF_CKD = x / (1 - x).
   *
   * @param efClinker installation-specific EF of clinker [t CO2/t clinker], &gt; 0
   * @param degreeOfCalcination d as a fraction (percent / 100; OPEN QUESTION OQ-CE-15)
   */
  public BigDecimal ckdEmissionFactorEq28(BigDecimal efClinker, BigDecimal degreeOfCalcination) {
    BigDecimal ef = required(efClinker, "EF_Cli");
    BigDecimal d = required(degreeOfCalcination, "d");
    if (ef.signum() <= 0) {
      throw new CementCalculationException("CE_E_FACTOR_RANGE", "ef_cli must be > 0");
    }
    if (d.signum() < 0 || d.compareTo(BigDecimal.ONE) > 0) {
      throw new CementCalculationException("CE_E_PERCENT_RANGE", "d must be in [0, 100] %");
    }
    BigDecimal x = ef.divide(BigDecimal.ONE.add(ef), MC).multiply(d, MC);
    return x.divide(BigDecimal.ONE.subtract(x), MC);
  }

  /** Emissions of discarded dust: quantity [t] x EF_CKD [t CO2/t] (B.9.2.3, p. 50). */
  public BigDecimal ckdEmissions(BigDecimal dustTonnes, BigDecimal efCkd) {
    return required(dustTonnes, "dust").multiply(required(efCkd, "EF_CKD"), MC);
  }

  /**
   * EF of non-carbonate carbon from its carbon content: EF = CC x 3,664 [t CO2/t]
   * (relation of Equation 14, 2547 Annex II B.3.2, p. 36).
   *
   * @param carbonContent fraction (percent / 100)
   */
  public BigDecimal nonCarbonateCarbonEf(BigDecimal carbonContent) {
    return required(carbonContent, "carbon content").multiply(F_CO2_C, MC);
  }

  /**
   * Functional units of one output: kolicina x CK for clinker-content goods other than clinker,
   * else the mass (2547 Art. 4(5), p. 7; G03 §4.9.1.1 p. 105).
   *
   * @param clinkerContent fraction; null for goods counted in tonnes
   */
  public BigDecimal functionalUnits(BigDecimal mass, BigDecimal clinkerContent) {
    BigDecimal m = required(mass, "mass");
    return clinkerContent == null ? m : m.multiply(clinkerContent, MC);
  }

  /** SEE per tonne of good = SEE_FU x CK (Equation 64, 2547 Annex III B, p. 73). */
  public BigDecimal perTonneOfGood(BigDecimal seePerFunctionalUnit, BigDecimal clinkerContent) {
    BigDecimal see = required(seePerFunctionalUnit, "SEE");
    return clinkerContent == null ? see : see.multiply(clinkerContent, MC);
  }

  /**
   * Mark-up factor 1 + m of the default values: 2026 1,10; 2027 1,20; 2028+ 1,30
   * (2026/1740 Annex I introduction, p. 4; Annex II introduction, p. 1883).
   */
  public static BigDecimal markupFactor(int year) {
    return BigDecimal.ONE.add(BigDecimal.valueOf(CbamDefaultValueService.markupPct(year))
        .divide(HUNDRED, MC));
  }

  /** Percent to fraction. */
  public static BigDecimal fraction(BigDecimal percent) {
    return required(percent, "percent").divide(HUNDRED, MC);
  }

  private static BigDecimal required(BigDecimal value, String name) {
    if (value == null) {
      throw new CementCalculationException("CE_E_FACTOR_RANGE", name + " is required");
    }
    return value;
  }
}
