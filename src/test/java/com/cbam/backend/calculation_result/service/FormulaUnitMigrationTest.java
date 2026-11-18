package com.cbam.backend.calculation_result.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/**
 * Pins the expressions written by post/content/026 (unit normalisation to t CO2e). The golden
 * tests use these constants, so the tested expressions are exactly the migrated ones.
 */
class FormulaUnitMigrationTest {

  private static final String MIGRATION = "db/changelog/post/content/026-alu-unit-normalisation.sql";

  /** quantity × factor [kgCO2e/unit] / 1000 = t CO2e (1 t = 1000 kg). */
  static final String EF_PER_UNIT = "{QTY} * {EF_VALUE} / 1000";
  /** quantity [kg] × embedded factor [kgCO2e/kg] / 1000 = t CO2e. */
  static final String KG_EMBEDDED = "{QTY} * {EMBEDDED_EF} / 1000";
  /** IR 2025/2547 Annex II, Section G, Table 3 (p. 63): Na2CO3 0,415 t CO2/t. */
  static final String FLUE_GAS_SODA_ASH = "{QTY} * 0.415";
  /** IR 2025/2547 Annex II, Section G, Table 3 (p. 63): CaCO3 0,440 t CO2/t. */
  static final String FLUE_GAS_LIMESTONE = "{QTY} * 0.440";
  /**
   * IR 2025/2547 Annex II B.7.1 Eq. 21-23 (p. 46) and B.7.3 Eq. 26 (p. 48);
   * GWP CF4 6 630, C2F6 11 100: Annex II Section G Table 6 (p. 64).
   */
  static final String PFC_METHOD_A =
      "{FREQ} * {DURATION} * ({SEF_CF4} / 1000) * {QTY_ALU} * (6630 + 11100 * {FC2F6})";
  /** IR 2025/2547 Annex II B.7.2 Eq. 24-25 (p. 47) and B.7.3 Eq. 26 (p. 48); GWP as above. */
  static final String PFC_METHOD_B =
      "{SEF_CF4} * ({AEO} / {CE}) * {QTY_ALU} * 0.001 * (6630 + 11100 * {FC2F6})";
  /** Secondary unwrought: quantity [t] × embedded [kgCO2e/kg = tCO2e/t]. */
  static final String T_EMBEDDED = "{QTY} * {EMBEDDED_EF}";
  /** 10.49: existing default, not found in docs/cbam-sources (OPEN_QUESTIONS.md). */
  static final String SECONDARY_DEFAULT = "{QTY} * 10.49";
  static final String EXTERNAL_DEFAULT = "{QTY} * 10.49 / 1000";
  static final String PPA_WITH_EF = "{QTY} * {EF} / 1000";

  static Map<String, String> expected() {
    Map<String, String> m = new LinkedHashMap<>();
    m.put("FUEL_COMBUSTION_EMISSIONS", EF_PER_UNIT);
    m.put("ALU_SECONDARY_FUEL_COMBUSTION", EF_PER_UNIT);
    m.put("ALU_SECONDARY_FUEL_RELATED_COMBUSTION", EF_PER_UNIT);
    m.put("ALU_PRODUCTS_REMAINING_FUEL_COMBUSTION", EF_PER_UNIT);
    m.put("ALU_GRID_ELECTRICITY_EMISSIONS", EF_PER_UNIT);
    m.put("ALU_OWN_PLANT_ELECTRICITY_EMISSIONS", EF_PER_UNIT);
    m.put("ALU_PPA_ELECTRICITY_EMISSIONS", PPA_WITH_EF);
    m.put("ALU_PPA_ELECTRICITY_EMISSIONS_NO_EF", EF_PER_UNIT);
    m.put("ALU_FLUE_GAS_SODA_ASH", FLUE_GAS_SODA_ASH);
    m.put("ALU_FLUE_GAS_LIMESTONE", FLUE_GAS_LIMESTONE);
    m.put("ALU_PFC_ANODE_EFFECT_FREQUENCY", PFC_METHOD_A);
    m.put("ALU_PFC_ANODE_EFFECT_OVERVOLTAGE", PFC_METHOD_B);
    m.put("ALU_SECONDARY_EMBEDDED_WITH_VALUE", T_EMBEDDED);
    m.put("ALU_SECONDARY_EMBEDDED_DEFAULT", SECONDARY_DEFAULT);
    m.put("ALU_EXTERNAL_EMBEDDED_WITH_VALUE", KG_EMBEDDED);
    m.put("ALU_EXTERNAL_EMBEDDED_DEFAULT", EXTERNAL_DEFAULT);
    m.put("ALU_PRECURSOR_EMBEDDED_EMISSIONS", KG_EMBEDDED);
    m.put("ALU_EXTERNAL_UNWROUGHT_EMBEDDED_EMISSIONS", KG_EMBEDDED);
    return m;
  }

  @Test
  void migrationSetsExactlyTheExpectedExpressions() throws IOException {
    String sql;
    try (InputStream in = getClass().getClassLoader().getResourceAsStream(MIGRATION)) {
      assertNotNull(in, MIGRATION + " not on classpath");
      sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }
    Pattern p = Pattern.compile(
        "UPDATE calculation_formula\\s+SET expression = '([^']*)'.*?WHERE code = '([A-Z_0-9]+)';",
        Pattern.DOTALL);
    Matcher m = p.matcher(sql);
    Map<String, String> actual = new LinkedHashMap<>();
    while (m.find()) {
      actual.put(m.group(2), m.group(1));
    }
    assertEquals(expected(), actual);
  }
}
