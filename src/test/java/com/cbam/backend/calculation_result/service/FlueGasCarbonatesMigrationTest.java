package com.cbam.backend.calculation_result.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cbam.backend.question.service.ChangelogSql;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/**
 * Pins post/content/045: the other carbonates of IR (EU) 2025/2547 Annex II, Section G, Table 3
 * (p. 63), Method A per point B.9.1.1 (p. 49), for aluminium flue gas treatment.
 */
class FlueGasCarbonatesMigrationTest {

  private static final String MIGRATION = "db/changelog/post/content/045-alu-flue-gas-other-carbonates.sql";

  /** Formula code -> expression; factors in t CO2 / t carbonate from Table 3 (p. 63). */
  static final Map<String, String> EXPRESSIONS = new LinkedHashMap<>();
  /** Formula code -> its quantity question. */
  static final Map<String, String> QUANTITY_QUESTIONS = new LinkedHashMap<>();

  static {
    add("MGCO3", "0.522");
    add("BACO3", "0.223");
    add("LI2CO3", "0.596");
    add("K2CO3", "0.318");
    add("SRCO3", "0.298");
    add("NAHCO3", "0.524");
    add("FECO3", "0.380");
  }

  private static void add(String carbonate, String factor) {
    EXPRESSIONS.put("ALU_FLUE_GAS_" + carbonate, "{QTY} * " + factor);
    QUANTITY_QUESTIONS.put("ALU_FLUE_GAS_" + carbonate, "ALU_FLUE_GAS_" + carbonate + "_QTY");
  }

  private static String sql() throws IOException {
    try (InputStream in = FlueGasCarbonatesMigrationTest.class.getClassLoader().getResourceAsStream(MIGRATION)) {
      assertNotNull(in, MIGRATION + " not on classpath");
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }
  }

  @Test
  void formulasUseTheTable3Factors() throws IOException {
    Pattern p = Pattern.compile(
        "INSERT INTO calculation_formula \\(code, output_code, expression, flow_code, step_code, description\\)\\s*"
            + "VALUES \\('([A-Z_0-9]+)', 'FLUE_GAS_EMISSIONS', '([^']*)', 'ALUMINIUM', 'ALU_FLUE_GAS_TREATMENT'");
    Matcher m = p.matcher(sql());
    Map<String, String> actual = new LinkedHashMap<>();
    while (m.find()) {
      actual.put(m.group(1), m.group(2));
    }
    assertEquals(EXPRESSIONS, actual);
  }

  @Test
  void eachFormulaReadsItsOwnQuantityQuestion() throws IOException {
    String s = sql();
    QUANTITY_QUESTIONS.forEach((formula, question) ->
        assertTrue(s.contains("('" + formula + "', '" + question + "')"), formula + " -> " + question));
  }

  @Test
  void sodaAshAndLimestoneAreNotChanged() throws IOException {
    String s = sql();
    assertFalse(s.contains("WHERE code = 'ALU_FLUE_GAS_SODA_ASH'"));
    assertFalse(s.contains("WHERE code = 'ALU_FLUE_GAS_LIMESTONE'"));
    assertFalse(s.contains("'ALU_FLUE_GAS_SODA_ASH_QTY'"));
    assertFalse(s.contains("'ALU_FLUE_GAS_LIMESTONE_QTY'"));
  }

  @Test
  void newQuestionsAndOptionExistAfterAllMigrations() throws IOException {
    Map<String, Set<String>> live = ChangelogSql.liveQuestionsAndOptions();
    QUANTITY_QUESTIONS.values().forEach(q -> assertTrue(live.containsKey(q), q));
    Set<String> options = live.get("ALU_FLUE_GAS_TREATMENT");
    assertTrue(options.containsAll(Set.of("SODA_ASH", "LIMESTONE", "SODA_ASH_AND_LIMESTONE", "NOTHING", "CARBONATES")));
  }
}
