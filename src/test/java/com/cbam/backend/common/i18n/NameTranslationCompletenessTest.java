package com.cbam.backend.common.i18n;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/**
 * Every CN code, product category, standard factor and seeded emission factor text has a Bosnian
 * name in post/content/033-035, the translation files have no rows for things that are not seeded,
 * and they never change the base (source) columns. Reads the changelog SQL; no database needed.
 */
class NameTranslationCompletenessTest {

  private static final Path DIR = Path.of("src/main/resources/db/changelog");
  private static final Pattern QUOTED = Pattern.compile("'((?:[^']|'')*)'");
  /** Tuple line whose first value is a quoted string: {@code ('7603', ...} */
  private static final Pattern TUPLE = Pattern.compile("^\\s*\\(\\s*'((?:[^']|'')*)'");

  private static String read(String file) throws IOException {
    return Files.readString(DIR.resolve(file), StandardCharsets.UTF_8);
  }

  /** First quoted value of every tuple line between {@code startMarker} and {@code endMarker}. */
  private static Map<String, String> tuples(String sql, String startMarker, String endMarker) {
    int start = sql.indexOf(startMarker);
    assertTrue(start >= 0, "marker not found: " + startMarker);
    int end = endMarker == null ? sql.length() : sql.indexOf(endMarker, start);
    Map<String, String> result = new LinkedHashMap<>();
    for (String line : sql.substring(start, end < 0 ? sql.length() : end).split("\n")) {
      Matcher t = TUPLE.matcher(line);
      if (t.find()) {
        List<String> values = quoted(line);
        result.put(unescape(t.group(1)), values.size() > 1 ? values.get(1) : null);
      }
    }
    return result;
  }

  private static List<String> quoted(String line) {
    List<String> values = new ArrayList<>();
    Matcher m = QUOTED.matcher(line);
    while (m.find()) {
      values.add(unescape(m.group(1)));
    }
    return values;
  }

  private static String unescape(String s) {
    return s.replace("''", "'");
  }

  private static void assertSameKeys(Set<String> seeded, Set<String> translated, String what) {
    Set<String> missing = new LinkedHashSet<>(seeded);
    missing.removeAll(translated);
    assertTrue(missing.isEmpty(), what + " without Bosnian name: " + missing);
    Set<String> stale = new LinkedHashSet<>(translated);
    stale.removeAll(seeded);
    assertTrue(stale.isEmpty(), what + " translated but not seeded: " + stale);
  }

  @Test
  void everyCnCodeHasABosnianDescription() throws IOException {
    Set<String> seeded = new LinkedHashSet<>();
    seeded.addAll(tuples(read("pre/031-create-cn-codes-table.sql"), "INSERT INTO cn_codes", null).keySet());
    seeded.addAll(tuples(read("pre/033-cn-codes-sector-and-iron-steel.sql"), "INSERT INTO cn_codes", null).keySet());
    assertEquals(57, seeded.size(), "CN codes seeded by pre/031 + pre/033");
    Map<String, String> bs = tuples(read("post/content/033-cn-code-translations-bs.sql"), "INSERT INTO cn_code_translation", null);
    assertSameKeys(seeded, bs.keySet(), "CN codes");
    bs.forEach((k, v) -> assertFalse(v == null || v.isBlank(), "blank description for " + k));
  }

  @Test
  void cn7601IsAddedWithCategoryAndBosnianDescription() throws IOException {
    // post/content/038: CN 7601 per Regulation (EU) 2023/956 Annex I (p. 47) and
    // IR 2025/2547 Annex I pt 2 Table 1 (p. 17, aggregated goods category "Unwrought aluminium").
    Map<String, String> added = tuples(read("post/content/038-cn-7601-unwrought-aluminium.sql"), "INSERT INTO cn_codes", "ON CONFLICT");
    assertEquals(Set.of("7601"), added.keySet());
    assertEquals("Unwrought aluminium", added.get("7601"));
    String sql = read("post/content/038-cn-7601-unwrought-aluminium.sql");
    assertTrue(sql.contains("'ALUMINIUM', 'Unwrought aluminium')"), "sector and aggregated goods category");
    assertTrue(sql.contains("SELECT c.id, 'bs', 'Neobrađeni aluminij'") && sql.contains("WHERE c.cn_code = '7601'"),
        "Bosnian description for 7601");
  }

  @Test
  void everyProductCategoryHasABosnianName() throws IOException {
    Set<String> seeded = tuples(read("pre/006-create-product-tables.sql"), "INSERT INTO product_category", "ON CONFLICT").keySet();
    assertEquals(Set.of("CEMENT", "IRON_AND_STEEL", "ALUMINIUM", "FERTILIZERS", "ELECTRICITY", "HYDROGEN"), seeded);
    Map<String, String> bs = tuples(read("post/content/034-category-and-factor-translations-bs.sql"),
        "INSERT INTO product_category_translation", "ON CONFLICT");
    assertSameKeys(seeded, bs.keySet(), "Product categories");
    assertEquals("Željezo i čelik", bs.get("IRON_AND_STEEL"));
  }

  @Test
  void everyStandardFactorHasABosnianDescription() throws IOException {
    Set<String> seeded = tuples(read("post/content/018-seed-cbam-standard-factors.sql"), "INSERT INTO cbam_standard_factor", null).keySet();
    assertEquals(75, seeded.size(), "standard factors seeded by post/018");
    String sql = read("post/content/034-category-and-factor-translations-bs.sql");
    int bsStart = sql.indexOf("INSERT INTO cbam_standard_factor_translation");
    Map<String, String> bs = tuples(sql.substring(bsStart), "INSERT INTO cbam_standard_factor_translation", "ON CONFLICT");
    assertSameKeys(seeded, bs.keySet(), "Standard factors");
  }

  @Test
  void everySeededEmissionFactorTextHasABosnianName() throws IOException {
    // sector, subsector, subsubsector, emission_factor_name = first four values of the seed tuples
    Set<String> seeded = new LinkedHashSet<>();
    for (String file : List.of("post/content/006-questions-and-options.sql", "post/content/013-seed-aib-electricity-factors.sql")) {
      for (String line : read(file).split("\n")) {
        if (line.startsWith("('Fuels'") || line.startsWith("('Energy'")) {
          List<String> values = quoted(line);
          seeded.addAll(values.subList(0, 4));
        }
      }
    }
    assertEquals(227, seeded.size(), "distinct seeded sector / subsector / subsubsector / name texts");
    Map<String, String> bs = tuples(read("post/content/035-emission-factor-name-translations-bs.sql"),
        "INSERT INTO emission_factor_name_translation", "ON CONFLICT");
    assertSameKeys(seeded, bs.keySet(), "Emission factor texts");
    assertEquals("Prirodni plin", quoted(lineOf("post/content/035-emission-factor-name-translations-bs.sql", "('Natural gas',")).get(2));
  }

  private static String lineOf(String file, String start) throws IOException {
    for (String line : read(file).split("\n")) {
      if (line.trim().startsWith(start)) {
        return line;
      }
    }
    throw new AssertionError("line not found: " + start);
  }

  @Test
  void ferroAlloyNamesUseTheJoinedSpelling() throws IOException {
    // post/content/037 corrects the hyphenated "Fero-X" forms of 033 to "FeroX"
    Map<String, String> bs = tuples(read("post/content/033-cn-code-translations-bs.sql"), "INSERT INTO cn_code_translation", null);
    Map<String, String> fix = tuples(read("post/content/037-cn-ferroalloy-spelling-bs.sql"), "JOIN (VALUES", null);
    bs.putAll(fix);
    assertEquals(Map.of("7202 1", "Feromangan", "7202 4", "Ferohrom", "7202 6", "Feronikal"), fix);
    bs.forEach((k, v) -> assertFalse(v.contains("Fero-"), "hyphenated ferro-alloy name for " + k));
  }

  @Test
  void translationFilesNeverChangeTheSourceColumns() throws IOException {
    Pattern baseUpdate = Pattern.compile("(?i)\\b(UPDATE|DELETE\\s+FROM)\\s+(cn_codes|product_category|cbam_standard_factor|emission_factors)\\b(?!_)");
    for (String file : List.of("pre/039-name-translation-tables.sql", "post/content/033-cn-code-translations-bs.sql",
        "post/content/034-category-and-factor-translations-bs.sql",
        "post/content/035-emission-factor-name-translations-bs.sql", "post/content/036-name-translations-bs-guard.sql")) {
      assertFalse(baseUpdate.matcher(read(file)).find(), file + " must not update or delete source rows");
    }
  }
}
