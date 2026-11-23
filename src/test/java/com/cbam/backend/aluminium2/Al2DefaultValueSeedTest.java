package com.cbam.backend.aluminium2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cbam.backend.aluminium2.model.Al2DefaultValue;
import com.cbam.backend.aluminium2.persistence.entity.Al2DefaultValueOverride;
import com.cbam.backend.aluminium2.service.Al2CalculationException;
import com.cbam.backend.aluminium2.service.Al2DefaultValueService;
import com.cbam.backend.defaultvalue.persistence.entity.CbamDefaultValue;
import com.cbam.backend.ironsteel.SteelFixtures;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Default values of Aluminium II (spec §2.3.3, §2.3.4, Appendix A T2, Appendix B) on the real seed
 * 019 plus the 30 IR (EU) 2026/1740 corrections of post/content/047 (BQ-1 option B, user decision
 * 2026-11-23).
 */
class Al2DefaultValueSeedTest {

  /**
   * SHA-256 over the sorted lines "country|cn_code_digits|total" (total without trailing zeros) of
   * the 1 656 ALUMINIUM rows of post/content/019, computed 2026-11-23. The PM verified these rows
   * against IR (EU) 2026/1740 (spec §2.3.1). BQ-1 option B keeps these shared rows unchanged (T12d);
   * the corrections live in al2_default_value_override.
   */
  private static final String ALUMINIUM_CHECKSUM =
      "ab5b0b382e61615d62991e0df0a641a82b59edc78cf914976b031f9f30781946";

  private static Al2DefaultValueService service;

  @BeforeAll
  static void init() {
    service = Al2Fixtures.defaultValueService();
  }

  private static void eq(String expected, BigDecimal actual) {
    assertEquals(0, new BigDecimal(expected).compareTo(actual),
        () -> "expected " + expected + " but was " + actual);
  }

  // ------------------------------------------------------------------ (c) seed guard

  @Test
  void aluminiumRowsOfTheSharedSeedAreUnchanged() throws Exception {
    List<String> rows = SteelFixtures.defaultRows().stream()
        .filter(r -> "ALUMINIUM".equals(r.getSector()))
        .map(Al2DefaultValueSeedTest::key).sorted().toList();
    assertEquals(1656, rows.size());
    assertEquals(69, SteelFixtures.defaultRows().stream()
        .filter(r -> "ALUMINIUM".equals(r.getSector())).map(CbamDefaultValue::getCountry)
        .distinct().count());
    byte[] h = MessageDigest.getInstance("SHA-256")
        .digest(String.join("\n", rows).getBytes(StandardCharsets.UTF_8));
    assertEquals(ALUMINIUM_CHECKSUM, HexFormat.of().formatHex(h));
  }

  private static String key(CbamDefaultValue r) {
    return r.getCountry() + "|" + r.getCnCodeDigits() + "|"
        + r.getTotal().stripTrailingZeros().toPlainString();
  }

  // ------------------------------------------------------------------ T2 (a-i, q)

  @Test
  void t2a_t2b_bosniaMarkupByYear() {
    Al2DefaultValue v = service.lookup("Bosnia and Herzegovina", "76011010", 2026, false);
    eq("1.700", v.total());
    eq("1.8700", v.value());
    assertEquals("7601", v.matchedCode());
    assertEquals("(K)", v.route());
    assertEquals(10, v.markupPct());
    assertFalse(v.fallbackUsed());
    assertTrue(v.source().contains("2026/1740, p. 217-218"), v.source());
    eq("2.0400", service.lookup("Bosnia and Herzegovina", "76011010", 2027, false).value());
    eq("2.2100", service.lookup("Bosnia and Herzegovina", "76011010", 2028, false).value());
    eq("2.2100", service.lookup("Bosnia and Herzegovina", "76011010", 2031, false).value());
  }

  @Test
  void t2c_computedNotStoredColumn() {
    // seed value_2027 = 4,443; total 3,703 x 1,2 = 4,4436 (OQ-AL2-2)
    eq("4.4436", service.lookup("Bosnia and Herzegovina", "76051900", 2027, false).value());
  }

  @Test
  void t2d_to_t2i() {
    eq("3.0030", service.lookup("Montenegro", "76061199", 2026, false).value());
    Al2DefaultValue serbia = service.lookup("Serbia", "76041090", 2026, false);
    eq("2.4970", serbia.value());
    assertEquals("(L)", serbia.route());
    for (String c : List.of("North Macedonia", "Albania", "Kosovo")) {
      Al2DefaultValue f = service.lookup(c, "76012080", 2026, false);
      eq("2.4233", f.value());
      assertTrue(f.fallbackUsed(), c);
      assertTrue(f.warningCodes().contains("AL2_W_DV_FALLBACK_OTHER"), c);
      assertEquals("(K)", f.route());
    }
    Al2DefaultValue tr = service.lookup("Turkey", "76071119", 2028, false);
    eq("3.9923", tr.value());
    assertEquals("Türkiye", tr.tableCountry());
    eq("6.6708", service.lookup("China", "76071119", 2027, false).value());
  }

  @Test
  void t2q_period_andNotFound() {
    assertEquals("AL2_E_PERIOD", assertThrows(Al2CalculationException.class,
        () -> service.lookup("Bosnia and Herzegovina", "76011010", 2025, false)).getCode());
  }

  @Test
  void annexFour_t3b() {
    Al2DefaultValue v = service.lookup(null, "76011090", 2026, true);
    eq("3.198", v.total());
    eq("3.5178", v.value());
    assertEquals("IV", v.annex());
  }

  // ------------------------------------------------------------- (b) Appendix B spot table

  /** Rows of Appendix B whose values are not touched by the 2026/1740 corrections. */
  @Test
  void appendixB_spotTable_unaffectedCells() {
    String[] codes = {"76011010", "76041090", "76051900", "76061199", "76071119", "76109010",
        "76169910", "76169990"};
    Object[][] table = {
        {"Bosnia and Herzegovina", "1.700", "3.059", "3.703", "4.532", "4.532", "3.721", "3.279",
            "4.532"},
        {"Montenegro", "1.700", "2.290", "2.280", "2.730", "2.730", "2.290", "2.050", "2.730"},
        {"Serbia", "0.360", "2.270", "2.238", "3.688", "3.688", "2.270", "1.513", "3.688"},
        {"Türkiye", "1.700", "3.741", "3.424", "2.714", "3.071", "2.674", "3.060", "3.060"},
        {"China", "3.000", "4.881", "4.881", "4.120", "5.559", "4.896", "4.542", "5.559"},
        {"Ukraine", "0.360", "0.730", "0.720", "1.180", "1.180", "0.730", "0.490", "1.180"},
        {"United Kingdom", "1.870", "2.170", "2.150", "2.610", "2.610", "2.170", "1.930", "2.610"},
        {"Kuwait", "0.360", "0.870", "0.860", "1.320", "1.320", "0.870", "0.630", "1.320"},
        // Tunisia 7616 cells from al2_default_value_override (2026/1740 p. 1528)
        {"Tunisia", "0.360", "1.000", "0.980", "1.440", "1.440", "1.000", "0.760", "1.440"},
        {"Other countries and territories", "2.203", "3.251", "3.184", "3.717", "3.893", "3.212",
            "2.953", "3.891"}};
    for (Object[] row : table) {
      for (int i = 0; i < codes.length; i++) {
        String expected = (String) row[i + 1];
        if (expected == null) {
          continue;
        }
        Al2DefaultValue v = service.lookup((String) row[0], codes[i], 2026, false);
        String ctx = row[0] + " " + codes[i];
        assertEquals(0, new BigDecimal(expected).compareTo(v.total()), ctx + " " + v.total());
        assertEquals(0, new BigDecimal(expected).multiply(new BigDecimal("1.1"))
            .compareTo(v.value()), ctx);
        assertEquals(row[0], v.tableCountry(), ctx);
      }
    }
    // Annex IV row incl. the corrected 7616 99 10 / 7616 99 90 (2026/1740 p. 1889)
    String[] annexIv = {"3.198", "4.881", "4.881", "4.986", "5.559", "4.896", "4.542", "5.559"};
    for (int i = 0; i < annexIv.length; i++) {
      eq(annexIv[i], service.lookup(null, codes[i], 2026, true).total());
    }
  }

  // ------------------------------------------------- (a) the 30 override rows (BQ-1 option B)

  @Test
  void overrideRowsOf047() {
    List<Al2DefaultValueOverride> rows = Al2Fixtures.overrideRows();
    assertEquals(30, rows.size());
    assertEquals(24, rows.stream().filter(r -> "Kuwait".equals(r.getCountry())
        && r.getTotal() == null && "(L)".equals(r.getBmRoute())).count());
    assertEquals(4, rows.stream().filter(r -> "Tunisia".equals(r.getCountry())
        && r.getCnCodeDigits().startsWith("7616") && "(L)".equals(r.getBmRoute())).count());
    assertTrue(rows.stream().allMatch(r -> r.getSource().contains("2026/1740")
        && r.getSource().matches(".*p\\. \\d+.*")));
    assertEquals(rows.size(), rows.stream()
        .map(r -> r.getCountry() + "|" + r.getCnCodeDigits()).distinct().count());
    Map<String, String> totals = Map.of("Unknown country of production|76169910", "4.542",
        "Unknown country of production|76169990", "5.559", "Tunisia|76161000", "1.440",
        "Tunisia|76169100", "1.440", "Tunisia|76169910", "0.760", "Tunisia|76169990", "1.440");
    totals.forEach((k, v) -> {
      Al2DefaultValueOverride r = rows.stream()
          .filter(x -> k.equals(x.getCountry() + "|" + x.getCnCodeDigits())).findFirst()
          .orElseThrow(() -> new AssertionError(k));
      eq(v, r.getTotal());
    });
  }

  @Test
  void bq1_correctedRows_t2j_t2k_t3f() {
    // T2j: Tunisia 7616 99 90 = 1,440 (L), 2026/1740 p. 1528 -> 1,5840 (seed alone: Other 3,891)
    Al2DefaultValue tun = service.lookup("Tunisia", "76169990", 2026, false);
    eq("1.5840", tun.value());
    assertEquals("(L)", tun.route());
    assertEquals("Tunisia", tun.tableCountry());
    assertFalse(tun.fallbackUsed());
    assertTrue(tun.dvcCorrection());
    assertTrue(tun.warningCodes().contains("AL2_W_DV_DVC_CORRECTION"));
    assertTrue(tun.source().contains("p. 1528"), tun.source());
    eq("0.760", service.lookup("Tunisia", "76169910", 2026, false).total());
    eq("1.440", service.lookup("Tunisia", "76161000", 2026, false).total());
    eq("1.440", service.lookup("Tunisia", "76169100", 2026, false).total());
    // other Tunisian goods still from the shared table
    Al2DefaultValue tun7606 = service.lookup("Tunisia", "76061199", 2026, false);
    assertFalse(tun7606.dvcCorrection());
    eq("1.440", tun7606.total());
    // T2k: Kuwait 7606 = 1,320, route (L) via override (p. 869)
    Al2DefaultValue kw = service.lookup("Kuwait", "76061199", 2026, false);
    eq("1.4520", kw.value());
    assertEquals("(L)", kw.route());
    assertTrue(kw.dvcCorrection());
    assertTrue(kw.warningCodes().contains("AL2_W_DV_DVC_CORRECTION"));
    assertEquals("(L)", service.lookup("Kuwait", "76109010", 2026, false).route());
    // T3f / Appendix B: Annex IV 7616 99 10 = 4,542, 7616 99 90 = 5,559 (p. 1889)
    eq("4.542", service.lookup(null, "76169910", 2026, true).total());
    eq("6.1149", service.lookup(null, "76169990", 2026, true).value());
    // no correction elsewhere
    Al2DefaultValue bih = service.lookup("Bosnia and Herzegovina", "76169990", 2026, false);
    assertFalse(bih.dvcCorrection());
    assertTrue(bih.warningCodes().isEmpty());
  }
}
