package com.cbam.backend.cement.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cbam.backend.calculation_answer.persistence.entity.CalculationAnswer;
import com.cbam.backend.calculation_result.persistence.entity.CalculationResultItem;
import com.cbam.backend.cement.CementFixtures;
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
 * Acceptance tests T1-T10 of docs/cement-implementation-spec.md §8, run through
 * {@link CementResultCalculator} on the real seed data. Tolerance for SEE: 0,000005.
 */
class CementAcceptanceTest {

  private static final String SEE_TOL = "0.000005";
  private static final ObjectMapper MAPPER = new ObjectMapper();
  private static CementResultCalculator calculator;

  @BeforeAll
  static void init() {
    calculator = CementFixtures.calculator();
  }

  // ------------------------------------------------------------------ builder

  /** Collects answers of one calculation. */
  private static final class Calc {
    private final List<CalculationAnswer> answers = new ArrayList<>();
    private long id = 1;
    private String installationCountry;

    Calc(String from, String importYear, String source) {
      add("CBAM_PRODUCT_CATEGORY", "Cement");
      add("CBAM_REPORTING_PERIOD_FROM", from);
      add("CBAM_REPORTING_PERIOD_TO", from.substring(0, 4) + "-12-31");
      add("CE_IMPORT_YEAR", importYear);
      add("CE_DATA_SOURCE", source);
    }

    Calc add(String q, String value) {
      answers.add(SteelFixtures.answer(id++, q, value));
      return this;
    }

    Calc row(String q, Object... kv) {
      return add(q, json(map(kv)));
    }

    Calc product(String cn, String taric, String qty, String origin, String ck) {
      return row("CBAM_PRODUCT_ENTRY", "product_name", "p", "cn_code", cn, "taric_code", taric,
          "quantity", qty, "country_of_origin", origin, "klinker_udio_posto", ck);
    }

    Calc installation(String country) {
      this.installationCountry = country;
      return add("CE_INSTALLATION_REF", "7");
    }

    Calc process(String pid, String tip, String kategorija, List<String> covered,
        boolean confirmed, Object outputs) {
      return row("CE_PROCESS_ENTRY", "row_id", "r-" + pid, "process_id", pid, "naziv", pid,
          "tip", tip, "kategorija", kategorija, "obuhvacene_kategorije", covered,
          "potvrda_bez_prodaje", confirmed, "proizvodi", outputs);
    }

    Calc fuel(String pid, String fuel, String qty, String ncv, String ef, String bf) {
      return row("CE_FUEL_ENTRY", "process_id", pid, "gorivo", fuel, "jedinica", "t",
          "kolicina", qty, "ncv", ncv, "ef", ef, "of", "1", "bf_posto", bf, "primjena", "KILN");
    }

    Calc weighing(String pid, String clinker) {
      return row("CE_CLINKER_OUTPUT_ENTRY", "process_id", pid, "ad_nacin", "WEIGHING",
          "klinker_t", clinker, "ef_nacin", "STANDARD", "ef", "0.525", "cf", "1");
    }

    Calc grid(String pid, String mwh, String country) {
      return row("CE_ELECTRICITY_ENTRY", "process_id", pid, "mwh", mwh, "izvor", "GRID",
          "drzava", country, "ef", "", "dokazi", false);
    }

    Calc material(String pid, Object... kv) {
      Object[] all = new Object[kv.length + 2];
      all[0] = "process_id";
      all[1] = pid;
      System.arraycopy(kv, 0, all, 2, kv.length);
      return row("CE_PROCESS_MATERIAL_ENTRY", all);
    }

    Calc precursor(String pid, Object... kv) {
      Object[] all = new Object[kv.length + 2];
      all[0] = "process_id";
      all[1] = pid;
      System.arraycopy(kv, 0, all, 2, kv.length);
      return row("CE_PRECURSOR_ENTRY", all);
    }

    CementResultCalculator.Outcome run() {
      return calculator.compute(answers, installationCountry);
    }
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

  static List<Object> outputs(Object... rows) {
    return List.of(rows);
  }

  static Map<String, Object> out(String cn, String taric, String qty, String ck) {
    return map("cn_code", cn, "taric_code", taric, "kolicina", qty, "klinker_udio_posto", ck);
  }

  static BigDecimal value(CementResultCalculator.Outcome o, String code, String pass, int idx) {
    return find(o, code, pass, idx).map(CalculationResultItem::getResultValue)
        .orElseThrow(() -> new AssertionError(code + " " + pass + " " + idx + " missing; "
            + o.warnings()));
  }

  static Optional<CalculationResultItem> find(CementResultCalculator.Outcome o, String code,
      String pass, int idx) {
    return o.items().stream().filter(i -> code.equals(i.getOutputCode())
        && pass.equals(i.getPassCode()) && (idx < 0 || i.getEntryIndex() == idx)).findFirst();
  }

  static BigDecimal product(CementResultCalculator.Outcome o, String code) {
    return value(o, code, "PRODUCT", 0);
  }

  static void near(String expected, BigDecimal actual, String tol) {
    assertTrue(new BigDecimal(expected).subtract(actual).abs().compareTo(new BigDecimal(tol)) <= 0,
        () -> "expected " + expected + " +/- " + tol + " but was " + actual);
  }

  static boolean hasCode(CementResultCalculator.Outcome o, String code) {
    return o.warnings().stream().anyMatch(w -> code.equals(w.get("code")));
  }

  static JsonNode snapshot(CementResultCalculator.Outcome o, String code) {
    try {
      return MAPPER.readTree(find(o, code, "PRODUCT", 0).orElseThrow().getInputSnapshot());
    } catch (Exception e) {
      throw new IllegalStateException(e);
    }
  }

  // --------------------------------------------------------------- T1 / T2 / T3

  /** P1 kiln of G05a Table 4-1/4-2 (p. 26-27) plus the declared product. */
  private static Calc kilnBase(String installation, String pid) {
    return new Calc("2026-01-01", "2026", "ACTUAL_VALUES").installation(installation)
        .product("2523 29 00", "", "100", "Lebanon", "95")
        .weighing(pid, "1255000")
        .fuel(pid, "OTHER_BITUMINOUS_COAL", "88000", "25", "95", "0")
        .fuel(pid, "INDUSTRIAL_WASTES", "25000", "20", "83", "15")
        .fuel(pid, "RESIDUAL_FUEL_OIL", "43000", "40", "78", "0");
  }

  private static Calc t1() {
    return kilnBase("Lebanon", "P1")
        .process("P1", "SINGLE", "CEMENT_CLINKER", List.of(), false,
            outputs(out("2523 10 00", "2523 10 00 90", "1255000", "")))
        .grid("P1", "81575", "Lebanon")
        .process("P2", "SINGLE", "CEMENT", List.of(), false,
            outputs(out("2523 29 00", "", "1321052.6315789474", "95")))
        .grid("P2", "112289.4736842105", "Lebanon")
        .precursor("P2", "kategorija", "CEMENT_CLINKER", "cn_code", "2523 10 00", "taric_code",
            "2523 10 00 90", "izvor", "INTERNAL_PROCESS", "izvorni_process_id", "P1",
            "kolicina", "1255000");
  }

  @Test
  void t1_separateProcesses_g05aSection41() {
    CementResultCalculator.Outcome o = t1().run();
    assertFalse(o.hasErrors(), () -> o.warnings().toString());
    near("1037310", value(o, "CE_PROC_DIREM_STAR", "P1", 0), "0.000001");
    near("658875", value(o, "CE_PROC_EM_PROCESS_B", "P1", 0), "0.000001");
    near("378435", value(o, "CE_PROC_EM_COMB", "P1", 0), "0.000001");
    near("51065.95", value(o, "CE_PROC_ATTR_INDIR", "P1", 0), "0.000001");
    near("0.826542", value(o, "CE_PROC_SEE_DIR", "P1", 0), SEE_TOL);
    near("0.040690", value(o, "CE_PROC_SEE_INDIR", "P1", 0), SEE_TOL);
    near("1255000", value(o, "CE_PROC_AL", "P2", 1), "0.000001");
    near("0.826542", value(o, "CE_PROC_SEE_DIR", "P2", 1), SEE_TOL);
    near("0.096701", value(o, "CE_PROC_SEE_INDIR", "P2", 1), SEE_TOL);
    near("0.923242", value(o, "CE_PROC_SEE_TOTAL", "P2", 1), SEE_TOL);
    near("0.95", product(o, "CE_RESULT_CK"), "0");
    near("0.923242", product(o, "CE_RESULT_SEE_FU_TOTAL"), SEE_TOL);
    near("0.785215", product(o, "CE_RESULT_SEE_DIR"), SEE_TOL);
    near("0.091865", product(o, "CE_RESULT_SEE_INDIR"), SEE_TOL);
    near("0.877080", product(o, "CE_RESULT_SEE_TOTAL"), SEE_TOL);
    near("78.52", product(o, "CE_RESULT_EMBEDDED_DIR"), "0.005");
    near("9.19", product(o, "CE_RESULT_EMBEDDED_INDIR"), "0.005");
    near("87.71", product(o, "CE_RESULT_EMBEDDED_TOTAL"), "0.005");
    near("87.708024", o.totalEmissions(), "0.000001");
    assertEquals(0, BigDecimal.ZERO.compareTo(product(o, "CE_RESULT_DEFAULT_SHARE")));
    assertEquals(2026, o.reportYear());
    assertTrue(hasCode(o, "CE_W_BIOMASS_UNVERIFIED"));
    assertFalse(hasCode(o, "CE_W_CK_FROM_PROCESS"));
    assertEquals("ACTUAL", snapshot(o, "CE_RESULT_SEE_TOTAL").get("data_source").asText());
    assertEquals("PRODUCT", snapshot(o, "CE_RESULT_SEE_TOTAL").get("ck_source").asText());
    assertEquals("t CO2e/t", find(o, "CE_RESULT_SEE_TOTAL", "PRODUCT", 0).get().getUnit());
    assertEquals("t CO2e", find(o, "CE_RESULT_EMBEDDED_TOTAL", "PRODUCT", 0).get().getUnit());
  }

  private static Calc bubble(String installation) {
    return kilnBase(installation, "J1")
        .process("J1", "JOINT", "CEMENT", List.of("CEMENT_CLINKER", "CEMENT"), true,
            outputs(out("2523 29 00", "", "1321052.6315789474", "95")));
  }

  @Test
  void t2_bubble_g05aSection42_identicalToT1() {
    CementResultCalculator.Outcome o = bubble("Lebanon")
        .grid("J1", "193864.4736842105", "Lebanon").run();
    assertFalse(o.hasErrors(), () -> o.warnings().toString());
    near("1037310", value(o, "CE_PROC_DIREM_STAR", "J1", 0), "0.000001");
    near("121359.16", value(o, "CE_PROC_ATTR_INDIR", "J1", 0), "0.005");
    near("0.826542", value(o, "CE_PROC_SEE_DIR", "J1", 0), SEE_TOL);
    near("0.096701", value(o, "CE_PROC_SEE_INDIR", "J1", 0), SEE_TOL);
    near("0.785215", product(o, "CE_RESULT_SEE_DIR"), SEE_TOL);
    near("0.091865", product(o, "CE_RESULT_SEE_INDIR"), SEE_TOL);
    CementResultCalculator.Outcome t1 = t1().run();
    for (String code : List.of("CE_RESULT_SEE_DIR", "CE_RESULT_SEE_INDIR",
        "CE_RESULT_EMBEDDED_TOTAL")) {
      near(product(t1, code).toPlainString(), product(o, code), SEE_TOL);
    }
  }

  @Test
  void t3_communicationTemplateCementExample() {
    CementResultCalculator.Outcome o = bubble("Turkey")
        .row("CE_ELECTRICITY_ENTRY", "process_id", "J1", "mwh", "193864.47368421053", "izvor",
            "DIRECT_LINK", "drzava", "", "ef", "0.833", "dokazi", true)
        .run();
    near("1037310", value(o, "CE_PROC_DIREM_STAR", "J1", 0), "0.000001");
    near("161489.10657894737", value(o, "CE_PROC_ATTR_INDIR", "J1", 0), "0.000001");
    near("0.128677", value(o, "CE_PROC_SEE_INDIR", "J1", 0), SEE_TOL);
    near("0.78521474103585653", product(o, "CE_RESULT_SEE_DIR"), "0.0000000001");
    near("0.12224275", product(o, "CE_RESULT_SEE_INDIR"), "0.0000000001");
    near("0.90745749103585649", product(o, "CE_RESULT_SEE_TOTAL"), "0.0000000001");
    assertTrue(hasCode(o, "CE_W_ORIGIN_MISMATCH"), "Lebanon product, installation in Turkey");
    assertFalse(hasCode(o, "CE_W_EL_NO_EVIDENCE"));
  }

  // ------------------------------------------------------------------------ T4

  @Test
  void t4_g03MultifunctionalBubbleWhiteAndGrey() {
    CementResultCalculator.Outcome o = new Calc("2026-01-01", "2026", "ACTUAL_VALUES")
        .installation("Serbia")
        .product("2523 29 00", "", "50000", "Serbia", "95")
        .product("2523 21 00", "", "40000", "Serbia", "98")
        .product("2523 90 00", "2523 90 00 10", "60000", "Serbia", "97")
        .process("J1", "JOINT", "CEMENT", List.of("CEMENT_CLINKER", "CEMENT"), true, outputs(
            out("2523 29 00", "", "50000", "95"), out("2523 21 00", "", "40000", "98"),
            out("2523 90 00", "2523 90 00 10", "60000", "97")))
        .material("J1", "vrsta", "OTHER", "kolicina", "125000", "ef", "1", "cf", "1")
        .grid("J1", "0", "Serbia")
        .run();
    assertFalse(o.hasErrors(), () -> o.warnings().toString());
    near("144900", value(o, "CE_PROC_AL", "J1", 0), "0.000001");
    near("0.862664", value(o, "CE_PROC_SEE_DIR", "J1", 0), SEE_TOL);
    near("0.819531", value(o, "CE_RESULT_SEE_DIR", "PRODUCT", 0), SEE_TOL);
    near("0.845411", value(o, "CE_RESULT_SEE_DIR", "PRODUCT", 1), SEE_TOL);
    near("0.836784", value(o, "CE_RESULT_SEE_DIR", "PRODUCT", 2), SEE_TOL);
    near("40976.5", value(o, "CE_RESULT_EMBEDDED_TOTAL", "PRODUCT", 0), "0.05");
    near("33816.4", value(o, "CE_RESULT_EMBEDDED_TOTAL", "PRODUCT", 1), "0.05");
    near("50207.0", value(o, "CE_RESULT_EMBEDDED_TOTAL", "PRODUCT", 2), "0.05");
    near("125000", o.totalEmissions(), "0.000001");
    assertTrue(hasCode(o, "CE_W_WHITE_GREY_MIXED"));
  }

  // ------------------------------------------------------------------------ T5

  private static CementResultCalculator.Outcome dv(String origin, String cn, String taric,
      String year, String qty) {
    return new Calc(year + "-01-01", year, "DEFAULT_VALUES").product(cn, taric, qty, origin, "")
        .run();
  }

  @Test
  void t5_defaultValues() {
    CementResultCalculator.Outcome a = dv("Bosnia and Herzegovina", "2523 29 00", "", "2026",
        "100");
    near("1.078", product(a, "CE_RESULT_SEE_TOTAL"), "0");
    near("107.8", product(a, "CE_RESULT_EMBEDDED_TOTAL"), "0.0000001");
    near("0.11", product(a, "CE_RESULT_SEE_INDIR"), "0.0000001");
    near("1.078", product(a, "CE_RESULT_SEE_FU_TOTAL"), "0");
    near("100", product(a, "CE_RESULT_DEFAULT_SHARE"), "0");
    assertTrue(snapshot(a, "CE_RESULT_SEE_TOTAL").get("fu_not_applicable").asBoolean());
    assertFalse(find(a, "CE_RESULT_CK", "PRODUCT", 0).isPresent(), "CK unknown -> no CK item");
    assertEquals(2026, a.reportYear());
    assertFalse(hasCode(a, "CE_W_DV_FALLBACK_OTHER"));
    // b: 2027 / 2028 / 2031
    near("1.176", product(dv("Bosnia and Herzegovina", "2523 29 00", "", "2027", "1"),
        "CE_RESULT_SEE_TOTAL"), "0");
    near("1.274", product(dv("Bosnia and Herzegovina", "2523 29 00", "", "2028", "1"),
        "CE_RESULT_SEE_TOTAL"), "0");
    near("1.274", product(dv("Bosnia and Herzegovina", "2523 29 00", "", "2031", "1"),
        "CE_RESULT_SEE_TOTAL"), "0");
    // c: grey clinker, display split
    CementResultCalculator.Outcome c = dv("Bosnia and Herzegovina", "2523 10 00",
        "2523 10 00 90", "2026", "1");
    near("1.012", product(c, "CE_RESULT_SEE_TOTAL"), "0");
    near("0.066", product(c, "CE_RESULT_SEE_INDIR"), "0.0000001");
    near("0.946", product(c, "CE_RESULT_SEE_DIR"), "0.0000001");
    near("1", product(c, "CE_RESULT_CK"), "0");
    assertEquals("(A)", snapshot(c, "CE_RESULT_SEE_TOTAL").get("default_value").get("route")
        .asText());
    // d: white clinker BiH '-' -> Other (B)
    CementResultCalculator.Outcome d = dv("Bosnia and Herzegovina", "2523 10 00",
        "2523 10 00 10", "2026", "1");
    near("1.507", product(d, "CE_RESULT_SEE_TOTAL"), "0");
    assertTrue(hasCode(d, "CE_W_DV_FALLBACK_OTHER"));
    // e
    CementResultCalculator.Outcome e = dv("Bosnia and Herzegovina", "2523 21 00", "", "2026",
        "1");
    near("1.595", product(e, "CE_RESULT_SEE_TOTAL"), "0");
    assertTrue(hasCode(e, "CE_W_DV_FALLBACK_OTHER"));
    // f, g
    near("1.551", product(dv("Serbia", "2523 29 00", "", "2026", "1"), "CE_RESULT_SEE_TOTAL"),
        "0");
    near("1.104", product(dv("North Macedonia", "2523 90 00", "2523 90 00 90", "2027", "1"),
        "CE_RESULT_SEE_TOTAL"), "0");
    // h: Albania 2523 21 00 '-' in all columns -> Other
    CementResultCalculator.Outcome h = dv("Albania", "2523 21 00", "", "2026", "1");
    near("1.595", product(h, "CE_RESULT_SEE_TOTAL"), "0");
    assertTrue(hasCode(h, "CE_W_DV_FALLBACK_OTHER"));
    // i: no cement table
    for (String country : List.of("Montenegro", "Kosovo")) {
      CementResultCalculator.Outcome i = dv(country, "2523 29 00", "", "2026", "1");
      near("1.584", product(i, "CE_RESULT_SEE_TOTAL"), "0");
      assertTrue(hasCode(i, "CE_W_DV_FALLBACK_OTHER"));
    }
    // j, k: Turkey -> Türkiye (only aluminous cement)
    CementResultCalculator.Outcome j = dv("Turkey", "2523 29 00", "", "2026", "1");
    near("1.584", product(j, "CE_RESULT_SEE_TOTAL"), "0");
    assertTrue(hasCode(j, "CE_W_DV_FALLBACK_OTHER"));
    CementResultCalculator.Outcome k = dv("Turkey", "2523 30 00", "", "2028", "1");
    near("2.535", product(k, "CE_RESULT_SEE_TOTAL"), "0");
    assertFalse(hasCode(k, "CE_W_DV_FALLBACK_OTHER"));
    // l: South Korea own row
    CementResultCalculator.Outcome l = dv("South Korea", "2523 29 00", "", "2026", "1");
    near("1.034", product(l, "CE_RESULT_SEE_TOTAL"), "0");
    assertFalse(hasCode(l, "CE_W_DV_FALLBACK_OTHER"));
    // m: clinker without TARIC
    CementResultCalculator.Outcome m = dv("Bosnia and Herzegovina", "2523 10 00", "", "2026",
        "1");
    assertTrue(hasCode(m, "CE_E_TARIC_REQUIRED"));
    assertTrue(m.hasErrors());
    assertTrue(m.items().isEmpty());
    // n: calcined clay BiH '-' -> Other 0,280 -> 0,308
    near("0.308", product(dv("Bosnia and Herzegovina", "2507 00 80", "2507 00 80 80", "2026",
        "1"), "CE_RESULT_SEE_TOTAL"), "0");
    // o, p: EU / exempt origin
    CementResultCalculator.Outcome eu = dv("Austria", "2523 29 00", "", "2026", "100");
    assertTrue(hasCode(eu, "CE_W_ORIGIN_EU"));
    assertEquals(0, BigDecimal.ZERO.compareTo(eu.totalEmissions()));
    CementResultCalculator.Outcome no = dv("Norway", "2523 29 00", "", "2026", "100");
    assertTrue(hasCode(no, "CE_W_ORIGIN_EXEMPT"));
    assertEquals(0, BigDecimal.ZERO.compareTo(no.totalEmissions()));
  }

  @Test
  void t5_defaultPathIgnoresClinkerContent() {
    // OQ-CE-5 interim decision: EE = quantity (t good) x DV x (1 + m), no CK adjustment
    CementResultCalculator.Outcome o = new Calc("2026-01-01", "2026", "DEFAULT_VALUES")
        .product("2523 29 00", "", "100", "Bosnia and Herzegovina", "80").run();
    near("107.8", o.totalEmissions(), "0.0000001");
    near("0.8", product(o, "CE_RESULT_CK"), "0");
  }

  // ------------------------------------------------------------------------ T6

  private static Calc grinding(Object... precursorOverrides) {
    Object[] base = {"kategorija", "CEMENT_CLINKER", "cn_code", "2523 10 00", "taric_code",
        "2523 10 00 90", "izvor", "PURCHASED", "kolicina", "9100", "drzava",
        "Bosnia and Herzegovina", "drzava_nepoznata", false, "podaci", "DEFAULT"};
    Map<String, Object> row = map(base);
    row.put("process_id", "P1");
    Map<String, Object> over = map(precursorOverrides);
    row.putAll(over);
    return new Calc("2026-01-01", "2026", "ACTUAL_VALUES").installation("Bosnia and Herzegovina")
        .product("2523 29 00", "", "1000", "Bosnia and Herzegovina", "90")
        .process("P1", "SINGLE", "CEMENT", List.of(), false,
            outputs(out("2523 29 00", "", "10000", "90")))
        .grid("P1", "450", "")
        .add("CE_PRECURSOR_ENTRY", json(row));
  }

  @Test
  void t6_purchasedClinker_defaultAnnexI() {
    CementResultCalculator.Outcome o = grinding().run();
    assertFalse(o.hasErrors(), () -> o.warnings().toString());
    near("0.956511", product(o, "CE_RESULT_SEE_FU_DIR"), SEE_TOL);
    near("0.103433", product(o, "CE_RESULT_SEE_FU_INDIR"), SEE_TOL);
    near("1.059944", product(o, "CE_RESULT_SEE_FU_TOTAL"), SEE_TOL);
    near("0.86086", product(o, "CE_RESULT_SEE_DIR"), SEE_TOL);
    near("0.09309", product(o, "CE_RESULT_SEE_INDIR"), SEE_TOL);
    near("0.95395", product(o, "CE_RESULT_SEE_TOTAL"), SEE_TOL);
    near("953.95", product(o, "CE_RESULT_EMBEDDED_TOTAL"), "0.000001");
    near("96.54", product(o, "CE_RESULT_DEFAULT_SHARE"), "0.005");
    assertEquals("MIXED", snapshot(o, "CE_RESULT_SEE_TOTAL").get("data_source").asText());
    JsonNode prec = snapshot(o, "CE_RESULT_SEE_TOTAL").get("precursors").get(0);
    near("1.011111", new BigDecimal(prec.get("m_i").asText()), SEE_TOL);
    assertEquals("DEFAULT_ANNEX_I", prec.get("source").asText());
    assertFalse(hasCode(o, "CE_W_MI_BELOW_ONE"));
  }

  @Test
  void t6_variants() {
    // (a) origin Austria -> precursor SEE 0
    CementResultCalculator.Outcome a = grinding("drzava", "Austria").run();
    near("0", product(a, "CE_RESULT_SEE_FU_DIR"), SEE_TOL);
    near("0.0367", product(a, "CE_RESULT_SEE_FU_INDIR"), SEE_TOL);
    // (b) unknown country -> Annex IV 1,440 x 1,1 = 1,584, whole value as direct
    CementResultCalculator.Outcome b = grinding("drzava", "", "drzava_nepoznata", true).run();
    near("1.6016", product(b, "CE_RESULT_SEE_FU_DIR"), SEE_TOL);
    near("0.0367", product(b, "CE_RESULT_SEE_FU_INDIR"), SEE_TOL);
    near("1.47447", product(b, "CE_RESULT_SEE_TOTAL"), SEE_TOL);
    // (c) actual, not verified -> default + warning
    CementResultCalculator.Outcome c = grinding("podaci", "ACTUAL", "verifikovano", false,
        "see_direktne", "0.5", "see_indirektne", "0.01").run();
    assertTrue(hasCode(c, "CE_W_PRECURSOR_UNVERIFIED"));
    near("0.95395", product(c, "CE_RESULT_SEE_TOTAL"), SEE_TOL);
    // (c') actual verified -> supplier values
    CementResultCalculator.Outcome cv = grinding("podaci", "ACTUAL", "verifikovano", true,
        "see_direktne", "0.9", "see_indirektne", "0.05").run();
    near("0.91", product(cv, "CE_RESULT_SEE_FU_DIR"), SEE_TOL);
    near(new BigDecimal("0.0367").add(new BigDecimal("0.05").multiply(new BigDecimal("9100"))
        .divide(new BigDecimal("9000"), java.math.MathContext.DECIMAL64)).toPlainString(),
        product(cv, "CE_RESULT_SEE_FU_INDIR"), SEE_TOL);
    assertEquals("ACTUAL", snapshot(cv, "CE_RESULT_SEE_TOTAL").get("data_source").asText());
    // verified without indirect value -> error (cement counts indirect emissions)
    CementResultCalculator.Outcome cm = grinding("podaci", "ACTUAL", "verifikovano", true,
        "see_direktne", "0.9", "see_indirektne", "").run();
    assertTrue(hasCode(cm, "CE_E_PRECURSOR_ACTUAL_MISSING"));
    // (d) production year 2025 -> 2026 column
    CementResultCalculator.Outcome d = grinding("godina_proizvodnje", "2025").run();
    near("0.95395", product(d, "CE_RESULT_SEE_TOTAL"), SEE_TOL);
    // precursor without TARIC -> error, no result
    CementResultCalculator.Outcome t = grinding("taric_code", "").run();
    assertTrue(hasCode(t, "CE_E_TARIC_REQUIRED"));
    assertTrue(hasCode(t, "CE_E_PROCESS_INVALID"));
    // m_i < 1 heuristic warning
    assertTrue(hasCode(grinding("kolicina", "8000").run(), "CE_W_MI_BELOW_ONE"));
    // precursor category other than clinker / calcined clay -> error
    assertTrue(hasCode(grinding("cn_code", "2523 29 00", "taric_code", "", "kategorija", "").run(),
        "CE_E_PRECURSOR_CATEGORY"));
  }

  @Test
  void productWithoutCkUsesProcessOutputCk() {
    CementResultCalculator.Outcome o = grinding().add("CBAM_PRODUCT_ENTRY", json(map(
        "product_name", "x", "cn_code", "2523 29 00", "quantity", "1000", "country_of_origin",
        "Bosnia and Herzegovina"))).run();
    assertTrue(hasCode(o, "CE_W_CK_FROM_PROCESS"));
    near("0.95395", value(o, "CE_RESULT_SEE_TOTAL", "PRODUCT", 1), SEE_TOL);
  }

  // ------------------------------------------------------------------------ T7 / T8

  @Test
  void t7_clinkerBalanceAndCkd() {
    Map<String, Object> bilans = map("cement", List.of(map("isporuke_t", "1100000",
        "promjena_zaliha_t", "20000", "ccr_posto", "90")), "klinker_nabavljen_t", "50000",
        "klinker_otpremljen_t", "30000", "promjena_zaliha_klinkera_t", "10000");
    Calc base = new Calc("2026-01-01", "2026", "ACTUAL_VALUES").installation("Serbia")
        .product("2523 10 00", "2523 10 00 90", "10", "Serbia", "")
        .process("P1", "SINGLE", "CEMENT_CLINKER", List.of(), false,
            outputs(out("2523 10 00", "2523 10 00 90", "942000", "")))
        .row("CE_CLINKER_OUTPUT_ENTRY", "process_id", "P1", "ad_nacin", "CEMENT_BALANCE",
            "bilans", bilans, "ef_nacin", "STANDARD", "cf", "1")
        .grid("P1", "0", "Serbia");
    CementResultCalculator.Outcome std = base.row("CE_CKD_ENTRY", "process_id", "P1",
        "kolicina_t", "5000", "ef_nacin", "STANDARD").run();
    assertFalse(std.hasErrors(), () -> std.warnings().toString());
    near("942000", value(std, "CE_PROC_CLI_PROD", "P1", 0), "0");
    near("494550", value(std, "CE_PROC_EM_PROCESS_B", "P1", 0), "0.000001");
    near("2625", value(std, "CE_PROC_EM_CKD", "P1", 0), "0.000001");
    near("497175", value(std, "CE_PROC_DIREM_STAR", "P1", 0), "0.000001");
    // clinker: SEE per t good = SEE per FU (CK 1)
    near(value(std, "CE_PROC_SEE_TOTAL", "P1", 0).toPlainString(),
        product(std, "CE_RESULT_SEE_TOTAL"), "0");

    CementResultCalculator.Outcome eq28 = new Calc("2026-01-01", "2026", "ACTUAL_VALUES")
        .installation("Serbia").product("2523 10 00", "2523 10 00 90", "10", "Serbia", "")
        .process("P1", "SINGLE", "CEMENT_CLINKER", List.of(), false,
            outputs(out("2523 10 00", "2523 10 00 90", "942000", "")))
        .weighing("P1", "942000").grid("P1", "0", "Serbia")
        .row("CE_CKD_ENTRY", "process_id", "P1", "kolicina_t", "5000", "ef_nacin", "EQ28",
            "ef_cli", "0.525", "d_posto", "50").run();
    near("1039.60", value(eq28, "CE_PROC_EM_CKD", "P1", 0), "0.005");

    // incomplete balance (blank stock variation)
    Map<String, Object> bad = map("cement", List.of(map("isporuke_t", "1100000",
        "promjena_zaliha_t", "", "ccr_posto", "90")), "klinker_nabavljen_t", "0",
        "klinker_otpremljen_t", "0", "promjena_zaliha_klinkera_t", "0");
    CementResultCalculator.Outcome inc = new Calc("2026-01-01", "2026", "ACTUAL_VALUES")
        .installation("Serbia").product("2523 10 00", "2523 10 00 90", "10", "Serbia", "")
        .process("P1", "SINGLE", "CEMENT_CLINKER", List.of(), false,
            outputs(out("2523 10 00", "2523 10 00 90", "942000", "")))
        .row("CE_CLINKER_OUTPUT_ENTRY", "process_id", "P1", "ad_nacin", "CEMENT_BALANCE",
            "bilans", bad, "ef_nacin", "STANDARD").grid("P1", "0", "Serbia").run();
    assertTrue(hasCode(inc, "CE_E_BALANCE_INCOMPLETE"));
    assertTrue(hasCode(inc, "CE_E_PROCESS_INVALID"));
  }

  private static Calc methodA() {
    return new Calc("2026-01-01", "2026", "ACTUAL_VALUES").installation("Serbia")
        .product("2523 10 00", "2523 10 00 90", "10", "Serbia", "")
        .process("P1", "SINGLE", "CEMENT_CLINKER", List.of(), false,
            outputs(out("2523 10 00", "2523 10 00 90", "1000000", "")))
        .grid("P1", "0", "Serbia")
        .material("P1", "vrsta", "KILN_CARBONATE", "materijal", "CaCO3", "metoda_karbonata", "A",
            "kolicina", "1500000", "udio_posto", "80", "ef", "", "cf", "1")
        .material("P1", "vrsta", "KILN_CARBONATE", "materijal", "MgCO3", "metoda_karbonata", "A",
            "kolicina", "100000", "udio_posto", "5", "ef", "")
        .material("P1", "vrsta", "NON_CARBONATE_CARBON", "kolicina", "1600000", "cc_posto", "0.2")
        .material("P1", "vrsta", "UREA_DENOX", "kolicina", "1000");
  }

  @Test
  void t8_methodA_andMethodMix() {
    CementResultCalculator.Outcome o = methodA().run();
    assertFalse(o.hasErrors(), () -> o.warnings().toString());
    // 528 000 + 2 610 + 11 724,8 + 732,8
    near("543067.6", value(o, "CE_PROC_EM_PROCESS_A", "P1", 0), "0.000001");
    assertFalse(hasCode(o, "CE_W_NO_CALCINATION"));
    CementResultCalculator.Outcome mix = methodA().weighing("P1", "1000000").run();
    assertTrue(hasCode(mix, "CE_E_METHOD_MIX"));
    assertTrue(hasCode(mix, "CE_E_PROCESS_INVALID"));
  }

  @Test
  void methodRules() {
    // Method B row on a cement process
    CementResultCalculator.Outcome b = grinding().weighing("P1", "100").run();
    assertTrue(hasCode(b, "CE_E_METHOD"));
    // CKD on a cement process
    assertTrue(hasCode(grinding().row("CE_CKD_ENTRY", "process_id", "P1", "kolicina_t", "5")
        .run(), "CE_E_METHOD"));
    // OXIDE_OUTPUT on a cement process
    assertTrue(hasCode(grinding().material("P1", "vrsta", "OXIDE_OUTPUT", "materijal", "CaO",
        "kolicina", "10").run(), "CE_E_METHOD"));
    // clinker process without calcination rows -> warning only
    CementResultCalculator.Outcome none = new Calc("2026-01-01", "2026", "ACTUAL_VALUES")
        .installation("Serbia").product("2523 10 00", "2523 10 00 90", "10", "Serbia", "")
        .process("P1", "SINGLE", "CEMENT_CLINKER", List.of(), false,
            outputs(out("2523 10 00", "2523 10 00 90", "1000", "")))
        .fuel("P1", "NATURAL_GAS", "10", "", "", "0").grid("P1", "0", "Serbia").run();
    assertTrue(hasCode(none, "CE_W_NO_CALCINATION"));
    assertFalse(none.hasErrors(), () -> none.warnings().toString());
    // Table 1 NCV/EF of natural gas used when blank: 10 t x 48,0 GJ/t x 56,1 t/TJ = 26,928
    near("26.928", value(none, "CE_PROC_EM_COMB", "P1", 0), "0.0000001");
  }

  // ------------------------------------------------------------------------ T9

  @Test
  void t9_heatExport() {
    CementResultCalculator.Outcome o = t1()
        .row("CE_HEAT_ENTRY", "process_id", "P1", "smjer", "EXPORT", "kolicina_tj", "500",
            "metoda_ef", "FUEL_MIX", "ef_mix", "95", "eta", "0.9")
        .run();
    near("52777.78", value(o, "CE_PROC_EMH_EXP", "P1", 0), "0.005");
    near("984532.22", value(o, "CE_PROC_ATTR_DIR", "P1", 0), "0.005");
    near("0.784488", value(o, "CE_PROC_SEE_DIR", "P1", 0), SEE_TOL);
  }

  // ------------------------------------------------------------------------ T10

  @Test
  void t10_validation() {
    // (a)
    assertTrue(hasCode(dv("Serbia", "2523 90 10", "", "2026", "1"), "CE_E_CN_NOT_CBAM_CEMENT"));
    // (b)
    assertTrue(hasCode(dv("Serbia", "2507 00 80", "2507 00 80 10", "2026", "1"),
        "CE_E_CN_NOT_CALCINED"));
    // (c) period 2025
    CementResultCalculator.Outcome c = new Calc("2025-01-01", "2025", "DEFAULT_VALUES")
        .product("2523 29 00", "", "1", "Serbia", "").run();
    assertTrue(hasCode(c, "CE_E_PERIOD"));
    assertTrue(c.items().isEmpty());
    // (d) same output in two processes
    CementResultCalculator.Outcome d = grinding()
        .process("P9", "SINGLE", "CEMENT", List.of(), false,
            outputs(out("2523 29 00", "", "10", "90"))).grid("P9", "0", "").run();
    assertTrue(hasCode(d, "CE_E_CN_MULTI_PROCESS"));
    // (e) JOINT without confirmation
    CementResultCalculator.Outcome e = new Calc("2026-01-01", "2026", "ACTUAL_VALUES")
        .installation("Serbia").product("2523 29 00", "", "1", "Serbia", "95")
        .process("J1", "JOINT", "CEMENT", List.of("CEMENT_CLINKER", "CEMENT"), false,
            outputs(out("2523 29 00", "", "10", "95"))).grid("J1", "0", "").run();
    assertTrue(hasCode(e, "CE_E_JOINT_NOT_ELIGIBLE"));
    assertTrue(hasCode(e, "CE_E_PROCESS_INVALID"));
    // (f) no electricity row
    CementResultCalculator.Outcome f = new Calc("2026-01-01", "2026", "ACTUAL_VALUES")
        .installation("Serbia").product("2523 30 00", "", "1", "Serbia", "")
        .process("P1", "SINGLE", "ALUMINOUS_CEMENT", List.of(), false,
            outputs(out("2523 30 00", "", "10", ""))).run();
    assertTrue(hasCode(f, "CE_E_EL_MISSING"));
    // (g) P1 -> P2 -> P1
    CementResultCalculator.Outcome g = new Calc("2026-01-01", "2026", "ACTUAL_VALUES")
        .installation("Serbia").product("2523 29 00", "", "1", "Serbia", "95")
        .process("P1", "SINGLE", "CEMENT", List.of(), false,
            outputs(out("2523 29 00", "", "10", "95"))).grid("P1", "0", "")
        .process("P2", "SINGLE", "CEMENT", List.of(), false,
            outputs(out("2523 21 00", "", "10", "95"))).grid("P2", "0", "")
        .precursor("P1", "cn_code", "2523 10 00", "taric_code", "2523 10 00 90", "izvor",
            "INTERNAL_PROCESS", "izvorni_process_id", "P2", "kolicina", "1")
        .precursor("P2", "cn_code", "2523 10 00", "taric_code", "2523 10 00 90", "izvor",
            "INTERNAL_PROCESS", "izvorni_process_id", "P1", "kolicina", "1").run();
    assertTrue(hasCode(g, "CE_E_PRECURSOR_CYCLE"));
    // (h) CK 0 / 120
    assertTrue(hasCode(new Calc("2026-01-01", "2026", "DEFAULT_VALUES")
        .product("2523 29 00", "", "1", "Serbia", "0").run(), "CE_E_CK_RANGE"));
    assertTrue(hasCode(new Calc("2026-01-01", "2026", "DEFAULT_VALUES")
        .product("2523 29 00", "", "1", "Serbia", "120").run(), "CE_E_CK_RANGE"));
    assertTrue(hasCode(grinding().process("P5", "SINGLE", "CEMENT", List.of(), false,
        outputs(out("2523 21 00", "", "10", "120"))).grid("P5", "0", "").run(),
        "CE_E_CK_RANGE"));
  }

  @Test
  void productAndProcessRules() {
    // no products
    assertTrue(hasCode(new Calc("2026-01-01", "2026", "DEFAULT_VALUES").run(),
        "CE_E_NO_PRODUCTS"));
    // product not produced by any process -> default + warning
    CementResultCalculator.Outcome np = grinding()
        .product("2523 30 00", "", "10", "Bosnia and Herzegovina", "").run();
    assertTrue(hasCode(np, "CE_W_PRODUCT_NO_PROCESS_DEFAULT_USED"));
    assertEquals("DEFAULT",
        snapshotAt(np, "CE_RESULT_SEE_TOTAL", 1).get("data_source").asText());
    // output category different from the process category
    assertTrue(hasCode(grinding().process("P7", "SINGLE", "CEMENT_CLINKER", List.of(), false,
        outputs(out("2523 29 00", "", "10", "90"))).grid("P7", "0", "").run(),
        "CE_E_OUTPUT_CATEGORY"));
    // aluminous cement never JOINT
    assertTrue(hasCode(grinding().process("J9", "JOINT", "CEMENT",
        List.of("ALUMINOUS_CEMENT", "CEMENT"), true, outputs(out("2523 21 00", "", "10", "90")))
        .grid("J9", "0", "").run(), "CE_E_OUTPUT_CATEGORY"));
    // output CK missing
    assertTrue(hasCode(grinding().process("P8", "SINGLE", "CEMENT", List.of(), false,
        outputs(out("2523 21 00", "", "10", ""))).grid("P8", "0", "").run(), "CE_E_CK_MISSING"));
    // orphan rows
    assertTrue(hasCode(grinding().grid("NOPE", "1", "").run(), "CE_W_ORPHAN_ROW"));
    // internal source that is a cement process -> source error
    assertTrue(hasCode(grinding().process("P3", "SINGLE", "CEMENT", List.of(), false,
        outputs(out("2523 21 00", "", "10", "90"))).grid("P3", "0", "")
        .precursor("P3", "cn_code", "2523 10 00", "taric_code", "2523 10 00 90", "izvor",
            "INTERNAL_PROCESS", "izvorni_process_id", "P1", "kolicina", "9").run(),
        "CE_E_PRECURSOR_SOURCE"));
    // non-grid electricity without evidence -> grid EF + warning
    CementResultCalculator.Outcome el = grinding().row("CE_ELECTRICITY_ENTRY", "process_id",
        "P1", "mwh", "10", "izvor", "PPA", "ef", "0.1", "dokazi", false).run();
    assertTrue(hasCode(el, "CE_W_EL_NO_EVIDENCE"));
    // installation missing on the actual path
    CementResultCalculator.Outcome im = new Calc("2026-01-01", "2026", "ACTUAL_VALUES")
        .product("2523 30 00", "", "1", "Serbia", "")
        .process("P1", "SINGLE", "ALUMINOUS_CEMENT", List.of(), false,
            outputs(out("2523 30 00", "", "10", ""))).grid("P1", "10", "").run();
    assertTrue(hasCode(im, "CE_W_INSTALLATION_MISSING"));
    // grid EF then 'Other countries and territories' 0,465 (2025/2621 Annex II p. 2353)
    near("4.65", value(im, "CE_PROC_ATTR_INDIR", "P1", 0), "0");
  }

  static JsonNode snapshotAt(CementResultCalculator.Outcome o, String code, int idx) {
    try {
      return MAPPER.readTree(find(o, code, "PRODUCT", idx).orElseThrow().getInputSnapshot());
    } catch (Exception e) {
      throw new IllegalStateException(e);
    }
  }
}
