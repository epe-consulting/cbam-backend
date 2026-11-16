package com.cbam.backend.defaultvalue.service;

import com.cbam.backend.defaultvalue.persistence.entity.CbamDefaultValue;
import com.cbam.backend.defaultvalue.repository.CbamDefaultValueRepository;
import com.cbam.backend.defaultvalue.repository.CountryAliasRepository;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lookup of the legal CBAM default values (Implementing Regulation (EU) 2025/2621).
 *
 * <p>Rules implemented (2025/2621 Annex I introduction, p. 4): where a country is not listed,
 * or it is listed but the value is missing or shown as '–', the value of the table
 * 'Other countries and territories' is used. Rows exist at 4, 6 and 8 digit CN level; the most
 * specific row whose code is a prefix of the requested code is used. For precursors whose
 * country of production cannot be identified, Annex IV applies (2025/2621 Art. 1(5)).
 * Only the definitive period (2026 onwards) is supported.
 */
@Service
public class CbamDefaultValueService {

  /** Name of the Annex I fallback table as stored in cbam_default_value.country. */
  public static final String OTHER_COUNTRIES = "Other countries and territories";

  /** Name used for the Annex IV rows (precursor, country of production unknown). */
  public static final String UNKNOWN_COUNTRY = "Unknown country of production";

  /** First year of the definitive period (Regulation (EU) 2023/956 Art. 36). */
  public static final int FIRST_DEFINITIVE_YEAR = 2026;

  /** Spellings that are not app country names but must map to a table name. */
  private static final Map<String, String> FIXED_NAMES = Map.of(
      "turkiye", "Türkiye",
      "other countries and territories", OTHER_COUNTRIES);

  private final CbamDefaultValueRepository repository;
  private final CountryAliasRepository aliasRepository;

  /** Creates the service on top of the default value and country alias repositories. */
  public CbamDefaultValueService(CbamDefaultValueRepository repository,
      CountryAliasRepository aliasRepository) {
    this.repository = repository;
    this.aliasRepository = aliasRepository;
  }

  /**
   * Mark-up of 2025/2621 Annex I column headers in percent: 2026 10, 2027 20, 2028+ 30.
   */
  public static int markupPct(int year) {
    requireDefinitive(year);
    return year == 2026 ? 10 : year == 2027 ? 20 : 30;
  }

  /**
   * Name of the 2025/2621 Annex I table for an app country name (is_country_alias, e.g.
   * Turkey to Türkiye, Myanmar to Myanmar/Burma); unchanged if no alias exists.
   */
  public String annexOneName(String country) {
    return canonicalCountry(country);
  }

  /**
   * Default value for a good of {@code cnCode} originating in {@code country}, for the
   * reporting {@code year}, with fallback to 'Other countries and territories'.
   *
   * @param cnCode CN code, with or without spaces (4 to 8 digits)
   * @param country country of origin as named in the regulation (aliases such as "Turkey" ok)
   * @param year reporting year, 2026 or later
   * @return the resolved value, or empty if neither the country nor the fallback table has one
   */
  @Transactional(readOnly = true)
  public Optional<DefaultValueResult> getDefault(String cnCode, String country, int year) {
    requireDefinitive(year);
    String digits = normalizeCn(cnCode);
    String canonical = canonicalCountry(country);
    if (canonical != null && !OTHER_COUNTRIES.equalsIgnoreCase(canonical)) {
      Optional<DefaultValueResult> own = lookup(digits, cnCode, country, canonical, year, false);
      if (own.isPresent()) {
        return own;
      }
    }
    return lookup(digits, cnCode, country, OTHER_COUNTRIES, year, canonical == null
        || !OTHER_COUNTRIES.equalsIgnoreCase(canonical));
  }

  /**
   * Default value of a precursor whose country of production cannot be identified
   * (2025/2621 Art. 1(5) and Annex IV).
   */
  @Transactional(readOnly = true)
  public Optional<DefaultValueResult> getUnknownOriginPrecursorDefault(String cnCode, int year) {
    requireDefinitive(year);
    return lookup(normalizeCn(cnCode), cnCode, null, UNKNOWN_COUNTRY, year, false);
  }

  /**
   * Picks the value column for the reporting year: 2026, 2027, or 2028 and onwards.
   */
  public static BigDecimal valueForYear(CbamDefaultValue row, int year) {
    requireDefinitive(year);
    if (year == 2026) {
      return row.getValue2026();
    }
    if (year == 2027) {
      return row.getValue2027();
    }
    return row.getValue2028Onwards();
  }

  /**
   * Removes spaces and dots from a CN code ("7208 10 00" becomes "72081000").
   */
  public static String normalizeCn(String cnCode) {
    if (cnCode == null) {
      throw new IllegalArgumentException("CN code is required");
    }
    String digits = cnCode.replaceAll("[\\s.]", "");
    if (!digits.matches("\\d{4,10}")) {
      throw new IllegalArgumentException("Invalid CN code: " + cnCode);
    }
    return digits;
  }

  private Optional<DefaultValueResult> lookup(String digits, String requestedCn,
      String requestedCountry, String tableCountry, int year, boolean fallback) {
    List<CbamDefaultValue> rows = repository.findByCountryIgnoreCase(tableCountry);
    Optional<CbamDefaultValue> best = rows.stream()
        .filter(r -> r.getCnCodeDigits() != null && digits.startsWith(r.getCnCodeDigits()))
        .max(Comparator.comparingInt(r -> r.getCnCodeDigits().length()));
    if (best.isEmpty()) {
      return Optional.empty();
    }
    CbamDefaultValue row = best.get();
    BigDecimal value = valueForYear(row, year);
    if (value == null) {
      // '–' in the most specific row: Annex I says use 'Other countries and territories'.
      return Optional.empty();
    }
    return Optional.of(new DefaultValueResult(requestedCn, row.getCnCode(), requestedCountry,
        row.getCountry(), fallback, year, row.getDirect(), row.getIndirect(), row.getTotal(),
        value, row.getBmRoute(), row.getSource()));
  }

  private String canonicalCountry(String country) {
    if (country == null || country.isBlank()) {
      return null;
    }
    String trimmed = country.trim();
    String fixed = FIXED_NAMES.get(trimmed.toLowerCase());
    if (fixed != null) {
      return fixed;
    }
    return aliasRepository == null ? trimmed
        : aliasRepository.findFirstByAppCountryIgnoreCase(trimmed)
            .map(a -> a.getDvaAnnex1Name()).orElse(trimmed);
  }

  private static void requireDefinitive(int year) {
    if (year < FIRST_DEFINITIVE_YEAR) {
      throw new IllegalArgumentException(
          "Default values of 2025/2621 apply from 2026 (definitive period); got " + year);
    }
  }
}
