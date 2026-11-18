package com.cbam.backend.cement;

import com.cbam.backend.calculation_answer.persistence.entity.CalculationAnswer;
import java.util.List;

/**
 * Sector detection for the CBAM "Cement" sector (docs/cement-implementation-spec.md §3.1).
 */
public final class CementSector {

  /** Value of calculation_formula.flow_code reserved for cement (no formulas are seeded). */
  public static final String FLOW_CODE = "CEMENT";

  /** Name of the cement product_category (pre/006), stored in CBAM_PRODUCT_CATEGORY. */
  public static final String CATEGORY_NAME = "Cement";

  /** Code of the cement product_category (pre/006). */
  public static final String CATEGORY_CODE = "CEMENT";

  static final String CATEGORY_QUESTION = "CBAM_PRODUCT_CATEGORY";

  private CementSector() {
  }

  /** True when the latest CBAM_PRODUCT_CATEGORY answer is the cement category. */
  public static boolean isCementCalculation(List<CalculationAnswer> answers) {
    if (answers == null) {
      return false;
    }
    String value = null;
    for (CalculationAnswer a : answers) {
      if (a.getQuestion() != null && CATEGORY_QUESTION.equals(a.getQuestion().getCode())) {
        value = a.getValueText();
      }
    }
    if (value == null) {
      return false;
    }
    String c = value.trim();
    return CATEGORY_NAME.equalsIgnoreCase(c) || CATEGORY_CODE.equalsIgnoreCase(c);
  }
}
