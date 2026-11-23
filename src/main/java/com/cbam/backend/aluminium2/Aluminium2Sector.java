package com.cbam.backend.aluminium2;

import com.cbam.backend.calculation_answer.persistence.entity.CalculationAnswer;
import java.util.List;

/**
 * Sector detection for the CBAM category "Aluminium II" (docs/aluminium2-implementation-spec.md
 * §0.3, §3.1). Exact match only: the old category "Aluminium" never matches and vice versa.
 */
public final class Aluminium2Sector {

  /**
   * Value of calculation_formula.flow_code reserved for Aluminium II. No formulas are seeded; the
   * aluminium formula loop filters this value out defensively (spec §3.1).
   */
  public static final String FLOW_CODE = "ALUMINIUM_II";

  /** Name of the product_category row (post/content/046), stored in CBAM_PRODUCT_CATEGORY. */
  public static final String CATEGORY_NAME = "Aluminium II";

  /** Code of the product_category row (post/content/046). */
  public static final String CATEGORY_CODE = "ALUMINIUM_II";

  static final String CATEGORY_QUESTION = "CBAM_PRODUCT_CATEGORY";

  private Aluminium2Sector() {
  }

  /** True when the latest CBAM_PRODUCT_CATEGORY answer is "Aluminium II" (or its code). */
  public static boolean isAluminium2Calculation(List<CalculationAnswer> answers) {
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
