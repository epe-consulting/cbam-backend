package com.cbam.backend.defaultvalue.service;

import com.cbam.backend.defaultvalue.persistence.entity.CbamDefaultValue;
import com.cbam.backend.defaultvalue.repository.CbamDefaultValueRepository;
import com.cbam.backend.defaultvalue.repository.CountryAliasRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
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
  private final Map<String, Map<String, List<CbamDefaultValue>>> sectorCache =
      new ConcurrentHashMap<>();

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
      Lookup own = lookup(digits, cnCode, country, canonical, year, false);
      if (own.ambiguous()) {
        // The country table has different values below this code: the fallback table must not be
        // used to hide that (the good is in the country table, just not identified precisely).
        return Optional.empty();
      }
      if (own.result().isPresent()) {
        return own.result();
      }
    }
    return lookup(digits, cnCode, country, OTHER_COUNTRIES, year, canonical == null
        || !OTHER_COUNTRIES.equalsIgnoreCase(canonical)).result();
  }

  /**
   * Default value of a precursor whose country of production cannot be identified
   * (2025/2621 Art. 1(5) and Annex IV).
   */
  @Transactional(readOnly = true)
  public Optional<DefaultValueResult> getUnknownOriginPrecursorDefault(String cnCode, int year) {
    requireDefinitive(year);
    return lookup(normalizeCn(cnCode), cnCode, null, UNKNOWN_COUNTRY, year, false).result();
  }

  /**
   * True when {@code cnCode} is too short to pick one default value: in at least one country
   * table of {@code sector} (Annex I and Annex IV) the rows below the code carry different values
   * (any year column, or direct / indirect / total). Annex I lists rows at 4, 6 and 8 digit level;
   * a shorter code is enough only where all of them agree (e.g. 7208: one row; 7318: 15 rows with
   * six different values, Other countries and territories).
   */
  @Transactional(readOnly = true)
  public boolean isTooShort(String cnCode, String sector) {
    String digits = normalizeCn(cnCode);
    for (List<CbamDefaultValue> table : rowsByCountry(sector).values()) {
      if (ambiguousBelow(table, digits)) {
        return true;
      }
    }
    return false;
  }

  /**
   * Distinct rows below {@code cnCode} in the tables of {@code sector} (codes longer than the
   * prefix), ordered by code; description as printed in 2025/2621 Annex I.
   */
  @Transactional(readOnly = true)
  public List<SubCode> subCodes(String cnCode, String sector) {
    String digits = normalizeCn(cnCode);
    Map<String, SubCode> byDigits = new TreeMap<>();
    for (List<CbamDefaultValue> table : rowsByCountry(sector).values()) {
      for (CbamDefaultValue r : table) {
        String d = r.getCnCodeDigits();
        if (d != null && d.length() > digits.length() && d.startsWith(digits)) {
          byDigits.putIfAbsent(d, new SubCode(r.getCnCode(), d, r.getDescription()));
        }
      }
    }
    return new ArrayList<>(byDigits.values());
  }

  /**
   * One CN row below a heading.
   *
   * @param cnCode code as printed in 2025/2621 Annex I
   * @param cnDigits digits only
   * @param description description as printed
   */
  public record SubCode(String cnCode, String cnDigits, String description) {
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

  /** Outcome of one table lookup: a result, nothing, or a code too short for this table. */
  private record Lookup(Optional<DefaultValueResult> result, boolean ambiguous) {
    static final Lookup NONE = new Lookup(Optional.empty(), false);
    static final Lookup AMBIGUOUS = new Lookup(Optional.empty(), true);
  }

  private Lookup lookup(String digits, String requestedCn,
      String requestedCountry, String tableCountry, int year, boolean fallback) {
    List<CbamDefaultValue> rows = repository.findByCountryIgnoreCase(tableCountry);
    if (ambiguousBelow(rows, digits)) {
      return Lookup.AMBIGUOUS;
    }
    Optional<CbamDefaultValue> best = longestPrefixRow(rows, digits);
    if (best.isEmpty()) {
      // A code shorter than the printed rows (e.g. 7217 with rows 7217 10 … 7217 90): all rows
      // below it carry the same values (checked above), so any of them is the value of the code.
      best = rowsBelow(rows, digits).stream()
          .min(Comparator.comparing(CbamDefaultValue::getCnCodeDigits));
    }
    if (best.isEmpty()) {
      return Lookup.NONE;
    }
    CbamDefaultValue row = best.get();
    BigDecimal value = valueForYear(row, year);
    if (value == null) {
      // '–' in the most specific row: Annex I says use 'Other countries and territories'.
      return Lookup.NONE;
    }
    return new Lookup(Optional.of(new DefaultValueResult(requestedCn, row.getCnCode(),
        requestedCountry, row.getCountry(), fallback, year, row.getDirect(), row.getIndirect(),
        row.getTotal(), value, row.getBmRoute(), row.getSource())), false);
  }

  private static Optional<CbamDefaultValue> longestPrefixRow(List<CbamDefaultValue> rows,
      String digits) {
    return rows.stream()
        .filter(r -> r.getCnCodeDigits() != null && digits.startsWith(r.getCnCodeDigits()))
        .max(Comparator.comparingInt(r -> r.getCnCodeDigits().length()));
  }

  private static List<CbamDefaultValue> rowsBelow(List<CbamDefaultValue> rows, String digits) {
    List<CbamDefaultValue> below = new ArrayList<>();
    for (CbamDefaultValue r : rows) {
      String d = r.getCnCodeDigits();
      if (d != null && d.length() > digits.length() && d.startsWith(digits)) {
        below.add(r);
      }
    }
    return below;
  }

  /**
   * True when the rows below {@code digits} (plus the row the code itself falls under, if any)
   * do not all carry the same values. A code with nothing below it is never ambiguous.
   */
  static boolean ambiguousBelow(List<CbamDefaultValue> rows, String digits) {
    List<CbamDefaultValue> below = rowsBelow(rows, digits);
    if (below.isEmpty()) {
      return false;
    }
    Set<List<BigDecimal>> values = new HashSet<>();
    longestPrefixRow(rows, digits).ifPresent(r -> values.add(signature(r)));
    for (CbamDefaultValue r : below) {
      values.add(signature(r));
    }
    return values.size() > 1;
  }

  /** Values compared between rows; scale-independent (2,290 equals 2,29). */
  private static List<BigDecimal> signature(CbamDefaultValue r) {
    return Arrays.asList(strip(r.getDirect()), strip(r.getIndirect()), strip(r.getTotal()),
        strip(r.getValue2026()), strip(r.getValue2027()), strip(r.getValue2028Onwards()));
  }

  private static BigDecimal strip(BigDecimal v) {
    return v == null ? null : v.stripTrailingZeros();
  }

  /** Rows of a sector grouped by country table; loaded once (seed data does not change at runtime). */
  private Map<String, List<CbamDefaultValue>> rowsByCountry(String sector) {
    return sectorCache.computeIfAbsent(sector, s -> {
      Map<String, List<CbamDefaultValue>> byCountry = new HashMap<>();
      for (CbamDefaultValue r : repository.findBySector(s)) {
        byCountry.computeIfAbsent(r.getCountry(), k -> new ArrayList<>()).add(r);
      }
      return byCountry;
    });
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
