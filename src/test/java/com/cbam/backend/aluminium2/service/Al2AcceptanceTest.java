package com.cbam.backend.aluminium2.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cbam.backend.aluminium2.Al2Fixtures;
import com.cbam.backend.calculation_answer.persistence.entity.CalculationAnswer;
import com.cbam.backend.calculation_result.persistence.entity.CalculationResultItem;
import com.cbam.backend.ironsteel.SteelFixtures;
import com.fasterxml.jackson.databind.JsonNode;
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
 * Acceptance tests T1-T11 of docs/aluminium2-implementation-spec.md Appendix A, run through
 * {@link Al2ResultCalculator} on the real seed data. Tolerances: SEE 0,000005; emissions 0,01 t.
 * Expected values are the formula values of Appendix A (guidance rounding: OQ-AL2-8).
 */
class Al2AcceptanceTest {

  private static final String SEE_TOL = "0.000005";
  private static final String EM_TOL = "0.01";
  private static final ObjectMapper MAPPER = new ObjectMapper();
  private static Al2ResultCalculator calculator;

  @BeforeAll
  static void init() {
    calculator = Al2Fixtures.calculator();
  }

  // ------------------------------------------------------------------ builder

  private static final class Calc {
    private final List<CalculationAnswer> answers = new ArrayList<>();
    private long id = 1;
    private String installationCountry;

    Calc(String from, String importYear, String source) {
      add("CBAM_PRODUCT_CATEGORY", "Aluminium II");
      add("CBAM_REPORTING_PERIOD_FROM", from);
      add("CBAM_REPORTING_PERIOD_TO", from.substring(0, 4) + "-12-31");
      add("AL2_IMPORT_YEAR", importYear);
      add("AL2_DATA_SOURCE", source);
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

    Calc installation(String country) {
      this.installationCountry = country;
      return add("AL2_INSTALLATION_REF", "7");
    }

    Calc process(String pid, String tip, String kategorija, List<String> routes,
        List<String> covered, boolean confirmed, Object... outputs) {
      return row("AL2_PROCESS_ENTRY", "row_id", "r-" + pid, "process_id", pid, "naziv", pid,
          "tip", tip, "kategorija", kategorija, "rute", routes, "obuhvacene_kategorije", covered,
          "potvrda_bez_prodaje", confirmed, "proizvodi", List.of(outputs));
    }

    Calc single(String pid, String kategorija, List<String> routes, Object... outputs) {
      return process(pid, "SINGLE", kategorija, routes, List.of(), false, outputs);
    }

    Calc gas(String pid, String tonnes) {
      return row("AL2_FUEL_ENTRY", "process_id", pid, "gorivo", "NATURAL_GAS", "jedinica", "t",
          "kolicina", tonnes, "ncv", "", "ef", "", "of", "1", "bf_posto", "0");
    }

    Calc anode(String pid, String input, String stubs, String cc) {
      return row("AL2_ANODE_ENTRY", "process_id", pid, "vrsta", "PREBAKED_ANODE",
          "ulaz_t", input, "ostaci_t", stubs, "cc_posto", cc, "ef", "", "cf", "1");
    }

    Calc flue(String pid, String vrsta, String mat, String qty, String share) {
      return row("AL2_FLUE_GAS_ENTRY", "process_id", pid, "vrsta", vrsta, "materijal", mat,
          "kolicina", qty, "udio_posto", share, "ef", "", "cf", "1");
    }

    Calc pfc(String pid, Object... kv) {
      return row("AL2_PFC_ENTRY", prepend(pid, kv));
    }

    Calc heatExport(String pid, String tj) {
      return row("AL2_HEAT_ENTRY", "process_id", pid, "smjer", "EXPORT", "kolicina_tj", tj,
          "metoda_ef", "FUEL_MIX", "ef_mix", "56.1", "eta", "0.9",
          "sadrzi_otpadni_plin", false);
    }

    Calc precursor(String pid, Object... kv) {
      return row("AL2_PRECURSOR_ENTRY", prepend(pid, kv));
    }

    Calc reporting(String pid, String scrap, String pre, String other) {
      return row("AL2_REPORTING_PARAM_ENTRY", "process_id", pid, "otpad_t", scrap,
          "pre_consumer_otpad_posto", pre, "ostali_elementi_posto", other);
    }

    Al2ResultCalculator.Outcome run() {
      return calculator.compute(answers, installationCountry);
    }
  }

  static Object[] prepend(String pid, Object... kv) {
    Object[] all = new Object[kv.length + 2];
    all[0] = "process_id";
    all[1] = pid;
    System.arraycopy(kv, 0, all, 2, kv.length);
    return all;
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

  static Map<String, Object> out(String cn, String qty) {
    return map("cn_code", cn, "kolicina", qty);
  }

  static final List<String> PRIMARY = List.of("PRIMARY_SMELTING");
  static final List<String> SECONDARY = List.of("SECONDARY_MELTING");
  static final List<String> NONE = List.of();

  static BigDecimal value(Al2ResultCalculator.Outcome o, String code, String pass, int idx) {
    return find(o, code, pass, idx).map(CalculationResultItem::getResultValue)
        .orElseThrow(() -> new AssertionError(code + " " + pass + " " + idx + " missing; "
            + o.warnings()));
  }

  static Optional<CalculationResultItem> find(Al2ResultCalculator.Outcome o, String code,
      String pass, int idx) {
    return o.items().stream().filter(i -> code.equals(i.getOutputCode())
        && pass.equals(i.getPassCode()) && (idx < 0 || i.getEntryIndex() == idx)).findFirst();
  }

  static BigDecimal product(Al2ResultCalculator.Outcome o, String code, int idx) {
    return value(o, code, "PRODUCT", idx);
  }

  static void near(String expected, BigDecimal actual, String tol) {
    assertTrue(new BigDecimal(expected).subtract(actual).abs().compareTo(new BigDecimal(tol)) <= 0,
        () -> "expected " + expected + " +/- " + tol + " but was " + actual);
  }

  static boolean hasCode(Al2ResultCalculator.Outcome o, String code) {
    return o.warnings().stream().anyMatch(w -> code.equals(w.get("code")));
  }

  static List<String> codes(Al2ResultCalculator.Outcome o) {
    return o.warnings().stream().map(w -> (String) w.get("code")).toList();
  }

  static JsonNode snapshot(Al2ResultCalculator.Outcome o, String code, int idx) {
    try {
      return MAPPER.readTree(find(o, code, "PRODUCT", idx).orElseThrow().getInputSnapshot());
    } catch (Exception e) {
      throw new IllegalStateException(e);
    }
  }

  // ------------------------------------------------------------------------ T1

  /** PFC row of the template (B_EmInst row 98): installation-specific factors. */
  static Object[] templatePfc(String efficiency) {
    return new Object[] {"metoda", "SLOPE", "tehnologija", "CWPB",
        "proizvodnja_primarnog_t", "200000", "frekvencija", "0.60393585216050749",
        "trajanje", "0.25", "aem", "", "izvor_faktora", "INSTALLATION_SPECIFIC",
        "sef_cf4", "0.102", "f_c2f6", "0.12", "efikasnost_sakupljanja_posto", efficiency};
  }

  /** G05e §4 (p. 26-28) with template PFC inputs; P1 smelter + cast house, P2 rolling. */
  static Calc t1(String efficiency) {
    return new Calc("2026-01-01", "2026", "ACTUAL_VALUES").installation("United States")
        .product("7606 11 99", "100", "United States")
        .single("P1", "UNWROUGHT_ALUMINIUM", PRIMARY, out("7601 10 10", "120000"),
            out("7601 10 90", "80000"))
        .gas("P1", "12219")
        .anode("P1", "47000", "", "100")
        .anode("P1", "22000", "", "100")
        .pfc("P1", templatePfc(efficiency))
        .single("P2", "ALUMINIUM_PRODUCTS", NONE, out("7605 19 00", "45000"),
            out("7606 11 99", "60000"), out("7607 11 19", "8000"))
        .gas("P2", "1962")
        .precursor("P2", "cn_code", "7601 10 10", "izvor", "INTERNAL_PROCESS",
            "izvorni_process_id", "P1", "kolicina", "120000", "ruta_prekursora", "PRIMARY");
  }

  @Test
  void t1_g05eSection4_twoSingleProcesses() {
    Al2ResultCalculator.Outcome o = t1("97").run();
    assertFalse(o.hasErrors(), () -> o.warnings().toString());
    near("32903.3232", value(o, "AL2_PROC_EM_COMB", "P1", 0), "0.00001");
    near("252816", value(o, "AL2_PROC_EM_ANODE", "P1", 0), "0.00001");
    near("3.080072846", value(o, "AL2_PROC_PFC_CF4", "P1", 0), "0.000000001");
    near("0.369608742", value(o, "AL2_PROC_PFC_C2F6", "P1", 0), "0.000000001");
    near("25282.0000", value(o, "AL2_PROC_EM_PFC", "P1", 0), "0.0001");
    near("311001.3232", value(o, "AL2_PROC_DIREM_STAR", "P1", 0), "0.0001");
    near("311001.3232", value(o, "AL2_PROC_ATTR_DIR", "P1", 0), "0.0001");
    near("200000", value(o, "AL2_PROC_AL", "P1", 0), "0");
    near("1.55501", value(o, "AL2_PROC_SEE_DIR", "P1", 0), SEE_TOL);
    near("5283.2736", value(o, "AL2_PROC_EM_COMB", "P2", 1), "0.00001");
    near("113000", value(o, "AL2_PROC_AL", "P2", 1), "0");
    near("186600.7939", value(o, "AL2_PROC_PREC_EE_DIR", "P2", 1), "0.0001");
    near("1.69809", value(o, "AL2_PROC_SEE_DIR", "P2", 1), SEE_TOL);
    near("1.69809", product(o, "AL2_RESULT_SEE_DIR", 0), SEE_TOL);
    near("169.81", product(o, "AL2_RESULT_EMBEDDED_DIR", 0), EM_TOL);
    near("169.81", o.totalEmissions(), EM_TOL);
    assertEquals(0, BigDecimal.ZERO.compareTo(product(o, "AL2_RESULT_DEFAULT_SHARE", 0)));
    assertEquals(2026, o.reportYear());
    // only expected warning: PrAl 200 000 = AL 200 000 is not greater -> no warning at all
    assertTrue(o.warnings().isEmpty(), () -> o.warnings().toString());
    JsonNode s = snapshot(o, "AL2_RESULT_SEE_DIR", 0);
    assertEquals("ACTUAL", s.get("data_source").asText());
    assertFalse(s.get("indirect_applicable").asBoolean());
    assertEquals("P2", s.get("process_id").asText());
    near("1.061947", new BigDecimal(s.get("precursors").get(0).get("m_i").asText()), "0.000001");
    assertEquals("PRIMARY", s.get("precursors").get(0).get("ruta_prekursora").asText());
    // units, no indirect items
    assertEquals("t CO2e/t", find(o, "AL2_PROC_SEE_DIR", "P1", 0).orElseThrow().getUnit());
    assertEquals("t CF4", find(o, "AL2_PROC_PFC_CF4", "P1", 0).orElseThrow().getUnit());
    assertTrue(o.items().stream().noneMatch(i -> i.getOutputCode().contains("INDIR")));
    assertTrue(o.items().stream().allMatch(i -> i.getUnit() != null));
  }

  @Test
  void t1b_blankCollectionEfficiency() {
    Al2ResultCalculator.Outcome o = t1("").run();
    assertFalse(o.hasErrors(), () -> o.warnings().toString());
    near("24523.54", value(o, "AL2_PROC_EM_PFC", "P1", 0), "0.005");
    near("310242.8632", value(o, "AL2_PROC_ATTR_DIR", "P1", 0), "0.005");
    near("1.55121", value(o, "AL2_PROC_SEE_DIR", "P1", 0), SEE_TOL);
    assertTrue(hasCode(o, "AL2_W_PFC_NO_COLLECTION_EFF"));
  }

  // ------------------------------------------------------------------------ T2

  static Al2ResultCalculator.Outcome dflt(String country, String cn, String year) {
    return new Calc(year + "-01-01", year, "DEFAULT_VALUES").product(cn, "100", country).run();
  }

  @Test
  void t2_defaultPath() {
    Al2ResultCalculator.Outcome a = dflt("Bosnia and Herzegovina", "7601 10 10", "2026");
    assertFalse(a.hasErrors(), () -> a.warnings().toString());
    near("1.8700", product(a, "AL2_RESULT_SEE_DIR", 0), "0");
    near("187.00", product(a, "AL2_RESULT_EMBEDDED_DIR", 0), "0");
    near("100", product(a, "AL2_RESULT_DEFAULT_SHARE", 0), "0");
    JsonNode dv = snapshot(a, "AL2_RESULT_SEE_DIR", 0).get("default_value");
    assertEquals("7601", dv.get("matched_code").asText());
    assertEquals(10, dv.get("markup_pct").asInt());
    assertEquals("(K)", dv.get("route").asText());
    near("2.0400", product(dflt("Bosnia and Herzegovina", "7601 10 10", "2027"),
        "AL2_RESULT_SEE_DIR", 0), "0");
    near("4.4436", product(dflt("Bosnia and Herzegovina", "7605 19 00", "2027"),
        "AL2_RESULT_SEE_DIR", 0), "0");
    near("3.0030", product(dflt("Montenegro", "7606 11 99", "2026"), "AL2_RESULT_SEE_DIR", 0),
        "0");
    near("2.4970", product(dflt("Serbia", "7604 10 90", "2026"), "AL2_RESULT_SEE_DIR", 0), "0");
    Al2ResultCalculator.Outcome f = dflt("North Macedonia", "7601 20 80", "2026");
    near("2.4233", product(f, "AL2_RESULT_SEE_DIR", 0), "0");
    assertTrue(hasCode(f, "AL2_W_DV_FALLBACK_OTHER"));
    near("3.9923", product(dflt("Turkey", "7607 11 19", "2028"), "AL2_RESULT_SEE_DIR", 0), "0");
    near("6.6708", product(dflt("China", "7607 11 19", "2027"), "AL2_RESULT_SEE_DIR", 0), "0");
  }

  @Test
  void t2_origins_andErrors() {
    Al2ResultCalculator.Outcome l = dflt("Austria", "7601 10 10", "2026");
    assertTrue(hasCode(l, "AL2_W_ORIGIN_EU"));
    near("0", product(l, "AL2_RESULT_EMBEDDED_DIR", 0), "0");
    assertEquals("ZERO_EU", snapshot(l, "AL2_RESULT_SEE_DIR", 0).get("data_source").asText());
    Al2ResultCalculator.Outcome m = dflt("Norway", "7601 10 10", "2026");
    assertTrue(hasCode(m, "AL2_W_ORIGIN_EXEMPT"));
    near("0", product(m, "AL2_RESULT_SEE_DIR", 0), "0");
    assertTrue(hasCode(dflt("Bosnia and Herzegovina", "7602 00 11", "2026"),
        "AL2_E_CN_EXCLUDED"));
    assertTrue(hasCode(dflt("Bosnia and Herzegovina", "7615 10 10", "2026"),
        "AL2_E_CN_EXCLUDED"));
    assertTrue(hasCode(dflt("Bosnia and Herzegovina", "7606", "2026"), "AL2_E_CN_FORMAT"));
    Al2ResultCalculator.Outcome q = dflt("Bosnia and Herzegovina", "7601 10 10", "2025");
    assertTrue(q.hasErrors());
    assertTrue(hasCode(q, "AL2_E_PERIOD"));
    assertTrue(q.items().isEmpty());
  }

  @Test
  void t2j_t2k_dvcCorrections() {
    // BQ-1 option B: al2_default_value_override (2026/1740 p. 1528 / p. 869)
    Al2ResultCalculator.Outcome j = dflt("Tunisia", "7616 99 90", "2026");
    assertFalse(j.hasErrors(), () -> j.warnings().toString());
    near("1.5840", product(j, "AL2_RESULT_SEE_DIR", 0), "0");
    near("158.40", product(j, "AL2_RESULT_EMBEDDED_DIR", 0), "0");
    assertTrue(hasCode(j, "AL2_W_DV_DVC_CORRECTION"));
    assertFalse(hasCode(j, "AL2_W_DV_FALLBACK_OTHER"));
    JsonNode dvj = snapshot(j, "AL2_RESULT_SEE_DIR", 0).get("default_value");
    assertTrue(dvj.get("dvc_correction").asBoolean());
    assertEquals("Tunisia", dvj.get("table_country").asText());
    Al2ResultCalculator.Outcome k = dflt("Kuwait", "7606 11 99", "2026");
    near("1.4520", product(k, "AL2_RESULT_SEE_DIR", 0), "0");
    assertEquals("(L)", snapshot(k, "AL2_RESULT_SEE_DIR", 0).get("default_value").get("route")
        .asText());
    assertTrue(hasCode(k, "AL2_W_DV_DVC_CORRECTION"));
  }

  // ------------------------------------------------------------------------ T3

  static Calc t3(Object... precursor) {
    return new Calc("2026-01-01", "2026", "ACTUAL_VALUES").installation("Bosnia and Herzegovina")
        .product("7604 10 90", "1000", "Bosnia and Herzegovina")
        .single("P1", "ALUMINIUM_PRODUCTS", NONE, out("7604 10 90", "10000"))
        .gas("P1", "500")
        .precursor("P1", precursor);
  }

  @Test
  void t3_purchasedUnwrought_extrusion() {
    Al2ResultCalculator.Outcome o = t3("cn_code", "7601 10 90", "izvor", "PURCHASED",
        "kolicina", "10400", "drzava", "Montenegro", "podaci", "DEFAULT").run();
    assertFalse(o.hasErrors(), () -> o.warnings().toString());
    near("1346.4", value(o, "AL2_PROC_EM_COMB", "P1", 0), "0.000001");
    near("19448", value(o, "AL2_PROC_PREC_EE_DIR", "P1", 0), "0.000001");
    near("2.07944", product(o, "AL2_RESULT_SEE_DIR", 0), SEE_TOL);
    near("2079.44", product(o, "AL2_RESULT_EMBEDDED_DIR", 0), EM_TOL);
    near("93.525180", product(o, "AL2_RESULT_DEFAULT_SHARE", 0), "0.000001");
    JsonNode s = snapshot(o, "AL2_RESULT_SEE_DIR", 0);
    assertEquals("MIXED", s.get("data_source").asText());
    near("1.04", new BigDecimal(s.get("precursors").get(0).get("m_i").asText()), "0");
    assertEquals("DEFAULT_ANNEX_I", s.get("precursors").get(0).get("source").asText());
  }

  @Test
  void t3_variants() {
    Al2ResultCalculator.Outcome a = t3("cn_code", "7601 10 90", "izvor", "PURCHASED",
        "kolicina", "10400", "drzava", "Austria", "podaci", "DEFAULT").run();
    near("0.13464", product(a, "AL2_RESULT_SEE_DIR", 0), SEE_TOL);
    near("0", product(a, "AL2_RESULT_DEFAULT_SHARE", 0), "0");
    Al2ResultCalculator.Outcome b = t3("cn_code", "7601 10 90", "izvor", "PURCHASED",
        "kolicina", "10400", "drzava_nepoznata", true, "podaci", "DEFAULT").run();
    near("3.79315", product(b, "AL2_RESULT_SEE_DIR", 0), SEE_TOL);
    Al2ResultCalculator.Outcome c = t3("cn_code", "7601 10 90", "izvor", "PURCHASED",
        "kolicina", "10400", "drzava", "Montenegro", "podaci", "ACTUAL", "verifikovano", true,
        "see_direktne", "1.2").run();
    near("1.38264", product(c, "AL2_RESULT_SEE_DIR", 0), SEE_TOL);
    near("0", product(c, "AL2_RESULT_DEFAULT_SHARE", 0), "0");
    Al2ResultCalculator.Outcome d = t3("cn_code", "7601 10 90", "izvor", "PURCHASED",
        "kolicina", "10400", "drzava", "Montenegro", "podaci", "ACTUAL", "verifikovano", false,
        "see_direktne", "1.2").run();
    near("2.07944", product(d, "AL2_RESULT_SEE_DIR", 0), SEE_TOL);
    assertTrue(hasCode(d, "AL2_W_PRECURSOR_UNVERIFIED"));
    Al2ResultCalculator.Outcome e = t3("cn_code", "7601 10 90", "izvor", "PURCHASED",
        "kolicina", "10400", "drzava", "Montenegro", "podaci", "DEFAULT",
        "godina_proizvodnje", "2025").run();
    near("2.07944", product(e, "AL2_RESULT_SEE_DIR", 0), SEE_TOL);
    Al2ResultCalculator.Outcome m = t3("cn_code", "7601 10 90", "izvor", "PURCHASED",
        "kolicina", "10400", "drzava", "Montenegro", "podaci", "ACTUAL", "verifikovano", true,
        "see_direktne", "").run();
    assertTrue(hasCode(m, "AL2_E_PRECURSOR_ACTUAL_MISSING"));
  }

  @Test
  void t3f_annexIvCorrection() {
    // 7616 99 90, country unknown -> 2026/1740 Annex II p. 1889: 5,559 x 1,1 = 6,1149
    Al2ResultCalculator.Outcome f = t3("cn_code", "7616 99 90", "izvor", "PURCHASED",
        "kolicina", "10400", "drzava_nepoznata", true, "podaci", "DEFAULT").run();
    assertFalse(f.hasErrors(), () -> f.warnings().toString());
    JsonNode dv = snapshot(f, "AL2_RESULT_SEE_DIR", 0).get("precursors").get(0)
        .get("default_value");
    near("6.1149", new BigDecimal(dv.get("value").asText()), "0");
    assertEquals("IV", dv.get("annex").asText());
    assertTrue(hasCode(f, "AL2_W_DV_DVC_CORRECTION"));
    // SEE = (1 346,4 + 10 400 x 6,1149) / 10 000
    near("6.49414", product(f, "AL2_RESULT_SEE_DIR", 0), SEE_TOL);
  }

  // ------------------------------------------------------------------------ T4

  static Calc t4(List<String> routes, Object... pfc) {
    return new Calc("2026-01-01", "2026", "ACTUAL_VALUES").installation("Bosnia and Herzegovina")
        .product("7601 10 10", "1", "Bosnia and Herzegovina")
        .single("P1", "UNWROUGHT_ALUMINIUM", routes, out("7601 10 10", "100000"))
        .anode("P1", "50000", "", "100")
        .pfc("P1", pfc);
  }

  @Test
  void t4a_slopeTableFactors() {
    Al2ResultCalculator.Outcome o = t4(PRIMARY, "metoda", "SLOPE", "tehnologija", "CWPB",
        "proizvodnja_primarnog_t", "100000", "frekvencija", "0.5", "trajanje", "2",
        "izvor_faktora", "TABLE", "efikasnost_sakupljanja_posto", "95").run();
    assertFalse(o.hasErrors(), () -> o.warnings().toString());
    near("183200", value(o, "AL2_PROC_EM_ANODE", "P1", 0), "0");
    near("14.3", value(o, "AL2_PROC_PFC_CF4", "P1", 0), "0.0000001");
    near("1.7303", value(o, "AL2_PROC_PFC_C2F6", "P1", 0), "0.0000001");
    near("120016.1368", value(o, "AL2_PROC_EM_PFC", "P1", 0), "0.0001");
    near("3.03216", value(o, "AL2_PROC_SEE_DIR", "P1", 0), SEE_TOL);
  }

  @Test
  void t4b_overvoltageTableFactors() {
    Al2ResultCalculator.Outcome o = t4(PRIMARY, "metoda", "OVERVOLTAGE", "tehnologija", "CWPB",
        "proizvodnja_primarnog_t", "100000", "aeo_mv", "1.5", "ce_posto", "94.5",
        "izvor_faktora", "TABLE", "efikasnost_sakupljanja_posto", "").run();
    assertFalse(o.hasErrors(), () -> o.warnings().toString());
    near("1.841270", value(o, "AL2_PROC_PFC_CF4", "P1", 0), "0.000001");
    near("0.222794", value(o, "AL2_PROC_PFC_C2F6", "P1", 0), "0.000001");
    near("14680.63", value(o, "AL2_PROC_EM_PFC", "P1", 0), EM_TOL);
    near("1.97881", value(o, "AL2_PROC_SEE_DIR", "P1", 0), SEE_TOL);
    assertTrue(hasCode(o, "AL2_W_PFC_NO_COLLECTION_EFF"));
  }

  @Test
  void t4c_t4d_t4e() {
    Al2ResultCalculator.Outcome c = t4(PRIMARY, "metoda", "OVERVOLTAGE", "tehnologija", "HSS",
        "proizvodnja_primarnog_t", "100000", "aeo_mv", "1.5", "ce_posto", "94.5",
        "izvor_faktora", "TABLE").run();
    assertTrue(hasCode(c, "AL2_E_PFC_FACTOR_MISSING"), () -> codes(c).toString());
    assertTrue(hasCode(c, "AL2_E_PROCESS_INVALID"));
    Al2ResultCalculator.Outcome d = t4(PRIMARY, "metoda", "SLOPE", "tehnologija", "PFPB_MW",
        "proizvodnja_primarnog_t", "100000", "frekvencija", "0.5", "trajanje", "2",
        "izvor_faktora", "TABLE", "efikasnost_sakupljanja_posto", "95").run();
    assertFalse(d.hasErrors(), () -> d.warnings().toString());
    assertTrue(hasCode(d, "AL2_W_PFC_PFPB_MW_CWPB"));
    near("3.03216", value(d, "AL2_PROC_SEE_DIR", "P1", 0), SEE_TOL);
    Al2ResultCalculator.Outcome e = t4(SECONDARY, "metoda", "SLOPE", "tehnologija", "CWPB",
        "proizvodnja_primarnog_t", "100000", "frekvencija", "0.5", "trajanje", "2").run();
    assertTrue(hasCode(e, "AL2_E_PFC_ROUTE"));
    assertTrue(hasCode(e, "AL2_E_ANODE_ROUTE"));
  }

  // ------------------------------------------------------------------------ T5

  static Calc t5() {
    return new Calc("2026-01-01", "2026", "ACTUAL_VALUES").installation("Bosnia and Herzegovina")
        .product("7601 20 80", "100", "Bosnia and Herzegovina")
        .single("P1", "UNWROUGHT_ALUMINIUM", SECONDARY, out("7601 20 80", "50000"))
        .gas("P1", "3000")
        .flue("P1", "CARBONATE_A", "Na2CO3", "200", "100")
        .flue("P1", "CARBONATE_A", "CaCO3", "100", "90")
        .precursor("P1", "cn_code", "7601 10 90", "izvor", "PURCHASED", "kolicina", "5000",
            "drzava", "Bosnia and Herzegovina", "podaci", "DEFAULT")
        .reporting("P1", "46000", "20", "4.5");
  }

  @Test
  void t5_secondaryMelting() {
    Al2ResultCalculator.Outcome o = t5().run();
    assertFalse(o.hasErrors(), () -> o.warnings().toString());
    near("8078.4", value(o, "AL2_PROC_EM_COMB", "P1", 0), "0.000001");
    near("122.6", value(o, "AL2_PROC_EM_FLUE_GAS", "P1", 0), "0.000001");
    near("9350", value(o, "AL2_PROC_PREC_EE_DIR", "P1", 0), "0.000001");
    near("0.35102", product(o, "AL2_RESULT_SEE_DIR", 0), SEE_TOL);
    near("53.27", product(o, "AL2_RESULT_DEFAULT_SHARE", 0), "0.005");
    near("0.92", value(o, "AL2_PROC_SCRAP_PER_T", "P1", 0), "0");
    JsonNode rp = snapshot(o, "AL2_RESULT_SEE_DIR", 0).get("reporting_params");
    assertTrue(rp.get("other_elements_reported").asBoolean());
    near("20", new BigDecimal(rp.get("pre_consumer_pct").asText()), "0");
    Al2ResultCalculator.Outcome a = t5().anode("P1", "10", "", "100").run();
    assertTrue(hasCode(a, "AL2_E_ANODE_ROUTE"));
  }

  @Test
  void flueGas_methodsBAndUrea_andAandBWarning() {
    Al2ResultCalculator.Outcome o = t5().flue("P1", "GYPSUM_B", "", "100", "")
        .flue("P1", "UREA_DENOX", "", "10", "").run();
    assertFalse(o.hasErrors(), () -> o.warnings().toString());
    // 83 + 39,6 + 100 x 0,2558 + 10 x 0,7328 (2547 B.9.1.1/B.9.1.2, p. 49)
    near("155.508", value(o, "AL2_PROC_EM_FLUE_GAS", "P1", 0), "0.000001");
    assertTrue(hasCode(o, "AL2_W_FLUE_GAS_A_AND_B"));
  }

  // ------------------------------------------------------------------------ T6

  @Test
  void t6_heatExport() {
    Al2ResultCalculator.Outcome o = t1("97").heatExport("P1", "100").run();
    assertFalse(o.hasErrors(), () -> o.warnings().toString());
    near("6233.3333", value(o, "AL2_PROC_EMH_EXP", "P1", 0), "0.0001");
    near("304767.9899", value(o, "AL2_PROC_ATTR_DIR", "P1", 0), "0.0001");
    near("1.52384", value(o, "AL2_PROC_SEE_DIR", "P1", 0), SEE_TOL);
  }

  // ------------------------------------------------------------------------ T7

  @Test
  void t7_jointEqualsSeparate() {
    Al2ResultCalculator.Outcome a = new Calc("2026-01-01", "2026", "ACTUAL_VALUES")
        .installation("United States").product("7606 11 99", "100", "United States")
        .single("P1", "UNWROUGHT_ALUMINIUM", PRIMARY, out("7601 10 10", "120000"))
        .gas("P1", "12219").anode("P1", "47000", "", "100").anode("P1", "22000", "", "100")
        .pfc("P1", templatePfc("97"))
        .single("P2", "ALUMINIUM_PRODUCTS", NONE, out("7605 19 00", "45000"),
            out("7606 11 99", "60000"), out("7607 11 19", "8000"))
        .gas("P2", "1962")
        .precursor("P2", "cn_code", "7601 10 10", "izvor", "INTERNAL_PROCESS",
            "izvorni_process_id", "P1", "kolicina", "120000").run();
    assertFalse(a.hasErrors(), () -> a.warnings().toString());
    near("2.79898", value(a, "AL2_PROC_SEE_DIR", "P2", 1), SEE_TOL);
    Al2ResultCalculator.Outcome b = joint(true, out("7605 19 00", "45000"),
        out("7606 11 99", "60000"), out("7607 11 19", "8000")).run();
    assertFalse(b.hasErrors(), () -> b.warnings().toString());
    near("38186.5968", value(b, "AL2_PROC_EM_COMB", "J", 0), "0.00001");
    near("2.79898", value(b, "AL2_PROC_SEE_DIR", "J", 0), SEE_TOL);
    near("0", value(a, "AL2_PROC_SEE_DIR", "P2", 1).subtract(value(b, "AL2_PROC_SEE_DIR", "J", 0)),
        "0.0000000001");
    near("2.79898", product(b, "AL2_RESULT_SEE_DIR", 0), SEE_TOL);
  }

  static Calc joint(boolean confirmed, Object... outputs) {
    return new Calc("2026-01-01", "2026", "ACTUAL_VALUES").installation("United States")
        .product("7606 11 99", "100", "United States")
        .process("J", "JOINT", "ALUMINIUM_PRODUCTS", PRIMARY,
            List.of("UNWROUGHT_ALUMINIUM", "ALUMINIUM_PRODUCTS"), confirmed, outputs)
        .gas("J", "14181").anode("J", "47000", "", "100").anode("J", "22000", "", "100")
        .pfc("J", templatePfc("97"));
  }

  @Test
  void t7c_jointValidation() {
    Al2ResultCalculator.Outcome c = joint(true, out("7606 11 99", "60000"),
        out("7601 10 90", "1000")).run();
    assertTrue(hasCode(c, "AL2_E_OUTPUT_CATEGORY"));
    Al2ResultCalculator.Outcome n = joint(false, out("7606 11 99", "60000")).run();
    assertTrue(hasCode(n, "AL2_E_JOINT_NOT_ELIGIBLE"));
  }

  // ------------------------------------------------------------------------ T8

  @Test
  void t8_negativeAttributedEmissions() {
    Al2ResultCalculator.Outcome o = new Calc("2026-01-01", "2026", "ACTUAL_VALUES")
        .installation("Bosnia and Herzegovina")
        .product("7606 11 99", "10", "Bosnia and Herzegovina")
        .single("P1", "ALUMINIUM_PRODUCTS", NONE, out("7606 11 99", "1000"))
        .gas("P1", "10").heatExport("P1", "1").run();
    assertFalse(o.hasErrors(), () -> o.warnings().toString());
    near("26.928", value(o, "AL2_PROC_EM_COMB", "P1", 0), "0.000001");
    near("62.3333", value(o, "AL2_PROC_EMH_EXP", "P1", 0), "0.0001");
    near("0", value(o, "AL2_PROC_ATTR_DIR", "P1", 0), "0");
    near("0", product(o, "AL2_RESULT_SEE_DIR", 0), "0");
    assertTrue(hasCode(o, "AL2_W_ATTR_NEGATIVE"));
  }

  // ------------------------------------------------------------------------ T9

  @Test
  void t9_productWithoutProcess() {
    Al2ResultCalculator.Outcome o = t1("97").product("7608 10 00", "10", "Bosnia and Herzegovina")
        .run();
    assertFalse(o.hasErrors(), () -> o.warnings().toString());
    near("4.0931", product(o, "AL2_RESULT_SEE_DIR", 1), "0");
    near("40.931", product(o, "AL2_RESULT_EMBEDDED_DIR", 1), "0.000001");
    assertTrue(hasCode(o, "AL2_W_PRODUCT_NO_PROCESS_DEFAULT_USED"));
    near("210.741", o.totalEmissions(), EM_TOL);
  }

  // ----------------------------------------------------------------------- T10

  @Test
  void t10_onlyExcludedProcesses() {
    Al2ResultCalculator.Outcome o = new Calc("2026-01-01", "2026", "ACTUAL_VALUES")
        .installation("Serbia").product("7606 11 99", "1000", "Serbia")
        .single("P1", "ALUMINIUM_PRODUCTS", NONE, out("7606 11 99", "1000"))
        .precursor("P1", "cn_code", "7606 11 99", "izvor", "PURCHASED", "kolicina", "1020",
            "drzava", "Serbia", "podaci", "DEFAULT").run();
    assertFalse(o.hasErrors(), () -> o.warnings().toString());
    near("4.13794", product(o, "AL2_RESULT_SEE_DIR", 0), SEE_TOL);
    near("100", product(o, "AL2_RESULT_DEFAULT_SHARE", 0), "0.000001");
    assertTrue(hasCode(o, "AL2_W_NO_DIRECT_EMISSIONS"));
  }

  // ----------------------------------------------------------------------- T11

  @Test
  void t11_validation() {
    // (a) same output CN in two processes
    Al2ResultCalculator.Outcome a = new Calc("2026-01-01", "2026", "ACTUAL_VALUES")
        .installation("Serbia").product("7606 11 99", "10", "Serbia")
        .single("P1", "ALUMINIUM_PRODUCTS", NONE, out("7606 11 99", "1000")).gas("P1", "1")
        .single("P2", "ALUMINIUM_PRODUCTS", NONE, out("7606 11 99", "1000")).gas("P2", "1")
        .run();
    assertTrue(hasCode(a, "AL2_E_CN_MULTI_PROCESS"));
    // (b) P1 -> P2 -> P1
    Al2ResultCalculator.Outcome b = new Calc("2026-01-01", "2026", "ACTUAL_VALUES")
        .installation("Serbia").product("7606 11 99", "10", "Serbia")
        .single("P1", "ALUMINIUM_PRODUCTS", NONE, out("7606 11 99", "1000"))
        .single("P2", "ALUMINIUM_PRODUCTS", NONE, out("7604 10 90", "1000"))
        .precursor("P1", "cn_code", "7604 10 90", "izvor", "INTERNAL_PROCESS",
            "izvorni_process_id", "P2", "kolicina", "1000")
        .precursor("P2", "cn_code", "7606 11 99", "izvor", "INTERNAL_PROCESS",
            "izvorni_process_id", "P1", "kolicina", "1000").run();
    assertTrue(hasCode(b, "AL2_E_PRECURSOR_CYCLE"));
    // (c) anode stubs > input
    Al2ResultCalculator.Outcome c = t4(PRIMARY, "metoda", "SLOPE", "tehnologija", "CWPB",
        "proizvodnja_primarnog_t", "100000", "aem", "1", "izvor_faktora", "TABLE",
        "efikasnost_sakupljanja_posto", "95").anode("P1", "10", "11", "100").run();
    assertTrue(hasCode(c, "AL2_E_ANODE_NET_NEGATIVE"));
    // (d) UNWROUGHT without route; PRODUCTS with route
    Al2ResultCalculator.Outcome d = new Calc("2026-01-01", "2026", "ACTUAL_VALUES")
        .installation("Serbia").product("7601 10 10", "10", "Serbia")
        .single("P1", "UNWROUGHT_ALUMINIUM", NONE, out("7601 10 10", "1000")).run();
    assertTrue(hasCode(d, "AL2_E_ROUTE_MISSING"));
    Al2ResultCalculator.Outcome d2 = new Calc("2026-01-01", "2026", "ACTUAL_VALUES")
        .installation("Serbia").product("7606 11 99", "10", "Serbia")
        .single("P1", "ALUMINIUM_PRODUCTS", SECONDARY, out("7606 11 99", "1000")).run();
    assertTrue(hasCode(d2, "AL2_E_ROUTE_MISSING"));
    // (e) precursor 7604 on an UNWROUGHT process
    Al2ResultCalculator.Outcome e = t5().precursor("P1", "cn_code", "7604 10 90", "izvor",
        "PURCHASED", "kolicina", "10", "drzava", "Serbia", "podaci", "DEFAULT").run();
    assertTrue(hasCode(e, "AL2_E_PRECURSOR_CATEGORY"));
    // (f) precursor on a PRIMARY-only UNWROUGHT process
    Al2ResultCalculator.Outcome f = t4(PRIMARY, "metoda", "SLOPE", "tehnologija", "CWPB",
        "proizvodnja_primarnog_t", "100000", "aem", "1", "izvor_faktora", "TABLE",
        "efikasnost_sakupljanja_posto", "95")
        .precursor("P1", "cn_code", "7601 10 90", "izvor", "PURCHASED", "kolicina", "10",
            "drzava", "Serbia", "podaci", "DEFAULT").run();
    assertTrue(hasCode(f, "AL2_E_PRECURSOR_ROUTE"));
    // (g) CE 0 or 120
    for (String ce : List.of("0", "120")) {
      Al2ResultCalculator.Outcome g = t4(PRIMARY, "metoda", "OVERVOLTAGE", "tehnologija", "CWPB",
          "proizvodnja_primarnog_t", "100000", "aeo_mv", "1.5", "ce_posto", ce,
          "izvor_faktora", "TABLE").run();
      assertTrue(hasCode(g, "AL2_E_PERCENT_RANGE"), ce);
    }
  }

  @Test
  void warnings_primaryWithoutAnodeOrPfc_orphanRow_noProducts() {
    Al2ResultCalculator.Outcome o = new Calc("2026-01-01", "2026", "ACTUAL_VALUES")
        .product("7601 10 10", "10", "Serbia")
        .single("P1", "UNWROUGHT_ALUMINIUM", PRIMARY, out("7601 10 10", "1000"))
        .gas("P1", "1").gas("PX", "1").run();
    assertTrue(hasCode(o, "AL2_W_ANODE_MISSING"));
    assertTrue(hasCode(o, "AL2_W_PFC_MISSING"));
    assertTrue(hasCode(o, "AL2_W_ORPHAN_ROW"));
    assertTrue(hasCode(o, "AL2_W_INSTALLATION_MISSING"));
    Al2ResultCalculator.Outcome n = new Calc("2026-01-01", "2026", "DEFAULT_VALUES").run();
    assertTrue(hasCode(n, "AL2_E_NO_PRODUCTS"));
  }
}
