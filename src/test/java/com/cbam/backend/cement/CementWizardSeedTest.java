package com.cbam.backend.cement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cbam.backend.question.service.ChangelogSql;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

/**
 * Wizard seed post/content/041 + 042 against spec §4 (codes, routing, English translations) and
 * the changelog registration of 039-042. Reads the changelog SQL; no database needed.
 */
class CementWizardSeedTest {

  private static final Path DIR = Path.of("src/main/resources/db/changelog/post/content");
  private static final Pattern Q_CODE = Pattern.compile("q\\.code = '([A-Z_]+)'");
  private static final Pattern O_CODE = Pattern.compile("o\\.code = '([A-Z_]+)'");

  private static String read(String f) throws Exception {
    return Files.readString(DIR.resolve(f), StandardCharsets.UTF_8);
  }

  /** True if the SQL has an UPDATE or DELETE statement (ON CONFLICT ... DO UPDATE excluded). */
  private static boolean writesOtherwise(String sql) {
    return sql.replace("DO UPDATE", "").matches("(?s).*\\b(UPDATE|DELETE)\\b.*");
  }

  @Test
  void questionsAndOptionsExistAfterAllMigrations() throws Exception {
    Map<String, Set<String>> live = ChangelogSql.liveQuestionsAndOptions();
    Set<String> ce = live.keySet().stream().filter(c -> c.startsWith("CE_"))
        .collect(Collectors.toSet());
    assertEquals(Set.of("CE_IMPORT_YEAR", "CE_DATA_SOURCE", "CE_INSTALLATION_REF",
        "CE_PROCESS_ENTRY", "CE_FUEL_ENTRY", "CE_PROCESS_MATERIAL_ENTRY",
        "CE_CLINKER_OUTPUT_ENTRY", "CE_CKD_ENTRY", "CE_HEAT_ENTRY", "CE_EL_PRODUCED_ENTRY",
        "CE_ELECTRICITY_ENTRY", "CE_PRECURSOR_ENTRY"), ce);
    assertEquals(Set.of("DEFAULT_VALUES", "ACTUAL_VALUES"), live.get("CE_DATA_SOURCE"));
  }

  @Test
  void everyCementQuestionAndOptionHasAnEnglishRow() throws Exception {
    Map<String, Set<String>> live = ChangelogSql.liveQuestionsAndOptions();
    List<String> missing = new ArrayList<>();
    String en = read("042-ce-question-translations-en.sql");
    Set<String> enQuestions = new java.util.HashSet<>();
    Set<String> enOptions = new java.util.HashSet<>();
    for (String st : ChangelogSql.statements(en)) {
      Matcher q = Q_CODE.matcher(st);
      if (!q.find()) {
        continue;
      }
      if (st.startsWith("INSERT INTO question_translation")) {
        enQuestions.add(q.group(1));
        assertFalse(ChangelogSql.literals(st).get(1).isBlank(), st);
      } else if (st.startsWith("INSERT INTO question_option_translation")) {
        Matcher o = O_CODE.matcher(st);
        assertTrue(o.find(), st);
        enOptions.add(q.group(1) + "/" + o.group(1));
      }
    }
    for (Map.Entry<String, Set<String>> e : live.entrySet()) {
      if (!e.getKey().startsWith("CE_")) {
        continue;
      }
      if (!enQuestions.contains(e.getKey())) {
        missing.add(e.getKey());
      }
      for (String o : e.getValue()) {
        if (!enOptions.contains(e.getKey() + "/" + o)) {
          missing.add(e.getKey() + "/" + o);
        }
      }
    }
    assertTrue(missing.isEmpty(), "missing en rows: " + missing);
    assertTrue(en.contains("WHERE q.code ~ '^CE_' AND t.question_id IS NULL"), "DB guard");
  }

  @Test
  void routingMatchesSpec() throws Exception {
    String sql = read("041-seed-ce-wizard.sql");
    assertTrue(sql.contains(
        "SELECT 'CBAM_PRODUCT_DETAILS', q.id, NULL, 'Cement', 'CE_GENERAL', 0"));
    assertTrue(sql.contains("SELECT 'CE_GENERAL', q.id, o.id, NULL, 'COMPLETE', 0"));
    assertTrue(sql.contains("SELECT 'CE_GENERAL', q.id, o.id, NULL, 'CE_PROCESSES', 1"));
    for (String pair : List.of("('CE_GENERAL', 'CE_PROCESSES')",
        "('CE_PROCESSES', 'CE_DIRECT_EMISSIONS')", "('CE_DIRECT_EMISSIONS', 'CE_ENERGY_FLOWS')",
        "('CE_ENERGY_FLOWS', 'CE_ELECTRICITY')", "('CE_ELECTRICITY', 'CE_PRECURSORS')",
        "('CE_PRECURSORS', 'COMPLETE')")) {
      assertTrue(sql.contains(pair), pair);
    }
    // aluminium / steel routing untouched
    String code = sql.replaceAll("(?m)--.*$", "");
    assertFalse(code.contains("ALU_DECLARATION"));
    assertFalse(code.contains("IS_GENERAL"));
    assertFalse(writesOtherwise(code), "041 must only insert/upsert");
    // exactly one routing question on CE_GENERAL
    assertEquals(1, ChangelogSql.statements(sql).stream()
        .filter(s -> s.startsWith("INSERT INTO question ") && s.contains("'CE_GENERAL'")
            && s.contains(", TRUE, TRUE)")).count());
  }

  @Test
  void migrationsAreRegisteredInOrder() throws Exception {
    List<Path> files = ChangelogSql.changelogFiles();
    List<String> names = files.stream().map(p -> p.getFileName().toString()).toList();
    int i38 = names.indexOf("038-cn-7601-unwrought-aluminium.sql");
    assertEquals(List.of("039-cn-codes-cement.sql", "040-seed-cement-default-values.sql",
        "041-seed-ce-wizard.sql", "042-ce-question-translations-en.sql"),
        names.subList(i38 + 1, i38 + 5));
    // no existing seed is touched by the cement migrations
    for (String f : List.of("039-cn-codes-cement.sql", "040-seed-cement-default-values.sql")) {
      String code = read(f).replaceAll("(?m)--.*$", "");
      assertFalse(writesOtherwise(code), f);
      assertFalse(code.contains("IRON_AND_STEEL") || code.contains("'ALUMINIUM'"), f);
    }
  }
}
