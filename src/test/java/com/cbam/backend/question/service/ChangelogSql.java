package com.cbam.backend.question.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Test helper: replays the question / question_option INSERT and DELETE statements of the Liquibase
 * changelog (in the order of db-changelog-migrations.yaml) to know which questions and options exist
 * after all migrations, and reads the translation rows of post/content/030. No database needed.
 */
public final class ChangelogSql {

  public static final Path RESOURCES = Path.of("src/main/resources");
  public static final Path MASTER = RESOURCES.resolve("db/db-changelog-migrations.yaml");
  public static final Path EN_TRANSLATIONS = RESOURCES.resolve("db/changelog/post/content/030-question-translations-en.sql");
  /** Files with 'en' question / option rows: 030 and the later migrations that add questions. */
  public static final List<Path> EN_TRANSLATION_FILES = List.of(
      EN_TRANSLATIONS,
      RESOURCES.resolve("db/changelog/post/content/045-alu-flue-gas-other-carbonates.sql"));
  /** Files with 'tr' question / option rows (VALUES blocks): 044 and later migrations. */
  public static final List<Path> TR_TRANSLATION_FILES = List.of(
      RESOURCES.resolve("db/changelog/post/content/044-translations-tr.sql"),
      RESOURCES.resolve("db/changelog/post/content/045-alu-flue-gas-other-carbonates.sql"),
      RESOURCES.resolve("db/changelog/post/content/050-al2-question-translations-tr.sql"));
  public static final Path BS_STANDARD = RESOURCES.resolve("db/changelog/post/content/029-question-texts-bs-standard.sql");

  private static final String CODE = "'([A-Z][A-Z0-9_]*)'";
  private static final Pattern INSERT_QUESTION =
      Pattern.compile("(?is)^INSERT\\s+INTO\\s+question\\s*\\([^)]*\\)\\s*VALUES\\s*\\(\\s*" + CODE);
  private static final Pattern INSERT_OPTION = Pattern.compile("(?is)^INSERT\\s+INTO\\s+question_option\\s*\\(");
  private static final Pattern OPTION_SELECT_CODE = Pattern.compile("(?is)SELECT\\s+q\\.id\\s*,\\s*" + CODE);
  private static final Pattern OPTION_VALUES_JOIN = Pattern.compile("(?is)JOIN\\s*\\(\\s*VALUES(.*?)\\)\\s*AS\\s+v\\s*\\(");
  private static final Pattern TUPLE_FIRST_CODE = Pattern.compile("\\(\\s*" + CODE);
  private static final Pattern Q_CODE = Pattern.compile("(?is)q\\.code\\s*=\\s*" + CODE);
  private static final Pattern O_CODE = Pattern.compile("(?is)o\\.code\\s*=\\s*" + CODE);
  private static final Pattern DELETE_QUESTION =
      Pattern.compile("(?is)^DELETE\\s+FROM\\s+question\\s+WHERE\\s+code\\s*(=|IN)\\s*(.*)$");
  private static final Pattern DELETE_OPTIONS_OF_QUESTION = Pattern.compile(
      "(?is)^DELETE\\s+FROM\\s+question_option\\s+WHERE\\s+question_id\\s*=\\s*\\(\\s*SELECT\\s+id\\s+FROM\\s+question\\s+WHERE\\s+code\\s*=\\s*" + CODE);
  private static final Pattern ANY_CODE = Pattern.compile(CODE);
  private static final Pattern YAML_PATH = Pattern.compile("^\\s*path:\\s*/?(?:src/main/resources/)?(\\S+\\.sql)\\s*$");

  private ChangelogSql() {
  }

  /** Changelog SQL files in master order (commented-out change sets skipped). */
  public static List<Path> changelogFiles() throws IOException {
    List<Path> files = new ArrayList<>();
    for (String line : Files.readAllLines(MASTER, StandardCharsets.UTF_8)) {
      if (line.trim().startsWith("#")) {
        continue;
      }
      Matcher m = YAML_PATH.matcher(line);
      if (m.matches()) {
        files.add(RESOURCES.resolve(m.group(1)));
      }
    }
    return files;
  }

  /** Live state after all migrations: question code -> option codes. */
  public static Map<String, Set<String>> liveQuestionsAndOptions() throws IOException {
    Map<String, Set<String>> live = new LinkedHashMap<>();
    for (Path file : changelogFiles()) {
      for (String st : statements(Files.readString(file, StandardCharsets.UTF_8))) {
        Matcher m = INSERT_QUESTION.matcher(st);
        if (m.find()) {
          live.computeIfAbsent(m.group(1), k -> new LinkedHashSet<>());
          continue;
        }
        if (INSERT_OPTION.matcher(st).find()) {
          Matcher q = Q_CODE.matcher(st);
          if (!q.find()) {
            continue;
          }
          Set<String> options = live.get(q.group(1));
          if (options == null) {
            continue; // question does not exist -> INSERT ... SELECT inserts nothing
          }
          Matcher join = OPTION_VALUES_JOIN.matcher(st);
          if (join.find()) {
            Matcher t = TUPLE_FIRST_CODE.matcher(join.group(1));
            while (t.find()) {
              options.add(t.group(1));
            }
          } else {
            Matcher sel = OPTION_SELECT_CODE.matcher(st);
            if (sel.find()) {
              options.add(sel.group(1));
            }
          }
          continue;
        }
        Matcher dq = DELETE_QUESTION.matcher(st);
        if (dq.find()) {
          Matcher c = ANY_CODE.matcher(dq.group(2));
          while (c.find()) {
            live.remove(c.group(1));
          }
          continue;
        }
        Matcher dop = DELETE_OPTIONS_OF_QUESTION.matcher(st);
        if (dop.find() && live.containsKey(dop.group(1))) {
          live.get(dop.group(1)).clear();
        }
      }
    }
    return live;
  }

  /** question code -> [label, help_text] of the 'en' rows in post/content/030 (and later files). */
  public static Map<String, String[]> enQuestionRows() throws IOException {
    Map<String, String[]> rows = new LinkedHashMap<>();
    for (String st : enStatements()) {
      if (!st.startsWith("INSERT INTO question_translation")) {
        continue;
      }
      List<String> literals = literals(st);
      if (literals.isEmpty() || !"en".equals(literals.get(0))) {
        continue;
      }
      // literals: 'en', label, help_text?, code
      Matcher q = Q_CODE.matcher(st);
      if (!q.find()) {
        continue;
      }
      String help = literals.size() == 4 ? literals.get(2) : null;
      rows.put(q.group(1), new String[] {literals.get(1), help});
    }
    return rows;
  }

  /** "QUESTION/OPTION" -> label of the 'en' option rows in post/content/030 (and later files). */
  public static Map<String, String> enOptionRows() throws IOException {
    Map<String, String> rows = new LinkedHashMap<>();
    for (String st : enStatements()) {
      if (!st.startsWith("INSERT INTO question_option_translation")) {
        continue;
      }
      List<String> lits = literals(st);
      if (lits.isEmpty() || !"en".equals(lits.get(0))) {
        continue;
      }
      Matcher q = Q_CODE.matcher(st);
      Matcher o = O_CODE.matcher(st);
      if (q.find() && o.find()) {
        rows.put(q.group(1) + "/" + o.group(1), literals(st).get(1));
      }
    }
    return rows;
  }

  /** question code -> [label, help_text] of the Bosnian base texts set in post/content/029. */
  public static Map<String, String[]> bsQuestionUpdates() throws IOException {
    Map<String, String[]> rows = new LinkedHashMap<>();
    for (String st : statements(Files.readString(BS_STANDARD, StandardCharsets.UTF_8))) {
      if (!st.startsWith("UPDATE question SET")) {
        continue;
      }
      List<String> literals = literals(st);
      String code = literals.get(literals.size() - 1);
      String help = literals.size() == 3 ? literals.get(1) : null;
      rows.put(code, new String[] {literals.get(0), help});
    }
    return rows;
  }

  private static List<String> enStatements() throws IOException {
    List<String> out = new ArrayList<>();
    for (Path file : EN_TRANSLATION_FILES) {
      out.addAll(statements(Files.readString(file, StandardCharsets.UTF_8)));
    }
    return out;
  }

  /** Single-quoted SQL string literals of a statement, unescaped. */
  public static List<String> literals(String st) {
    List<String> out = new ArrayList<>();
    int i = 0;
    while (i < st.length()) {
      if (st.charAt(i) == '\'') {
        StringBuilder sb = new StringBuilder();
        i++;
        while (i < st.length()) {
          char c = st.charAt(i);
          if (c == '\'') {
            if (i + 1 < st.length() && st.charAt(i + 1) == '\'') {
              sb.append('\'');
              i += 2;
              continue;
            }
            break;
          }
          sb.append(c);
          i++;
        }
        out.add(sb.toString());
      }
      i++;
    }
    return out;
  }

  /** Splits SQL on ';' outside quotes / dollar quotes and drops '--' comments. */
  public static List<String> statements(String sql) {
    List<String> out = new ArrayList<>();
    StringBuilder cur = new StringBuilder();
    boolean inQuote = false;
    boolean inDollar = false;
    for (int i = 0; i < sql.length(); i++) {
      char c = sql.charAt(i);
      if (inQuote) {
        cur.append(c);
        if (c == '\'') {
          if (i + 1 < sql.length() && sql.charAt(i + 1) == '\'') {
            cur.append('\'');
            i++;
          } else {
            inQuote = false;
          }
        }
      } else if (inDollar) {
        cur.append(c);
        if (c == '$' && i + 1 < sql.length() && sql.charAt(i + 1) == '$') {
          cur.append('$');
          i++;
          inDollar = false;
        }
      } else if (c == '\'') {
        inQuote = true;
        cur.append(c);
      } else if (c == '$' && i + 1 < sql.length() && sql.charAt(i + 1) == '$') {
        inDollar = true;
        cur.append("$$");
        i++;
      } else if (c == '-' && i + 1 < sql.length() && sql.charAt(i + 1) == '-') {
        while (i < sql.length() && sql.charAt(i) != '\n') {
          i++;
        }
        cur.append('\n');
      } else if (c == ';') {
        add(out, cur);
      } else {
        cur.append(c);
      }
    }
    add(out, cur);
    return out;
  }

  private static void add(List<String> out, StringBuilder cur) {
    String s = cur.toString().trim();
    if (!s.isEmpty()) {
      out.add(s);
    }
    cur.setLength(0);
  }
}
