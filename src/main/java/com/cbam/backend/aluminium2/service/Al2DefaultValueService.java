package com.cbam.backend.aluminium2.service;

import com.cbam.backend.aluminium2.model.Al2DefaultValue;
import com.cbam.backend.aluminium2.service.Al2DefaultValueCorrection.Correction;
import com.cbam.backend.defaultvalue.service.CbamDefaultValueService;
import com.cbam.backend.defaultvalue.service.DefaultValueResult;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;

/**
 * Default values of Aluminium II (docs/aluminium2-implementation-spec.md §2.3.3). Reuses the shared
 * cbam_default_value rows (sector ALUMINIUM, seeded from 2025/2621 and verified against 2026/1740 by
 * the PM, spec §2.3.1) through {@link CbamDefaultValueService}; only {@code total}, the route, the
 * matched row and the table country are used. The value is computed as total x (1 + m) and never
 * taken from the stored year columns (2026/1740 recital 10, p. 2; Annex I introduction p. 4;
 * Annex II introduction p. 1883; OQ-AL2-2). Corrections of 2026/1740 come from the
 * {@link Al2DefaultValueCorrection} seam (BQ-1 option B, al2_default_value_override).
 */
@Service
public class Al2DefaultValueService {

  /** Warning: value of the 'Other countries and territories' table (2026/1740 p. 4). */
  public static final String W_FALLBACK = "AL2_W_DV_FALLBACK_OTHER";
  /** Warning: value or route from al2_default_value_override (2026/1740 correction). */
  public static final String W_CORRECTION = "AL2_W_DV_DVC_CORRECTION";

  private static final MathContext MC = new MathContext(20, RoundingMode.HALF_UP);
  private static final BigDecimal HUNDRED = new BigDecimal("100");

  /**
   * 2026/1740 pages on which the PM verified the seeded aluminium rows (spec Appendix B); other
   * country tables were verified as well (spec §2.3.1) but no page is recorded in the spec.
   */
  private static final Map<String, String> DVC_PAGES = Map.ofEntries(
      Map.entry("Bosnia and Herzegovina", "p. 217-218"),
      Map.entry("Montenegro", "p. 969-971"),
      Map.entry("Serbia", "p. 1281-1283"),
      Map.entry("Türkiye", "p. 1534-1536"),
      Map.entry("China", "p. 400-402"),
      Map.entry("Ukraine", "p. 1589-1591"),
      Map.entry("United Kingdom", "p. 1635-1637"),
      Map.entry("Kuwait", "p. 868-870"),
      Map.entry("Tunisia", "p. 1525-1528"),
      Map.entry(CbamDefaultValueService.OTHER_COUNTRIES, "p. 1845-1847"),
      Map.entry(CbamDefaultValueService.UNKNOWN_COUNTRY, "Annex II, p. 1887-1889"));

  private final CbamDefaultValueService defaults;
  private final Al2DefaultValueCorrection correction;

  /** Creates the service. */
  public Al2DefaultValueService(CbamDefaultValueService defaults,
      Al2DefaultValueCorrection correction) {
    this.defaults = defaults;
    this.correction = correction;
  }

  /**
   * Mark-up in percent: 2026 10, 2027 20, 2028 and onwards 30 (2026/1740 Annex I introduction,
   * p. 4; Annex II introduction, p. 1883).
   *
   * @throws Al2CalculationException AL2_E_PERIOD before 2026
   */
  public static int markupPct(int year) {
    requireDefinitive(year);
    return CbamDefaultValueService.markupPct(year);
  }

  /** 1 + m for {@link #markupPct(int)}. */
  public static BigDecimal markupFactor(int year) {
    return BigDecimal.ONE.add(BigDecimal.valueOf(markupPct(year)).divide(HUNDRED, MC));
  }

  /**
   * Default value of an 8-digit code (spec §2.3.3).
   *
   * @param country country of origin / production (app spelling), ignored for Annex IV
   * @param cnDigits8 8-digit code (validated by {@link Al2CnService})
   * @param year year of the mark-up (&gt;= 2026)
   * @param annexFour true for a precursor whose country of production is unknown
   * @throws Al2CalculationException AL2_E_PERIOD or AL2_E_DV_NOT_FOUND
   */
  public Al2DefaultValue lookup(String country, String cnDigits8, int year, boolean annexFour) {
    requireDefinitive(year);
    String digits = Al2CnService.digits(cnDigits8);
    int markup = markupPct(year);
    BigDecimal factor = markupFactor(year);
    String requestedTable = annexFour ? CbamDefaultValueService.UNKNOWN_COUNTRY
        : defaults.annexOneName(country);
    List<String> warnings = new ArrayList<>();
    if (requestedTable != null) {
      // Step 2: correction first (before the generic lookup and its fallback)
      Optional<Correction> c = correction.find(requestedTable, digits);
      if (c.isPresent() && c.get().total() != null) {
        warnings.add(W_CORRECTION);
        Correction k = c.get();
        return new Al2DefaultValue(annexFour ? "IV" : "I", digits, k.cnCode(),
            annexFour ? null : country, requestedTable, false, year, k.total(), markup,
            k.total().multiply(factor, MC), k.route(), k.source(), true, List.copyOf(warnings));
      }
    }
    // Step 3: generic lookup (Annex I with fallback, or Annex IV)
    Optional<DefaultValueResult> r;
    try {
      r = annexFour ? defaults.getUnknownOriginPrecursorDefault(digits, year)
          : defaults.getDefault(digits, country, year);
    } catch (IllegalArgumentException e) {
      throw new Al2CalculationException("AL2_E_DV_NOT_FOUND", e.getMessage());
    }
    if (r.isEmpty() || r.get().total() == null) {
      throw new Al2CalculationException("AL2_E_DV_NOT_FOUND",
          "No default value for " + digits + " / " + country);
    }
    DefaultValueResult dv = r.get();
    if (dv.fallbackUsed()) {
      warnings.add(W_FALLBACK);
    }
    // Step 5: route-only correction for the matched row (e.g. Kuwait (L))
    String route = dv.bmRoute();
    boolean corrected = false;
    Optional<Correction> rc = correction.find(dv.country(),
        Al2CnService.digits(dv.matchedCnCode()));
    if (rc.isPresent() && rc.get().route() != null) {
      route = rc.get().route();
      corrected = true;
      warnings.add(W_CORRECTION);
    }
    String page = DVC_PAGES.get(dv.country());
    String source;
    if (page == null) {
      source = dv.source() + " (values verified identical in IR (EU) 2026/1740 Annex I, spec §2.3.1)";
    } else {
      source = dv.source() + " (values verified identical in IR (EU) 2026/1740, " + page + ")";
    }
    if (corrected) {
      source = source + "; route " + route + ": " + rc.get().source();
    }
    return new Al2DefaultValue(annexFour ? "IV" : "I", digits, dv.matchedCnCode(),
        annexFour ? null : country, dv.country(), dv.fallbackUsed(), year, dv.total(), markup,
        dv.total().multiply(factor, MC), route, source, corrected, List.copyOf(warnings));
  }

  private static void requireDefinitive(int year) {
    if (year < CbamDefaultValueService.FIRST_DEFINITIVE_YEAR) {
      // definitive period only (CBAM-R Art. 36; 2025/2547 Art. 7(1), p. 8; spec §1.5)
      throw new Al2CalculationException("AL2_E_PERIOD", "Year must be 2026 or later: " + year);
    }
  }
}
