package com.cbam.backend.question.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cbam.backend.common.i18n.SupportedLanguages;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/**
 * Every question and option that exists after all migrations has a Turkish ('tr') row in
 * post/content/044, and 044 has no rows for questions/options that do not exist (no database needed;
 * the DB guard at the end of 044 checks the same against the live tables).
 */
class TurkishTranslationCompletenessTest {

  private static final Path TR = ChangelogSql.RESOURCES.resolve(
      "db/changelog/post/content/044-translations-tr.sql");
  /** First VALUES tuple column(s) of the question and option blocks of 044. */
  private static final Pattern Q_ROW = Pattern.compile("^\\s*\\('([A-Z][A-Z0-9_]*)', '");
  private static final Pattern O_ROW =
      Pattern.compile("^\\s*\\('([A-Z][A-Z0-9_]*)', '([A-Z][A-Z0-9_]*)', '");

  private static String block(String sql, String table) {
    int start = sql.indexOf("INSERT INTO " + table + " ");
    int end = sql.indexOf("ON CONFLICT", start);
    return sql.substring(start, end);
  }

  @Test
  void turkishIsASupportedLanguage() {
    assertTrue(SupportedLanguages.SUPPORTED.contains("tr"));
    assertTrue("tr".equals(SupportedLanguages.match("tr-TR")));
  }

  @Test
  void everyQuestionAndOptionHasATurkishRow() throws Exception {
    String sql = Files.readString(TR, StandardCharsets.UTF_8);
    Set<String> trQuestions = new HashSet<>();
    for (String line : block(sql, "question_translation").split("\n")) {
      Matcher m = Q_ROW.matcher(line);
      if (m.find()) {
        trQuestions.add(m.group(1));
      }
    }
    Set<String> trOptions = new HashSet<>();
    for (String line : block(sql, "question_option_translation").split("\n")) {
      Matcher m = O_ROW.matcher(line);
      if (m.find()) {
        trOptions.add(m.group(1) + "/" + m.group(2));
      }
    }
    assertFalse(trQuestions.isEmpty());
    assertFalse(trOptions.isEmpty());

    Map<String, Set<String>> live = ChangelogSql.liveQuestionsAndOptions();
    List<String> missing = new ArrayList<>();
    for (Map.Entry<String, Set<String>> q : live.entrySet()) {
      if (!trQuestions.contains(q.getKey())) {
        missing.add(q.getKey());
      }
      for (String o : q.getValue()) {
        if (!trOptions.contains(q.getKey() + "/" + o)) {
          missing.add(q.getKey() + "/" + o);
        }
      }
    }
    assertTrue(missing.isEmpty(), "No 'tr' row in post/content/044 for: " + missing);

    List<String> stale = new ArrayList<>();
    trQuestions.stream().filter(c -> !live.containsKey(c)).forEach(stale::add);
    trOptions.stream().filter(k -> {
      String[] p = k.split("/", 2);
      return !live.containsKey(p[0]) || !live.get(p[0]).contains(p[1]);
    }).forEach(stale::add);
    assertTrue(stale.isEmpty(), "'tr' rows for questions/options that do not exist: " + stale);
  }
}
