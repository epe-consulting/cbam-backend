package com.cbam.backend.defaultvalue.service;

import java.math.BigDecimal;

/**
 * Resolved CBAM default value for one good.
 *
 * @param requestedCnCode CN code as asked for
 * @param matchedCnCode CN code of the matched row (may be less specific, e.g. 4 digits)
 * @param requestedCountry country as asked for
 * @param country country whose table was used (requested one or the fallback table)
 * @param fallbackUsed true if the 'Other countries and territories' table was used
 * @param year reporting year the value applies to
 * @param direct default value, direct emissions [t CO2e/t] (without mark-up)
 * @param indirect default value, indirect emissions [t CO2e/t] (null if N/A)
 * @param total default value, total emissions [t CO2e/t] (without mark-up)
 * @param valueForYear default value incl. the mark-up of {@code year} [t CO2e/t]
 * @param bmRoute underlying production route determining the CBAM benchmark, e.g. (C)
 * @param source legal source of the row (regulation, annex, page)
 */
public record DefaultValueResult(
    String requestedCnCode,
    String matchedCnCode,
    String requestedCountry,
    String country,
    boolean fallbackUsed,
    int year,
    BigDecimal direct,
    BigDecimal indirect,
    BigDecimal total,
    BigDecimal valueForYear,
    String bmRoute,
    String source) {
}
