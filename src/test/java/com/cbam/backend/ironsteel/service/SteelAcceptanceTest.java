package com.cbam.backend.ironsteel.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cbam.backend.calculation_answer.persistence.entity.CalculationAnswer;
import com.cbam.backend.calculation_result.persistence.entity.CalculationResultItem;
import com.cbam.backend.ironsteel.SteelFixtures;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Acceptance tests T1-T8 of docs/steel-implementation-spec.md §8, run through
 * {@link SteelResultCalculator} on the real seed data. Tolerance for SEE: 0,000005.
 */
class SteelAcceptanceTest {

  private static final String SEE_TOL = "0.000005";
  private static SteelResultCalculator calculator;
  private static final ObjectMapper MAPPER = new ObjectMapper();

  @BeforeAll
  static void init() {
    calculator = SteelFixtures.calculator();
  }

  // ------------------------------------------------------------------ builder

  /** Collects answers of one calculation. */
  private static final class Calc {
    private final List<CalculationAnswer> answers = new ArrayList<>();
    private long id = 1;

    Calc(String from, String to, String importYear, String source) {
      add("CBAM_PRODUCT_CATEGORY", "Iron and Steel");
      add("CBAM_REPORTING_PERIOD_FROM", from);
      add("CBAM_REPORTING_PERIOD_TO", to);
      add("IS_IMPORT_YEAR", importYear);
      add("IS_DATA_SOURCE", source);
    }

    Calc add(String q, String value) {
      answers.add(SteelFixtures.answer(id++, q, value));
      return this;
    }

    Calc row(String q, Object... kv) {
      return add(q, json(map(kv)));
    }

    Calc product(String cn, String qty, String origin) {
      return row("CBAM_PRODUCT_ENTRY", "product_name", "p", "cn_code", cn, "quantity", qty,
          "country_of_origin", origin);
    }

    SteelResultCalculator.Outcome run() {
      return calculator.compute(answers);
    }

    SteelResultCalculator.Outcome runWithSettingsCountry(String country) {
      return calculator.compute(answers, country);
    }
  }

  @Test
  void installationCountryComesFromSettings() {
    // Settings installation in Serbia, product declared from BiH -> origin mismatch warning
    SteelResultCalculator.Outcome fromSettings = new Calc("2026-01-01", "2026-12-31", "2026",
        "ACTUAL_VALUES").add(SteelResultCalculator.Q_INST_REF, "7")
        .product("7208 51 20", "5", "Bosnia and Herzegovina")
        .row("IS_PROCESS_ENTRY", "process_id", "P1", "tip", "SINGLE", "kategorija",
            "IRON_STEEL_PRODUCTS", "metoda", "STANDARD", "proizvodi", outputs("7208 51 20", "5"))
        .runWithSettingsCountry("Serbia");
    assertTrue(hasCode(fromSettings, "IS_W_ORIGIN_MISMATCH"));
    assertTrue(!hasCode(fromSettings, "IS_W_INSTALLATION_MISSING"));

    // No installation selected and no legacy answer -> warning, calculation still runs
    SteelResultCalculator.Outcome missing = new Calc("2026-01-01", "2026-12-31", "2026",
        "ACTUAL_VALUES").product("7208 51 20", "5", "Serbia")
        .row("IS_PROCESS_ENTRY", "process_id", "P1", "tip", "SINGLE", "kategorija",
            "IRON_STEEL_PRODUCTS", "metoda", "STANDARD", "proizvodi", outputs("7208 51 20", "5"))
        .runWithSettingsCountry(null);
    assertTrue(hasCode(missing, "IS_W_INSTALLATION_MISSING"));

    // Default path never needs an installation
    assertTrue(!hasCode(defaultPath("2026", "7208 51 20", "10", "Serbia"),
        "IS_W_INSTALLATION_MISSING"));
  }

  static Map<String, Object> map(Object... kv) {
    Map<String, Object> m = new LinkedHashMap<>();
    for (int i = 0; i + 1 < kv.length; i += 2) {
      m.put((String) kv[i], kv[i + 1]);
    }
    return m;
  }

  static String json(Object o) {
    try {
      return MAPPER.writeValueAsString(o);
    } catch (Exception e) {
      throw new IllegalStateException(e);
    }
  }

  static Object outputs(String... cnQty) {
    List<Object> l = new ArrayList<>();
    for (int i = 0; i + 1 < cnQty.length; i += 2) {
      l.add(map("cn_code", cnQty[i], "kolicina", cnQty[i + 1]));
    }
    return l;
  }

  static Object[] mb(String pid, String dir, String qty, String ccPct, String bf) {
    return new Object[] {"process_id", pid, "smjer", dir, "kolicina", qty, "nacin_unosa", "CC",
        "cc_posto", ccPct, "bf_posto", bf};
  }

  static BigDecimal value(SteelResultCalculator.Outcome o, String code, String pass, int idx) {
    Optional<CalculationResultItem> i = o.items().stream()
        .filter(x -> code.equals(x.getOutputCode()) && pass.equals(x.getPassCode())
            && x.getEntryIndex() == idx)
        .findFirst();
    assertTrue(i.isPresent(), () -> "missing item " + code + " " + pass + " " + idx
        + " warnings=" + o.warnings());
    return i.get().getResultValue();
  }

  static void close(String expected, BigDecimal actual, String tol) {
    BigDecimal diff = new BigDecimal(expected).subtract(actual).abs();
    assertTrue(diff.compareTo(new BigDecimal(tol)) <= 0,
        () -> "expected " + expected + " +/- " + tol + " but was " + actual);
  }

  static boolean hasCode(SteelResultCalculator.Outcome o, String code) {
    return o.warnings().stream().anyMatch(w -> code.equals(w.get("code")));
  }

  static void noErrors(SteelResultCalculator.Outcome o) {
    assertFalse(o.hasErrors(), () -> "unexpected errors: " + o.warnings());
  }

  // --------------------------------------------------------------------- T1

  // G05d Example 1 (§4.1 p. 34-44), integrated BF/BOF bubble; formula values per spec T1.
  @Test
  void t1IntegratedBubble() {
    Calc c = new Calc("2027-01-01", "2027-12-31", "2027", "ACTUAL_VALUES")
        .add("IS_INSTALLATION_COUNTRY", "South Korea")
        .product("7302 10 10", "10000", "South Korea")
        .row("IS_PROCESS_ENTRY", "process_id", "P1", "naziv", "Integrated", "tip", "JOINT",
            "kategorija", "IRON_STEEL_PRODUCTS",
            "obuhvacene_kategorije", List.of("SINTERED_ORE", "PIG_IRON", "CRUDE_STEEL",
                "IRON_STEEL_PRODUCTS"),
            "ruta", List.of("SINTERING", "BLAST_FURNACE", "BOF", "FORMING"),
            "metoda", "MASS_BALANCE", "potvrda_bez_prodaje", true,
            "proizvodi", outputs("7208 51 20", "3500000", "7213 91 10", "800000",
                "7302 10 10", "500000"))
        .row("IS_MASS_BALANCE_ENTRY", mb("P1", "INPUT", "50000", "88.0", "0"))
        .row("IS_MASS_BALANCE_ENTRY", mb("P1", "INPUT", "5600000", "0.023", "0"))
        .row("IS_MASS_BALANCE_ENTRY", mb("P1", "INPUT", "2200000", "88.0", "0"))
        .row("IS_MASS_BALANCE_ENTRY", mb("P1", "INPUT", "70000", "68.4", "16"))
        .row("IS_MASS_BALANCE_ENTRY", mb("P1", "INPUT", "800000", "0.210", "0"))
        .row("IS_MASS_BALANCE_ENTRY", mb("P1", "INPUT", "200000", "0.180", "0"))
        .row("IS_MASS_BALANCE_ENTRY", mb("P1", "INPUT", "280000", "0.273", "0"))
        .row("IS_MASS_BALANCE_ENTRY", mb("P1", "INPUT", "170000", "75.0", "0"))
        .row("IS_MASS_BALANCE_ENTRY", mb("P1", "INPUT", "40000", "10.0", "0"))
        .row("IS_MASS_BALANCE_ENTRY", mb("P1", "OUTPUT", "4800000", "0.180", "0"))
        .row("IS_MASS_BALANCE_ENTRY", mb("P1", "OUTPUT", "1000000", "0.030", "0"))
        .row("IS_WASTE_GAS_ENTRY", "process_id", "P1", "smjer", "EXPORT",
            "plin", "BLAST_FURNACE_GAS", "jedinica", "TJ", "kolicina", "12800", "dokazi", true)
        .row("IS_ELECTRICITY_ENTRY", "process_id", "P1", "mwh", "180833.25",
            "izvor", "OWN_PRODUCTION", "ef", "0.576", "dokazi", true)
        .row("IS_ELECTRICITY_ENTRY", "process_id", "P1", "mwh", "60277.75", "izvor", "GRID",
            "drzava", "South Korea");
    SteelResultCalculator.Outcome o = c.run();
    noErrors(o);
    assertEquals(2027, o.reportYear());
    close("7866137.54", value(o, "IS_PROC_DIREM_STAR", "P1", 0), "0.01");
    close("478959.36", value(o, "IS_PROC_WG_EXP", "P1", 0), "0.01");
    close("7387178.18", value(o, "IS_PROC_ATTR_DIR", "P1", 0), "0.01");
    close("132791.88", value(o, "IS_PROC_ATTR_INDIR", "P1", 0), "0.01");
    close("4800000", value(o, "IS_PROC_AL", "P1", 0), "0");
    close("1.53900", value(o, "IS_RESULT_SEE_DIR", "PRODUCT", 0), SEE_TOL);
    close("0.02766", value(o, "IS_RESULT_SEE_INDIR", "PRODUCT", 0), SEE_TOL);
    close("1.56666", value(o, "IS_RESULT_SEE_TOTAL", "PRODUCT", 0), SEE_TOL);
    close("15666.6", value(o, "IS_RESULT_EMBEDDED_TOTAL", "PRODUCT", 0), "0.05");
    close("15666.6", o.totalEmissions(), "0.05");
    assertTrue(hasCode(o, "IS_W_BIOMASS_UNVERIFIED"));
  }

  // --------------------------------------------------------------------- T2

  // G05d Example 2 (§4.2 p. 44-50): FeCr US 2027 asserted 2,820 (guidance prints 2,280),
  // product SEE 1,80314 (guidance prints 1,783).
  @Test
  void t2EafAndProducts() {
    Calc c = new Calc("2027-01-01", "2027-12-31", "2027", "ACTUAL_VALUES")
        .add("IS_INSTALLATION_COUNTRY", "United States")
        .product("7304 11 00", "100", "United States")
        .product("7218 91 10", "100", "United States")
        .row("IS_PROCESS_ENTRY", "process_id", "P1", "naziv", "EAF", "tip", "SINGLE",
            "kategorija", "CRUDE_STEEL", "ruta", List.of("EAF"), "metoda", "MASS_BALANCE",
            "proizvodi", outputs("7218 91 10", "2234000"))
        .row("IS_MASS_BALANCE_ENTRY", mb("P1", "INPUT", "1345000", "0.08", "0"))
        .row("IS_MASS_BALANCE_ENTRY", "process_id", "P1", "smjer", "INPUT",
            "kolicina", "14427.875", "nacin_unosa", "EF_TJ", "ef_tj", "56.1", "ncv", "48")
        .row("IS_MASS_BALANCE_ENTRY", mb("P1", "INPUT", "4468", "81.9", "0"))
        .row("IS_MASS_BALANCE_ENTRY", "process_id", "P1", "smjer", "INPUT",
            "kolicina", "89360", "nacin_unosa", "EF_T", "ef_t", "0.45")
        .row("IS_MASS_BALANCE_ENTRY", mb("P1", "INPUT", "80540", "0.15", "0"))
        .row("IS_MASS_BALANCE_ENTRY", mb("P1", "INPUT", "346773", "1.5", "0"))
        .row("IS_MASS_BALANCE_ENTRY", mb("P1", "INPUT", "331213", "5.2", "0"))
        .row("IS_MASS_BALANCE_ENTRY", mb("P1", "INPUT", "60595", "2.8", "0"))
        .row("IS_MASS_BALANCE_ENTRY", mb("P1", "OUTPUT", "2140000", "0.180", "0"))
        .row("IS_MASS_BALANCE_ENTRY", mb("P1", "OUTPUT", "107232", "0.030", "0"))
        .row("IS_PRECURSOR_ENTRY", precursor("P1", "7218 91 10", "80540", "United States"))
        .row("IS_PRECURSOR_ENTRY", precursor("P1", "7202 60 00", "346773", "United States"))
        .row("IS_PRECURSOR_ENTRY", precursor("P1", "7202 41 10", "331213", "United States"))
        .row("IS_PRECURSOR_ENTRY", precursor("P1", "7202 11 20", "60595", "United States"))
        .row("IS_PROCESS_ENTRY", "process_id", "P2", "naziv", "Rolling", "tip", "SINGLE",
            "kategorija", "IRON_STEEL_PRODUCTS", "ruta", List.of("FORMING"),
            "metoda", "STANDARD",
            "proizvodi", outputs("7221 00 10", "456000", "7219 33 10", "221000",
                "7304 11 00", "456000"))
        .row("IS_FUEL_ENTRY", "process_id", "P2", "gorivo", "NATURAL_GAS", "jedinica", "TJ",
            "kolicina", "7170.15", "ef", "56.1", "of", "1", "bf_posto", "0")
        .row("IS_PRECURSOR_ENTRY", "process_id", "P2", "cn_code", "7218 91 10",
            "izvor", "INTERNAL_PROCESS", "izvorni_process_id", "P1", "kolicina", "1227000");
    SteelResultCalculator.Outcome o = c.run();
    noErrors(o);
    close("171005.10", value(o, "IS_PROC_DIREM_STAR", "P1", 0), "0.01");
    close("2816237.93", value(o, "IS_PROC_PREC_EE_DIR", "P1", 0), "0.01");
    close("1.33717", value(o, "IS_PROC_SEE_TOTAL", "P1", 0), SEE_TOL);
    close("402245.42", value(o, "IS_PROC_DIREM_STAR", "P2", 1), "0.01");
    close("1.80314", value(o, "IS_PROC_SEE_TOTAL", "P2", 1), SEE_TOL);
    close("1.80314", value(o, "IS_RESULT_SEE_TOTAL", "PRODUCT", 0), SEE_TOL);
    close("0", value(o, "IS_RESULT_SEE_INDIR", "PRODUCT", 0), "0");
    close("180.314", value(o, "IS_RESULT_EMBEDDED_TOTAL", "PRODUCT", 0), "0.001");
    close("133.717", value(o, "IS_RESULT_EMBEDDED_TOTAL", "PRODUCT", 1), "0.001");
    // FeCr 7202 41 United States, 2027 column = 2,820 (2621 p. 2086)
    String snap = o.items().stream().filter(i -> "IS_PROC_SEE_TOTAL".equals(i.getOutputCode())
        && "P1".equals(i.getPassCode())).findFirst().orElseThrow().getInputSnapshot();
    assertTrue(snap.contains("\"value\":2.820") || snap.contains("\"value\":2.82"), snap);
  }

  static Object[] precursor(String pid, String cn, String qty, String country) {
    return new Object[] {"process_id", pid, "cn_code", cn, "izvor", "PURCHASED",
        "kolicina", qty, "drzava", country, "drzava_nepoznata", false, "podaci", "DEFAULT"};
  }

  // --------------------------------------------------------------------- T3

  @Test
  void t3ScrewsAndNuts() {
    Calc c = new Calc("2027-01-01", "2027-12-31", "2027", "ACTUAL_VALUES")
        .add("IS_INSTALLATION_COUNTRY", "Bosnia and Herzegovina")
        .product("7318 15 58", "1000", "Bosnia and Herzegovina")
        .product("7318 15 52", "1000", "Bosnia and Herzegovina")
        .row("IS_PROCESS_ENTRY", "process_id", "P1", "tip", "SINGLE",
            "kategorija", "IRON_STEEL_PRODUCTS", "metoda", "STANDARD",
            "proizvodi", outputs("7318 15 58", "17000"))
        .row("IS_FUEL_ENTRY", "process_id", "P1", "gorivo", "NATURAL_GAS", "jedinica", "TJ",
            "kolicina", "59.5", "ef", "56.1")
        .row("IS_PRECURSOR_ENTRY", "process_id", "P1", "cn_code", "7213 91 10",
            "izvor", "PURCHASED", "kolicina", "20000", "drzava", "South Korea",
            "podaci", "ACTUAL", "see_direktne", "1.539", "see_indirektne", "0.028",
            "verifikovano", true)
        .row("IS_PROCESS_ENTRY", "process_id", "P2", "tip", "SINGLE",
            "kategorija", "IRON_STEEL_PRODUCTS", "metoda", "STANDARD",
            "proizvodi", outputs("7318 15 52", "8200"))
        .row("IS_FUEL_ENTRY", "process_id", "P2", "gorivo", "NATURAL_GAS", "jedinica", "TJ",
            "kolicina", "28.7", "ef", "56.1")
        .row("IS_PRECURSOR_ENTRY", "process_id", "P2", "cn_code", "7221 00 10",
            "izvor", "PURCHASED", "kolicina", "10000", "drzava", "United States",
            "podaci", "ACTUAL", "see_direktne", "1.783", "see_indirektne", "0",
            "verifikovano", true);
    SteelResultCalculator.Outcome o = c.run();
    noErrors(o);
    close("2.03988", value(o, "IS_RESULT_SEE_TOTAL", "PRODUCT", 0), SEE_TOL);
    close("2.00694", value(o, "IS_RESULT_SEE_DIR", "PRODUCT", 0), SEE_TOL);
    close("0.03294", value(o, "IS_RESULT_SEE_INDIR", "PRODUCT", 0), SEE_TOL);
    close("2.37074", value(o, "IS_RESULT_SEE_TOTAL", "PRODUCT", 1), SEE_TOL);
  }

  // --------------------------------------------------------------------- T4

  private static SteelResultCalculator.Outcome defaultPath(String year, String cn, String qty,
      String origin) {
    return new Calc(year + "-01-01", year + "-12-31", year, "DEFAULT_VALUES")
        .product(cn, qty, origin).run();
  }

  @Test
  void t4DefaultsBosnia() {
    String bih = "Bosnia and Herzegovina";
    SteelResultCalculator.Outcome a = defaultPath("2026", "7208 51 20", "100", bih);
    noErrors(a);
    assertEquals(2026, a.reportYear());
    close("2.519", value(a, "IS_RESULT_SEE_TOTAL", "PRODUCT", 0), "0");
    close("251.9", a.totalEmissions(), "0.0000001");
    close("100", value(a, "IS_RESULT_DEFAULT_SHARE", "PRODUCT", 0), "0");
    close("274.8", defaultPath("2027", "7208 51 20", "100", bih).totalEmissions(), "1e-9");
    close("297.7", defaultPath("2028", "7208 51 20", "100", bih).totalEmissions(), "1e-9");
    close("297.7", defaultPath("2031", "7208 51 20", "100", bih).totalEmissions(), "1e-9");
    close("118.8", defaultPath("2026", "7201 10 11", "50", bih).totalEmissions(), "1e-9");
    SteelResultCalculator.Outcome d = defaultPath("2026", "2601 12 00", "1000", bih);
    close("209", d.totalEmissions(), "1e-9");
    close("0.099", value(d, "IS_RESULT_SEE_INDIR", "PRODUCT", 0), "1e-9");
    close("0.110", value(d, "IS_RESULT_SEE_DIR", "PRODUCT", 0), "1e-9");
    close("25.19", defaultPath("2026", "7206 10 00", "10", bih).totalEmissions(), "1e-9");
    close("30.91", defaultPath("2026", "7318 15 58", "10", bih).totalEmissions(), "1e-9");
    SteelResultCalculator.Outcome g = defaultPath("2026", "7202 11 20", "10", bih);
    close("18.59", g.totalEmissions(), "1e-9");
    assertTrue(hasCode(g, "IS_W_DV_FALLBACK_OTHER"));
  }

  // --------------------------------------------------------------------- T5

  @Test
  void t5FallbackAndWesternBalkans() {
    for (String c : List.of("Albania", "Kosovo", "Montenegro")) {
      SteelResultCalculator.Outcome o = defaultPath("2026", "7208 51 20", "1", c);
      close("4.454", o.totalEmissions(), "1e-9");
      assertTrue(hasCode(o, "IS_W_DV_FALLBACK_OTHER"), c);
    }
    SteelResultCalculator.Outcome d = defaultPath("2026", "7202 41 10", "1", "Montenegro");
    close("2.585", d.totalEmissions(), "1e-9");
    assertFalse(hasCode(d, "IS_W_DV_FALLBACK_OTHER"));
    close("2.651", defaultPath("2026", "7208 51 20", "1", "Serbia").totalEmissions(), "1e-9");
    // alias Turkey -> Türkiye (2621 Annex I, Türkiye p. 1906: 7201 2026 = 2,035)
    SteelResultCalculator.Outcome f = defaultPath("2026", "7201 10 11", "1", "Turkey");
    close("2.035", f.totalEmissions(), "1e-9");
    assertFalse(hasCode(f, "IS_W_DV_FALLBACK_OTHER"));
    // Other countries 7214 99, 2028 = 5,195 (PDF p. 2314; XLSX shows 5,0)
    close("5.195", defaultPath("2028", "7214 99 10", "1", "Atlantis").totalEmissions(), "1e-9");
    // all 48 iron & steel countries seeded: US 7218 91 2027 = 3,864 (p. 2098), not fallback
    SteelResultCalculator.Outcome us = defaultPath("2027", "7218 91 10", "1", "United States");
    close("3.864", us.totalEmissions(), "1e-9");
    assertFalse(hasCode(us, "IS_W_DV_FALLBACK_OTHER"));
  }

  // --------------------------------------------------------------------- T6

  private static SteelResultCalculator.Outcome t6(String year, Object... precursorKv) {
    Object[] base = {"process_id", "P1", "cn_code", "7207 11 14", "izvor", "PURCHASED",
        "kolicina", "1100"};
    Object[] all = new Object[base.length + precursorKv.length];
    System.arraycopy(base, 0, all, 0, base.length);
    System.arraycopy(precursorKv, 0, all, base.length, precursorKv.length);
    return new Calc(year + "-01-01", year + "-12-31", year, "ACTUAL_VALUES")
        .add("IS_INSTALLATION_COUNTRY", "Bosnia and Herzegovina")
        .product("7213 91 10", "1000", "Bosnia and Herzegovina")
        .row("IS_PROCESS_ENTRY", "process_id", "P1", "tip", "SINGLE",
            "kategorija", "IRON_STEEL_PRODUCTS", "metoda", "STANDARD",
            "proizvodi", outputs("7213 91 10", "1000"))
        .row("IS_PRECURSOR_ENTRY", all)
        .run();
  }

  @Test
  void t6PrecursorOrigins() {
    close("0", value(t6("2026", "drzava", "Austria", "podaci", "DEFAULT"),
        "IS_RESULT_SEE_TOTAL", "PRODUCT", 0), "0");
    close("0", value(t6("2026", "drzava", "Norway", "podaci", "DEFAULT"),
        "IS_RESULT_SEE_TOTAL", "PRODUCT", 0), "0");
    close("0", value(t6("2026", "drzava", "Ceuta", "podaci", "DEFAULT"),
        "IS_RESULT_SEE_TOTAL", "PRODUCT", 0), "0");
    SteelResultCalculator.Outcome unknown = t6("2026", "drzava_nepoznata", true,
        "podaci", "DEFAULT");
    close("9.9583", value(unknown, "IS_RESULT_SEE_TOTAL", "PRODUCT", 0), SEE_TOL);
    close("100", value(unknown, "IS_RESULT_DEFAULT_SHARE", "PRODUCT", 0), "1e-12");
    close("3.0888", value(t6("2027", "drzava", "Bosnia and Herzegovina", "podaci", "DEFAULT"),
        "IS_RESULT_SEE_TOTAL", "PRODUCT", 0), SEE_TOL);
    SteelResultCalculator.Outcome unverified = t6("2027", "drzava", "Bosnia and Herzegovina",
        "podaci", "ACTUAL", "see_direktne", "0.5", "verifikovano", false);
    close("3.0888", value(unverified, "IS_RESULT_SEE_TOTAL", "PRODUCT", 0), SEE_TOL);
    assertTrue(hasCode(unverified, "IS_W_PRECURSOR_UNVERIFIED"));
    // production year 2025 -> never before 2026: BiH 7207 11 14 2026 = 2,574 -> 1,1 x 2,574
    close("2.8314", value(t6("2026", "drzava", "Bosnia and Herzegovina", "podaci", "DEFAULT",
        "godina_proizvodnje", "2025"), "IS_RESULT_SEE_TOTAL", "PRODUCT", 0), SEE_TOL);
  }

  // --------------------------------------------------------------------- T7

  @Test
  void t7SinterIndirectCarryOver() {
    Calc c = new Calc("2026-01-01", "2026-12-31", "2026", "ACTUAL_VALUES")
        .add("IS_INSTALLATION_COUNTRY", "Bosnia and Herzegovina")
        .product("7201 10 11", "100", "Bosnia and Herzegovina")
        .product("2601 12 00", "10", "Bosnia and Herzegovina")
        .row("IS_PROCESS_ENTRY", "process_id", "P1", "tip", "SINGLE",
            "kategorija", "SINTERED_ORE", "ruta", List.of("SINTERING"), "metoda", "STANDARD",
            "proizvodi", outputs("2601 12 00", "1000000"))
        .row("IS_FUEL_ENTRY", "process_id", "P1", "gorivo", "COKE_OVEN_COKE", "jedinica", "t",
            "kolicina", "50000", "ncv", "28.2", "ef", "107.0")
        .row("IS_PROCESS_MATERIAL_ENTRY", "process_id", "P1", "materijal", "CaCO3",
            "metoda_karbonata", "A", "kolicina", "100000", "udio_posto", "100", "ef", "0.440")
        .row("IS_ELECTRICITY_ENTRY", "process_id", "P1", "mwh", "30000", "izvor", "GRID",
            "drzava", "Bosnia and Herzegovina")
        .row("IS_PROCESS_ENTRY", "process_id", "P2", "tip", "SINGLE",
            "kategorija", "PIG_IRON", "ruta", List.of("BLAST_FURNACE"), "metoda", "MASS_BALANCE",
            "proizvodi", outputs("7201 10 11", "700000"))
        .row("IS_MASS_BALANCE_ENTRY", mb("P2", "INPUT", "400000", "88", "0"))
        .row("IS_MASS_BALANCE_ENTRY", mb("P2", "OUTPUT", "700000", "4.09", "0"))
        .row("IS_PRECURSOR_ENTRY", "process_id", "P2", "cn_code", "2601 12 00",
            "izvor", "INTERNAL_PROCESS", "izvorni_process_id", "P1", "kolicina", "1000000");
    SteelResultCalculator.Outcome o = c.run();
    noErrors(o);
    close("0.19487", value(o, "IS_PROC_SEE_DIR", "P1", 0), SEE_TOL);
    close("0.02202", value(o, "IS_PROC_SEE_INDIR", "P1", 0), SEE_TOL);
    close("1184827.68", value(o, "IS_PROC_ATTR_DIR", "P2", 1), "0.01");
    close("1.97100", value(o, "IS_RESULT_SEE_DIR", "PRODUCT", 0), SEE_TOL);
    close("0.03146", value(o, "IS_RESULT_SEE_INDIR", "PRODUCT", 0), SEE_TOL);
    close("0.02202", value(o, "IS_RESULT_SEE_INDIR", "PRODUCT", 1), SEE_TOL);
  }

  // --------------------------------------------------------------------- T8

  @Test
  void t8Validation() {
    assertEquals("IS_E_CN_EXCLUDED", SteelCnService.validate("7204 10 00", true,
        SteelFixtures.cnService().mappingRows()).errorCode());
    assertEquals("IS_E_CN_EXCLUDED", SteelCnService.validate("7202 21 00", true,
        SteelFixtures.cnService().mappingRows()).errorCode());
    assertEquals("IS_E_CN_NOT_CBAM_STEEL", SteelCnService.validate("7312 10", false,
        SteelFixtures.cnService().mappingRows()).errorCode());
    // Since 2026-11-18: 4–8 digits allowed; fewer than 4 is still a format error.
    assertTrue(SteelCnService.validate("7208", true, SteelFixtures.cnService().mappingRows()).ok());
    assertEquals("IS_E_CN_FORMAT", SteelCnService.validate("720", true,
        SteelFixtures.cnService().mappingRows()).errorCode());
    assertTrue(hasCode(defaultPath("2026", "7204 10 00", "1", "Serbia"), "IS_E_CN_EXCLUDED"));

    SteelResultCalculator.Outcome period = new Calc("2025-01-01", "2025-12-31", "2026",
        "DEFAULT_VALUES").product("7208 51 20", "1", "Serbia").run();
    assertTrue(hasCode(period, "IS_E_PERIOD"));
    assertTrue(period.items().isEmpty());
    assertTrue(hasCode(new Calc("2026-06-01", "2027-05-31", "2026", "DEFAULT_VALUES")
        .product("7208 51 20", "1", "Serbia").run(), "IS_E_PERIOD"));

    // (e) mass balance with net negative carbon -> AttrEm 0 + warnings
    SteelResultCalculator.Outcome neg = new Calc("2026-01-01", "2026-12-31", "2026",
        "ACTUAL_VALUES").add("IS_INSTALLATION_COUNTRY", "Serbia")
        .product("7206 10 00", "1", "Serbia")
        .row("IS_PROCESS_ENTRY", "process_id", "P1", "tip", "SINGLE", "kategorija",
            "CRUDE_STEEL", "metoda", "MASS_BALANCE", "proizvodi", outputs("7206 10 00", "100"))
        .row("IS_MASS_BALANCE_ENTRY", mb("P1", "OUTPUT", "100", "1", "0")).run();
    assertTrue(hasCode(neg, "IS_W_ATTR_NEGATIVE"));
    assertTrue(hasCode(neg, "IS_W_MB_NEGATIVE"));
    close("0", value(neg, "IS_PROC_ATTR_DIR", "P1", 0), "0");

    // (f) same CN in two processes
    SteelResultCalculator.Outcome multi = new Calc("2026-01-01", "2026-12-31", "2026",
        "ACTUAL_VALUES").product("7208 51 20", "1", "Serbia")
        .row("IS_PROCESS_ENTRY", "process_id", "P1", "tip", "SINGLE", "kategorija",
            "IRON_STEEL_PRODUCTS", "metoda", "STANDARD", "proizvodi", outputs("7208 51 20", "5"))
        .row("IS_PROCESS_ENTRY", "process_id", "P2", "tip", "SINGLE", "kategorija",
            "IRON_STEEL_PRODUCTS", "metoda", "STANDARD", "proizvodi", outputs("7208 51 20", "5"))
        .run();
    assertTrue(hasCode(multi, "IS_E_CN_MULTI_PROCESS"));

    // (g) P1 -> P2 -> P1
    SteelResultCalculator.Outcome cycle = new Calc("2026-01-01", "2026-12-31", "2026",
        "ACTUAL_VALUES").product("7208 51 20", "1", "Serbia")
        .row("IS_PROCESS_ENTRY", "process_id", "P1", "tip", "SINGLE", "kategorija",
            "IRON_STEEL_PRODUCTS", "metoda", "STANDARD", "proizvodi", outputs("7208 51 20", "5"))
        .row("IS_PROCESS_ENTRY", "process_id", "P2", "tip", "SINGLE", "kategorija",
            "IRON_STEEL_PRODUCTS", "metoda", "STANDARD", "proizvodi", outputs("7209 15 00", "5"))
        .row("IS_PRECURSOR_ENTRY", "process_id", "P1", "izvor", "INTERNAL_PROCESS",
            "izvorni_process_id", "P2", "kolicina", "5")
        .row("IS_PRECURSOR_ENTRY", "process_id", "P2", "izvor", "INTERNAL_PROCESS",
            "izvorni_process_id", "P1", "kolicina", "5")
        .run();
    assertTrue(hasCode(cycle, "IS_E_PRECURSOR_CYCLE"));
    assertTrue(cycle.items().stream().noneMatch(i -> "PRODUCT".equals(i.getPassCode())));

    // EU / exempt origin of a final good -> 0 with warning
    SteelResultCalculator.Outcome eu = defaultPath("2026", "7208 51 20", "10", "Austria");
    close("0", eu.totalEmissions(), "0");
    assertTrue(hasCode(eu, "IS_W_ORIGIN_EU"));
    assertTrue(hasCode(defaultPath("2026", "7208 51 20", "10", "Switzerland"),
        "IS_W_ORIGIN_EXEMPT"));
    // (h) aluminium regression: see AluminiumGoldenResultTest
  }

  // ------------------------------------------------- short CN codes (user decision 2026-11-18)

  @Test
  void shortCodesAcceptedWhenOneDefaultValue() {
    String bih = "Bosnia and Herzegovina";
    // 7208: one Annex I row for the whole heading -> same result as an 8-digit code of it.
    SteelResultCalculator.Outcome h = defaultPath("2026", "7208", "100", bih);
    noErrors(h);
    close("251.9", h.totalEmissions(), "0.0000001");
    // 7217: rows 7217 10 … 7217 90 all carry the same values -> 4 digits are enough.
    SteelResultCalculator.Outcome w4 = defaultPath("2026", "7217", "10", bih);
    noErrors(w4);
    close(defaultPath("2026", "7217 10 10", "10", bih).totalEmissions().toPlainString(),
        w4.totalEmissions(), "1e-9");
    // 7318 15: six digits pick one row -> same as 7318 15 58 (t4).
    close("30.91", defaultPath("2026", "7318 15", "10", bih).totalEmissions(), "1e-9");
  }

  @Test
  void shortCodeRejectedWhenDefaultValuesDiffer() {
    // 7318: 15 rows below the heading with different values (2025/2621 Annex I).
    SteelResultCalculator.Outcome o = defaultPath("2026", "7318", "10", "Bosnia and Herzegovina");
    assertTrue(hasCode(o, "IS_E_CN_TOO_SHORT"));
    assertFalse(hasCode(o, "IS_E_DV_NOT_FOUND"));
    var dv = SteelFixtures.defaultValueService();
    assertTrue(dv.isTooShort("7318", SteelCnService.SECTOR));
    assertFalse(dv.isTooShort("7318 15", SteelCnService.SECTOR));
    assertFalse(dv.isTooShort("7208", SteelCnService.SECTOR));
    assertFalse(dv.isTooShort("7208 51 20", SteelCnService.SECTOR));
    // the lookup itself never falls back to 'Other countries' to hide an imprecise code
    assertTrue(dv.getDefault("7318", "Bosnia and Herzegovina", 2026).isEmpty());
  }

  @Test
  void subCodesListedBelowHeading() {
    var subs = SteelFixtures.defaultValueService().subCodes("7318", SteelCnService.SECTOR);
    assertTrue(subs.stream().anyMatch(s -> s.cnDigits().equals("731815")));
    assertTrue(subs.stream().allMatch(s -> s.cnDigits().startsWith("7318") && s.cnDigits().length() > 4));
    assertTrue(SteelFixtures.defaultValueService().subCodes("7208", SteelCnService.SECTOR).isEmpty());
  }
}
