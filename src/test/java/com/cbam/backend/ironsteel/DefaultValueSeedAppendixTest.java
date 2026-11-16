package com.cbam.backend.ironsteel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cbam.backend.defaultvalue.persistence.entity.CbamDefaultValue;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

/**
 * Compares seed post/content/019 with the PM's independent extraction of 2025/2621
 * (spec v1.3 Appendix A, copied to src/test/resources/steel/spec-appendix-a.md):
 * A1 Bosnia and Herzegovina, A2 Other countries and territories (Annex I), A3 Annex IV.
 */
class DefaultValueSeedAppendixTest {

  private static final String APPENDIX = "steel/spec-appendix-a.md";

  @Test
  void seedMatchesAppendixA() throws IOException {
    String country = null;
    boolean annexFour = false;
    int compared = 0;
    int seeBelow = 0;
    List<String> diffs = new ArrayList<>();
    Map<String, Map<String, CbamDefaultValue>> seed = SteelFixtures.defaultRows().stream()
        .filter(r -> "IRON_AND_STEEL".equals(r.getSector()))
        .collect(Collectors.groupingBy(CbamDefaultValue::getCountry,
            Collectors.toMap(CbamDefaultValue::getCnCodeDigits, Function.identity())));
    Map<String, Integer> expectedCounts = new java.util.HashMap<>();
    for (String line : lines()) {
      if (line.startsWith("### A1")) {
        country = "Bosnia and Herzegovina";
        annexFour = false;
      } else if (line.startsWith("### A2")) {
        country = "Other countries and territories";
        annexFour = false;
      } else if (line.startsWith("### A3")) {
        country = "Unknown country of production";
        annexFour = true;
      }
      if (country == null || !line.matches("^\\| \\d{4}.*")) {
        continue;
      }
      String[] c = line.split("\\|", -1);
      String cn = c[1].trim();
      String digits = cn.replace(" ", "");
      CbamDefaultValue row = seed.getOrDefault(country, Map.of()).get(digits);
      if (c[2].trim().equalsIgnoreCase("see below")) {
        seeBelow++;
        if (row != null) {
          diffs.add(country + " " + cn + ": 'see below' parent must not be seeded");
        }
        continue;
      }
      expectedCounts.merge(country, 1, Integer::sum);
      if (row == null) {
        diffs.add(country + " " + cn + ": missing in seed");
        continue;
      }
      List<BigDecimal> expected = new ArrayList<>();
      List<BigDecimal> actual;
      if (annexFour) {
        for (int i = 2; i <= 5; i++) {
          expected.add(num(c[i]));
        }
        actual = List.of(nz(row.getTotal()), nz(row.getValue2026()), nz(row.getValue2027()),
            nz(row.getValue2028Onwards()));
        if (!Objects.equals(row.getDirect(), row.getTotal()) || row.getIndirect() != null) {
          diffs.add(country + " " + cn + ": Annex IV direct must equal total, indirect NULL");
        }
      } else {
        for (int i = 2; i <= 7; i++) {
          expected.add(num(c[i]));
        }
        actual = List.of(nz(row.getDirect()), nz(row.getIndirect()), nz(row.getTotal()),
            nz(row.getValue2026()), nz(row.getValue2027()), nz(row.getValue2028Onwards()));
      }
      for (int i = 0; i < expected.size(); i++) {
        if (expected.get(i).compareTo(actual.get(i)) != 0) {
          diffs.add(country + " " + cn + " col " + i + ": appendix " + expected.get(i)
              + " seed " + actual.get(i));
        }
      }
      String route = c[annexFour ? 6 : 8].trim();
      String seedRoute = row.getBmRoute() == null ? "" : row.getBmRoute();
      if (!route.equals(seedRoute)) {
        diffs.add(country + " " + cn + ": route " + route + " vs " + seedRoute);
      }
      compared++;
    }
    for (Map.Entry<String, Integer> e : expectedCounts.entrySet()) {
      assertEquals(e.getValue().intValue(), seed.get(e.getKey()).size(),
          "iron & steel row count of " + e.getKey());
    }
    assertTrue(diffs.isEmpty(), () -> diffs.size() + " differences: " + diffs);
    assertEquals(600, compared, "rows compared (3 x 200)");
    assertEquals(63, seeBelow, "'see below' parents (3 x 21)");
  }

  /** "–" and "N/A" mean no value; compared as -1 against NULL seeded as -1. */
  private static BigDecimal num(String cell) {
    String s = cell.trim();
    if (s.isEmpty() || s.equals("–") || s.equals("-") || s.equals("_") || s.equals("N/A")) {
      return BigDecimal.ONE.negate();
    }
    return new BigDecimal(s.replace(" ", "").replace(',', '.'));
  }

  private static BigDecimal nz(BigDecimal v) {
    return v == null ? BigDecimal.ONE.negate() : v;
  }

  private static List<String> lines() throws IOException {
    try (InputStream in = DefaultValueSeedAppendixTest.class.getClassLoader()
        .getResourceAsStream(APPENDIX)) {
      return List.of(new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\n"));
    }
  }
}
