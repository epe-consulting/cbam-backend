package com.cbam.backend.aluminium2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cbam.backend.question.service.ChangelogSql;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

/**
 * Migrations post/content/046-050 and pre/040 against spec §2.2, §4 (codes, routing, EN/TR rows) and
 * the changelog registration; old aluminium / steel / cement seeds untouched. No database needed.
 */
class Al2WizardSeedTest {

  private static final Path DIR = Path.of("src/main/resources/db/changelog/post/content");
  private static final Pattern Q_CODE = Pattern.compile("q\\.code = '([A-Z0-9_]+)'");
  private static final Pattern O_CODE = Pattern.compile("o\\.code = '([A-Z0-9_]+)'");
  private static final List<String> FILES = List.of("046-al2-product-category.sql",
      "../../pre/040-al2-default-value-override.sql", "047-seed-al2-default-value-override.sql",
      "048-seed-al2-wizard.sql", "049-al2-question-translations-en.sql",
      "050-al2-question-translations-tr.sql");

  private static String read(String f) throws Exception {
    return Files.readString(DIR.resolve(f), StandardCharsets.UTF_8);
  }

  private static boolean writesOtherwise(String sql) {
    return sql.replace("DO UPDATE", "").matches("(?s).*\\b(UPDATE|DELETE)\\b.*");
  }

  @Test
  void questionsAndOptionsExistAfterAllMigrations() throws Exception {
    Map<String, Set<String>> live = ChangelogSql.liveQuestionsAndOptions();
    Set<String> al2 = live.keySet().stream().filter(c -> c.startsWith("AL2_"))
        .collect(Collectors.toSet());
    assertEquals(Set.of("AL2_IMPORT_YEAR", "AL2_DATA_SOURCE", "AL2_INSTALLATION_REF",
        "AL2_PROCESS_ENTRY", "AL2_FUEL_ENTRY", "AL2_ANODE_ENTRY", "AL2_FLUE_GAS_ENTRY",
        "AL2_PFC_ENTRY", "AL2_HEAT_ENTRY", "AL2_EL_PRODUCED_ENTRY", "AL2_PRECURSOR_ENTRY",
        "AL2_REPORTING_PARAM_ENTRY"), al2);
    assertEquals(Set.of("DEFAULT_VALUES", "ACTUAL_VALUES"), live.get("AL2_DATA_SOURCE"));
  }

  @Test
  void everyAl2QuestionAndOptionHasAnEnglishRow() throws Exception {
    Map<String, Set<String>> live = ChangelogSql.liveQuestionsAndOptions();
    String en = read("049-al2-question-translations-en.sql");
    Set<String> q = new HashSet<>();
    Set<String> o = new HashSet<>();
    for (String st : ChangelogSql.statements(en)) {
      Matcher m = Q_CODE.matcher(st);
      if (!m.find()) {
        continue;
      }
      if (st.startsWith("INSERT INTO question_translation")) {
        q.add(m.group(1));
        assertFalse(ChangelogSql.literals(st).get(1).isBlank(), st);
      } else if (st.startsWith("INSERT INTO question_option_translation")) {
        Matcher om = O_CODE.matcher(st);
        assertTrue(om.find(), st);
        o.add(m.group(1) + "/" + om.group(1));
      }
    }
    live.forEach((code, options) -> {
      if (code.startsWith("AL2_")) {
        assertTrue(q.contains(code), "en " + code);
        options.forEach(op -> assertTrue(o.contains(code + "/" + op), "en " + code + "/" + op));
      }
    });
    assertTrue(en.contains("WHERE q.code ~ '^AL2_' AND t.question_id IS NULL"), "DB guard");
    assertTrue(read("050-al2-question-translations-tr.sql")
        .contains("WHERE q.code ~ '^AL2_' AND t.question_id IS NULL"), "DB guard tr");
  }

  @Test
  void routingMatchesSpec() throws Exception {
    String sql = read("048-seed-al2-wizard.sql");
    assertTrue(sql.contains(
        "SELECT 'CBAM_PRODUCT_DETAILS', q.id, NULL, 'Aluminium II', 'AL2_GENERAL', 0"));
    assertTrue(sql.contains("SELECT 'AL2_GENERAL', q.id, o.id, NULL, 'COMPLETE', 0"));
    assertTrue(sql.contains("SELECT 'AL2_GENERAL', q.id, o.id, NULL, 'AL2_PROCESSES', 1"));
    for (String pair : List.of("('AL2_GENERAL', 'AL2_PROCESSES')",
        "('AL2_PROCESSES', 'AL2_DIRECT_EMISSIONS')", "('AL2_DIRECT_EMISSIONS', 'AL2_PFC')",
        "('AL2_PFC', 'AL2_ENERGY_FLOWS')", "('AL2_ENERGY_FLOWS', 'AL2_PRECURSORS')",
        "('AL2_PRECURSORS', 'AL2_REPORTING_PARAMS')", "('AL2_REPORTING_PARAMS', 'COMPLETE')")) {
      assertTrue(sql.contains(pair), pair);
    }
    assertEquals(1, ChangelogSql.statements(sql).stream()
        .filter(s -> s.startsWith("INSERT INTO question ") && s.contains("'AL2_GENERAL'")
            && s.contains(", TRUE, TRUE)")).count());
    assertFalse(sql.contains("ELECTRICITY_ENTRY"), "no electricity step (direct only)");
  }

  @Test
  void productCategory() throws Exception {
    String sql = read("046-al2-product-category.sql");
    assertTrue(sql.contains("VALUES ('ALUMINIUM_II', 'Aluminium II', 35)"));
    assertTrue(sql.contains("('ALUMINIUM_II', 'bs', 'Aluminij II')"));
    assertTrue(sql.contains("('ALUMINIUM_II', 'tr', 'Alüminyum II')"));
    assertEquals(Aluminium2Sector.CATEGORY_NAME, "Aluminium II");
  }

  @Test
  void migrationsAreRegistered_andTouchNoExistingSeed() throws Exception {
    List<String> names = ChangelogSql.changelogFiles().stream()
        .map(p -> p.getFileName().toString()).toList();
    int i45 = names.indexOf("045-alu-flue-gas-other-carbonates.sql");
    assertEquals(FILES.stream().map(f -> Path.of(f).getFileName().toString()).toList(),
        names.subList(i45 + 1, i45 + 1 + FILES.size()));
    for (String f : FILES) {
      String code = read(f).replaceAll("(?m)--.*$", "");
      assertFalse(writesOtherwise(code), f);
      assertFalse(code.contains("cn_codes"), f + " must not touch cn_codes (spec §2.1)");
      assertFalse(code.contains("cbam_default_value"), f + " must not touch the shared rows");
      assertFalse(code.contains("calculation_formula"), f);
      assertFalse(code.contains("ALU_") || code.contains("'IS_") || code.contains("'CE_"), f);
      assertFalse(code.contains("ALU_DECLARATION"), f);
    }
  }
}
