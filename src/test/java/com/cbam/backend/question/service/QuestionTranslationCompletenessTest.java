package com.cbam.backend.question.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * Every aluminium (ALU_), generic fuel (FUEL_), iron and steel (IS_) and shared (CBAM_) question and
 * option that exists after all migrations has an English row in post/content/030, and 030 has no
 * rows for questions/options that do not exist. A new question without translation fails this test
 * (and the DB guard post/content/031).
 */
class QuestionTranslationCompletenessTest {

  private static boolean inScope(String code) {
    return code.matches("^(ALU|FUEL|IS|CBAM)_.*");
  }

  @Test
  void changelogReplay_findsTheKnownQuestionSet() throws Exception {
    Map<String, Set<String>> live = ChangelogSql.liveQuestionsAndOptions();
    // spot checks that the replay understands inserts, VALUES joins and deletes
    assertTrue(live.containsKey("ALU_DATA_AVAILABILITY"));
    assertEquals(Set.of("HAS_REAL_INPUTS", "HAS_EMISSIONS_ONLY"), live.get("ALU_DATA_AVAILABILITY"));
    assertEquals(Set.of("METHOD_A_AE_FREQ_DURATION", "METHOD_B_AEO_CE"), live.get("ALU_PFC_METHOD"));
    assertTrue(live.get("ALU_FLUE_GAS_TREATMENT").contains("SODA_ASH_AND_LIMESTONE"));
    assertFalse(live.containsKey("ALU_PRODUCT_TYPE"), "deleted by pre/029");
    assertFalse(live.containsKey("ALU_TOTAL_INDIRECT_EMISSIONS"), "deleted by post/027");
    assertFalse(live.containsKey("IS_INSTALLATION_NAME"), "deleted by post/023");
    assertTrue(live.containsKey("IS_INSTALLATION_REF"));
  }

  @Test
  void everyQuestionHasAnEnglishTranslation() throws Exception {
    Map<String, Set<String>> live = ChangelogSql.liveQuestionsAndOptions();
    Map<String, String[]> en = ChangelogSql.enQuestionRows();
    List<String> missing = new ArrayList<>();
    for (String code : live.keySet()) {
      if (inScope(code) && !en.containsKey(code)) {
        missing.add(code);
      }
    }
    assertTrue(missing.isEmpty(), "Questions without 'en' row in post/content/030: " + missing);
    List<String> stale = en.keySet().stream().filter(c -> !live.containsKey(c)).toList();
    assertTrue(stale.isEmpty(), "'en' rows for questions that do not exist: " + stale);
  }

  @Test
  void everyOptionHasAnEnglishTranslation() throws Exception {
    Map<String, Set<String>> live = ChangelogSql.liveQuestionsAndOptions();
    Map<String, String> en = ChangelogSql.enOptionRows();
    List<String> missing = new ArrayList<>();
    int count = 0;
    for (Map.Entry<String, Set<String>> q : live.entrySet()) {
      if (!inScope(q.getKey())) {
        continue;
      }
      for (String option : q.getValue()) {
        count++;
        if (!en.containsKey(q.getKey() + "/" + option)) {
          missing.add(q.getKey() + "/" + option);
        }
      }
    }
    assertTrue(count > 0);
    assertTrue(missing.isEmpty(), "Options without 'en' row in post/content/030: " + missing);
    List<String> stale = en.keySet().stream()
        .filter(k -> {
          String[] p = k.split("/", 2);
          return !live.containsKey(p[0]) || !live.get(p[0]).contains(p[1]);
        })
        .toList();
    assertTrue(stale.isEmpty(), "'en' rows for options that do not exist: " + stale);
  }

  @Test
  void englishTextsAreNotBlank_andHelpTextExistsWhereBosnianHasOne() throws Exception {
    Map<String, String[]> en = ChangelogSql.enQuestionRows();
    Map<String, String[]> bs = ChangelogSql.bsQuestionUpdates();
    en.forEach((code, row) -> assertFalse(row[0] == null || row[0].isBlank(), "blank en label: " + code));
    bs.forEach((code, row) -> {
      if (row[1] != null) {
        String[] e = en.get(code);
        assertTrue(e != null && e[1] != null && !e[1].isBlank(), "Bosnian help text without English help: " + code);
      }
    });
    ChangelogSql.enOptionRows().forEach((k, label) -> assertFalse(label.isBlank(), "blank en option: " + k));
  }

  @Test
  void standardBosnianTexts_useFormalAddressAndOneVariant() throws Exception {
    List<String> texts = new ArrayList<>();
    ChangelogSql.bsQuestionUpdates().values().forEach(r -> {
      texts.add(r[0]);
      if (r[1] != null) {
        texts.add(r[1]);
      }
    });
    for (String t : texts) {
      assertFalse(t.matches("(?s).*\\b(imaš|Unesi|Navesti)\\b.*"), "informal / infinitive address: " + t);
      assertFalse(t.matches("(?s).*\\b(sopstven\\w*|procent\\w*)\\b.*") && !t.contains("u postocima"),
          "non-standard variant: " + t);
      assertFalse(t.startsWith("Pitanje:"), t);
      assertFalse(t.contains("Add Another") || t.contains("ADD ANOTHER") || t.contains("Add another"),
          "button name in help text: " + t);
    }
  }
}
