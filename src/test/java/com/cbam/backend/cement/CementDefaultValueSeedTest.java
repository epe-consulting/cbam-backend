package com.cbam.backend.cement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cbam.backend.defaultvalue.persistence.entity.CbamDefaultValue;
import com.cbam.backend.defaultvalue.service.CbamDefaultValueService;
import com.cbam.backend.defaultvalue.service.DefaultValueResult;
import com.cbam.backend.ironsteel.SteelFixtures;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

/**
 * Compares seed post/content/040 with the PM's independent extraction of Implementing Regulation
 * (EU) 2026/1740 (docs/cement-implementation-spec.md Appendix A, copied to
 * src/test/resources/cement/spec-appendix-a.md): every value, NULL-ness, route, page and the
 * computed mark-up columns (x 1,10 / 1,20 / 1,30, 2026/1740 Annex I introduction p. 4).
 */
class CementDefaultValueSeedTest {

  private static final String APPENDIX = "cement/spec-appendix-a.md";
  private static final List<String> CODES = List.of("2507 00 80 80", "2523 10 00 10",
      "2523 10 00 90", "2523 21 00", "2523 29 00", "2523 30 00", "2523 90 00 10",
      "2523 90 00 90");
  private static final Pattern CELL = Pattern.compile(
      "^([\\d,]+)/([\\d,]+)/\\*\\*([\\d,]+)\\*\\*(?: (\\([AB]\\)))?$");
  private static final Pattern PAGE = Pattern.compile(", p\\. (\\d+);");
  /** App country names that differ from the stored Annex I name (is_country_alias, post/021). */
  private static final Map<String, String> APP_NAME = Map.of("Türkiye", "Turkey",
      "Myanmar/Burma", "Myanmar");

  private record Country(String printed, String stored, int pageFrom, int pageTo,
      List<String> cells) {
  }

  private static List<Country> appendixCountries() {
    List<Country> list = new ArrayList<>();
    boolean in = false;
    for (String line : CementFixtures.lines(APPENDIX)) {
      if (line.startsWith("### A1")) {
        in = true;
      } else if (line.startsWith("### A2")) {
        in = false;
      }
      String[] c = line.split("\\|", -1);
      if (!in || c.length < 14 || !c[1].trim().matches("\\d+")) {
        continue;
      }
      String printed = c[2].trim();
      String stored = c[3].trim().equals("= printed") ? printed : c[3].trim().replace("`", "");
      String[] pages = c[4].trim().split("–");
      List<String> cells = new ArrayList<>();
      for (int i = 5; i < 13; i++) {
        cells.add(c[i].trim());
      }
      list.add(new Country(printed, stored, Integer.parseInt(pages[0]),
          Integer.parseInt(pages[pages.length - 1]), cells));
    }
    return list;
  }

  private static Map<String, Map<String, CbamDefaultValue>> seed() {
    return CementFixtures.cementDefaultRows().stream().collect(Collectors.groupingBy(
        CbamDefaultValue::getCountry, LinkedHashMap::new,
        Collectors.toMap(CbamDefaultValue::getCnCodeDigits, Function.identity())));
  }

  private static BigDecimal num(String s) {
    return new BigDecimal(s.replace(',', '.'));
  }

  private static boolean same(BigDecimal a, BigDecimal b) {
    return a == null ? b == null : b != null && a.compareTo(b) == 0;
  }

  private static void checkMarkup(String key, CbamDefaultValue r, List<String> diffs) {
    BigDecimal t = r.getTotal();
    BigDecimal[] expected = t == null ? new BigDecimal[3] : new BigDecimal[] {
        t.multiply(new BigDecimal("1.10")), t.multiply(new BigDecimal("1.20")),
        t.multiply(new BigDecimal("1.30"))};
    BigDecimal[] actual = {r.getValue2026(), r.getValue2027(), r.getValue2028Onwards()};
    for (int i = 0; i < 3; i++) {
      if (!same(expected[i], actual[i])) {
        diffs.add(key + " mark-up col " + i + ": expected " + expected[i] + " seed " + actual[i]);
      }
    }
  }

  @Test
  void annexOneMatchesAppendixA1() {
    List<Country> countries = appendixCountries();
    assertEquals(101, countries.size(), "country tables with a Cement block");
    Map<String, Map<String, CbamDefaultValue>> seed = seed();
    List<String> diffs = new ArrayList<>();
    int numeric = 0;
    for (Country c : countries) {
      Map<String, CbamDefaultValue> rows = seed.getOrDefault(c.stored(), Map.of());
      if (rows.size() != 8) {
        diffs.add(c.stored() + ": " + rows.size() + " rows");
      }
      for (int i = 0; i < 8; i++) {
        String code = CODES.get(i);
        String key = c.stored() + " " + code;
        CbamDefaultValue r = rows.get(code.replace(" ", ""));
        if (r == null) {
          diffs.add(key + ": missing");
          continue;
        }
        String cell = c.cells().get(i);
        BigDecimal d = null;
        BigDecimal in = null;
        BigDecimal t = null;
        String route = null;
        if (!cell.equals("–")) {
          Matcher m = CELL.matcher(cell);
          assertTrue(m.matches(), "appendix cell " + key + ": " + cell);
          d = num(m.group(1));
          in = num(m.group(2));
          t = num(m.group(3));
          route = m.group(4);
          numeric++;
          if (d.add(in).subtract(t).abs().compareTo(new BigDecimal("0.011")) > 0) {
            diffs.add(key + ": direct + indirect - total > 0,011");
          }
        }
        if (!same(d, r.getDirect()) || !same(in, r.getIndirect()) || !same(t, r.getTotal())) {
          diffs.add(key + ": appendix " + d + "/" + in + "/" + t + " seed " + r.getDirect()
              + "/" + r.getIndirect() + "/" + r.getTotal());
        }
        if (!java.util.Objects.equals(route, r.getBmRoute())) {
          diffs.add(key + ": route " + route + " vs " + r.getBmRoute());
        }
        checkMarkup(key, r, diffs);
        if (!"CEMENT".equals(r.getSector()) || !code.equals(r.getCnCode())) {
          diffs.add(key + ": sector/cn_code " + r.getSector() + " " + r.getCnCode());
        }
        Matcher p = PAGE.matcher(r.getSource());
        if (!p.find() || Integer.parseInt(p.group(1)) < c.pageFrom()
            || Integer.parseInt(p.group(1)) > c.pageTo()
            || !r.getSource().contains("2026/1740") || !r.getSource().contains(c.printed())) {
          diffs.add(key + ": source " + r.getSource());
        }
      }
    }
    assertTrue(diffs.isEmpty(), () -> diffs.size() + " differences: " + diffs);
    assertEquals(337, numeric, "numeric Annex I rows (spec §2.3.1)");
  }

  @Test
  void annexFourMatchesAppendixA2() {
    Map<String, CbamDefaultValue> rows = seed().get(CbamDefaultValueService.UNKNOWN_COUNTRY);
    assertEquals(8, rows.size());
    boolean in = false;
    int compared = 0;
    for (String line : CementFixtures.lines(APPENDIX)) {
      if (line.startsWith("### A2")) {
        in = true;
      }
      String[] c = line.split("\\|", -1);
      if (!in || c.length < 9 || !c[1].trim().startsWith("25")) {
        continue;
      }
      CbamDefaultValue r = rows.get(c[1].trim().replace(" ", ""));
      BigDecimal highest = num(c[3].trim());
      assertTrue(same(highest, r.getDirect()) && same(highest, r.getTotal()), c[1]);
      assertEquals(null, r.getIndirect(), c[1]);
      String route = c[4].trim().equals("–") ? null : c[4].trim();
      assertEquals(route, r.getBmRoute(), c[1]);
      assertTrue(same(num(c[5].trim()), r.getValue2026()), c[1]);
      assertTrue(same(num(c[6].trim()), r.getValue2027()), c[1]);
      assertTrue(same(num(c[7].trim()), r.getValue2028Onwards()), c[1]);
      List<String> diffs = new ArrayList<>();
      checkMarkup(c[1], r, diffs);
      assertTrue(diffs.isEmpty(), diffs::toString);
      assertTrue(r.getSource().contains("2026/1740, Annex II"), r.getSource());
      compared++;
    }
    assertEquals(8, compared);
    assertEquals(816, CementFixtures.cementDefaultRows().size(), "101 x 8 + 8 rows");
    assertEquals(345, CementFixtures.cementDefaultRows().stream()
        .filter(r -> r.getTotal() != null).count(), "numeric rows incl. Annex IV");
  }

  @Test
  void cementRowsDoNotCollideWithExistingSeeds() {
    // 040 upserts on (country, cn_code_digits): it must never touch a row of post/019
    Set<String> existing = new HashSet<>();
    for (CbamDefaultValue r : SteelFixtures.defaultRows()) {
      existing.add(r.getCountry() + "|" + r.getCnCodeDigits());
    }
    for (CbamDefaultValue r : CementFixtures.cementDefaultRows()) {
      assertFalse(existing.contains(r.getCountry() + "|" + r.getCnCodeDigits()),
          r.getCountry() + " " + r.getCnCode());
    }
    Set<String> keys = new HashSet<>();
    for (CbamDefaultValue r : CementFixtures.cementDefaultRows()) {
      assertTrue(keys.add(r.getCountry() + "|" + r.getCnCodeDigits()), "duplicate key");
    }
  }

  @Test
  void everyCountryResolvesToItsOwnTableWithTheAppName() {
    // spec §2.3.5: every one of the 100 countries resolves via getDefault with the app name
    Set<String> appCountries = new HashSet<>();
    Pattern row = Pattern.compile("^\\s*\\('((?:[^']|'')*)', (true|false), (\\d+)\\),?\\s*;?\\s*$");
    for (String line : CementFixtures.lines("db/changelog/post/content/016-seed-countries.sql")) {
      Matcher m = row.matcher(line);
      if (m.matches()) {
        appCountries.add(m.group(1).replace("''", "'"));
      }
    }
    CbamDefaultValueService service = CementFixtures.defaultValueService();
    Map<String, Map<String, CbamDefaultValue>> seed = seed();
    List<String> problems = new ArrayList<>();
    int resolved = 0;
    for (Country c : appendixCountries()) {
      if (c.stored().equals(CbamDefaultValueService.OTHER_COUNTRIES)) {
        continue;
      }
      String app = APP_NAME.getOrDefault(c.stored(), c.stored());
      if (!appCountries.contains(app)) {
        problems.add(app + ": not an app country name");
        continue;
      }
      Optional<CbamDefaultValue> numericRow = seed.get(c.stored()).values().stream()
          .filter(r -> r.getTotal() != null).findFirst();
      if (numericRow.isEmpty()) {
        problems.add(c.stored() + ": no numeric row");
        continue;
      }
      Optional<DefaultValueResult> r = service.getDefault(numericRow.get().getCnCodeDigits(), app,
          2026);
      if (r.isEmpty() || r.get().fallbackUsed() || !c.stored().equals(r.get().country())) {
        problems.add(app + " -> " + r.map(DefaultValueResult::country).orElse("none"));
      } else {
        resolved++;
      }
    }
    assertTrue(problems.isEmpty(), problems::toString);
    assertEquals(100, resolved);
  }

  @Test
  void fallbackForDashAndUnlistedCountries() {
    CbamDefaultValueService service = CementFixtures.defaultValueService();
    // Bosnia and Herzegovina 2523 21 00 is '-' (p. 211) -> Other countries 1,450 x 1,1
    DefaultValueResult bih = service.getDefault("25232100", "Bosnia and Herzegovina", 2026)
        .orElseThrow();
    assertTrue(bih.fallbackUsed());
    assertEquals(0, new BigDecimal("1.595").compareTo(bih.valueForYear()));
    // Montenegro has no cement table
    assertTrue(service.getDefault("25232900", "Montenegro", 2026).orElseThrow().fallbackUsed());
    // 8-digit clinker code matches no TARIC row -> nothing (callers must pass the TARIC)
    assertTrue(service.getDefault("25231000", "Bosnia and Herzegovina", 2026).isEmpty());
    Map<String, Integer> perCountry = new HashMap<>();
    CementFixtures.cementDefaultRows().forEach(r -> perCountry.merge(r.getCountry(), 1,
        Integer::sum));
    assertEquals(102, perCountry.size(), "101 Annex I tables + Annex IV");
  }
}
