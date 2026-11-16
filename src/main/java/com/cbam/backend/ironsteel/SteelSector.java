package com.cbam.backend.ironsteel;

import com.cbam.backend.calculation_answer.persistence.entity.CalculationAnswer;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Sector detection and PRODUCT_INFO helpers for the CBAM "Iron and steel" sector.
 */
public final class SteelSector {

  /** Value of calculation_formula.flow_code for all steel formulas. */
  public static final String FLOW_CODE = "IRON_AND_STEEL";

  /** Name of the steel product_category (pre/006), stored in CBAM_PRODUCT_CATEGORY. */
  public static final String CATEGORY_NAME = "Iron and Steel";

  /** First year of the definitive period (Regulation (EU) 2023/956 Art. 36). */
  public static final int FIRST_DEFINITIVE_YEAR = 2026;

  static final String CATEGORY_QUESTION = "CBAM_PRODUCT_CATEGORY";
  static final String PERIOD_FROM_QUESTION = "CBAM_REPORTING_PERIOD_FROM";
  static final String PERIOD_TO_QUESTION = "CBAM_REPORTING_PERIOD_TO";

  private static final Pattern YEAR = Pattern.compile("(?<!\\d)(\\d{4})(?!\\d)");

  private SteelSector() {
  }

  /**
   * True when the latest CBAM_PRODUCT_CATEGORY answer is the iron and steel category.
   */
  public static boolean isSteelCalculation(List<CalculationAnswer> answers) {
    String category = latestValue(answers, CATEGORY_QUESTION);
    if (category == null) {
      return false;
    }
    String c = category.trim();
    return CATEGORY_NAME.equalsIgnoreCase(c) || FLOW_CODE.equalsIgnoreCase(c);
  }

  /**
   * Year of the reporting period from PRODUCT_INFO (period start, else period end).
   */
  public static Optional<Integer> resolveReportingYear(List<CalculationAnswer> answers) {
    Optional<Integer> from = parseYear(latestValue(answers, PERIOD_FROM_QUESTION));
    return from.isPresent() ? from : parseYear(latestValue(answers, PERIOD_TO_QUESTION));
  }

  /** First 4-digit year in a value such as "2026-01-01" or "31.12.2027". */
  public static Optional<Integer> parseYearValue(String value) {
    return parseYear(value);
  }

  static Optional<Integer> parseYear(String value) {
    if (value == null) {
      return Optional.empty();
    }
    Matcher m = YEAR.matcher(value);
    return m.find() ? Optional.of(Integer.parseInt(m.group(1))) : Optional.empty();
  }

  private static String latestValue(List<CalculationAnswer> answers, String questionCode) {
    String value = null;
    if (answers == null) {
      return null;
    }
    for (CalculationAnswer a : answers) {
      if (a.getQuestion() != null && questionCode.equals(a.getQuestion().getCode())) {
        value = a.getValueText();
      }
    }
    return value;
  }
}
