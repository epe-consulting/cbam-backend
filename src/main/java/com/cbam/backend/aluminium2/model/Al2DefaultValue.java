package com.cbam.backend.aluminium2.model;

import java.math.BigDecimal;
import java.util.List;

/**
 * Resolved Aluminium II default value (docs/aluminium2-implementation-spec.md §2.3.3).
 *
 * @param annex "I" (2026/1740 Annex I) or "IV" (2026/1740 Annex II = new Annex IV of 2025/2621)
 * @param requestedCode 8-digit code asked for
 * @param matchedCode code of the matched row as printed (may be 4 or 6 digits)
 * @param requestedCountry country as asked for (null for Annex IV)
 * @param tableCountry country table used
 * @param fallbackUsed true if 'Other countries and territories' was used
 * @param year year of the mark-up
 * @param total default value for total emissions (= direct; indirect "N/A") [t CO2e/t]
 * @param markupPct mark-up in percent (10 / 20 / 30)
 * @param value total x (1 + mark-up), computed, never the stored year column [t CO2e/t]
 * @param route production route indicator, display only, e.g. (K)
 * @param source legal source text
 * @param dvcCorrection true if the value or route came from the DVC correction seam (BQ-1)
 * @param warningCodes AL2_W_* codes raised by the lookup
 */
public record Al2DefaultValue(String annex, String requestedCode, String matchedCode,
    String requestedCountry, String tableCountry, boolean fallbackUsed, int year,
    BigDecimal total, int markupPct, BigDecimal value, String route, String source,
    boolean dvcCorrection, List<String> warningCodes) {
}
