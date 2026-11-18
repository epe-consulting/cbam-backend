package com.cbam.backend.calculation_result.service;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

/**
 * Pins post/content/027: on the aluminium "already calculated emissions" path only direct
 * emissions are used. Source: Guidance 05e (Sector aluminium) pp. 8-9 and p. 26 — indirect
 * emissions of electricity are not included for aluminium goods (CBAM-R Art. 7(1), Annex II).
 */
class IndirectEmissionsRemovalMigrationTest {

  private static final String MIGRATION =
      "db/changelog/post/content/027-alu-remove-indirect-emissions-input.sql";

  private static String sql() throws IOException {
    try (InputStream in = IndirectEmissionsRemovalMigrationTest.class.getClassLoader()
        .getResourceAsStream(MIGRATION)) {
      assertNotNull(in, "migration not on classpath: " + MIGRATION);
      return new String(in.readAllBytes(), StandardCharsets.UTF_8).replaceAll("\\s+", " ");
    }
  }

  @Test
  void formulaUsesDirectEmissionsOnly() throws IOException {
    String s = sql();
    assertTrue(s.contains("SET expression = '{DIRECT}'"), "expression must be {DIRECT}");
    assertTrue(s.contains("WHERE code = 'ALU_DIRECT_INDIRECT_SUM'"));
  }

  @Test
  void indirectQuestionAndInputAreRemoved() throws IOException {
    String s = sql();
    assertTrue(s.contains("DELETE FROM calculation_formula_input WHERE variable_name = 'INDIRECT'"));
    assertTrue(s.contains("DELETE FROM question WHERE code = 'ALU_TOTAL_INDIRECT_EMISSIONS'"));
  }
}
