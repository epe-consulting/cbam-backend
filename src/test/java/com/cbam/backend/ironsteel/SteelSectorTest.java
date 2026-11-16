package com.cbam.backend.ironsteel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cbam.backend.calculation_answer.persistence.entity.CalculationAnswer;
import com.cbam.backend.question.persistence.entity.Question;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class SteelSectorTest {

  private static CalculationAnswer answer(String code, String value) {
    Question q = new Question();
    q.setCode(code);
    CalculationAnswer a = new CalculationAnswer();
    a.setQuestion(q);
    a.setValueText(value);
    return a;
  }

  @Test
  void detectsSteelCategory() {
    assertTrue(SteelSector.isSteelCalculation(
        List.of(answer("CBAM_PRODUCT_CATEGORY", "Iron and Steel"))));
    assertTrue(SteelSector.isSteelCalculation(
        List.of(answer("CBAM_PRODUCT_CATEGORY", "IRON_AND_STEEL"))));
    assertFalse(SteelSector.isSteelCalculation(
        List.of(answer("CBAM_PRODUCT_CATEGORY", "Aluminium"))));
    assertFalse(SteelSector.isSteelCalculation(List.of()));
    // latest answer wins
    assertFalse(SteelSector.isSteelCalculation(List.of(
        answer("CBAM_PRODUCT_CATEGORY", "Iron and Steel"),
        answer("CBAM_PRODUCT_CATEGORY", "Aluminium"))));
  }

  @Test
  void reportingYearFromPeriod() {
    assertEquals(Optional.of(2026), SteelSector.resolveReportingYear(List.of(
        answer("CBAM_REPORTING_PERIOD_FROM", "2026-01-01"),
        answer("CBAM_REPORTING_PERIOD_TO", "2026-12-31"))));
    assertEquals(Optional.of(2027), SteelSector.resolveReportingYear(List.of(
        answer("CBAM_REPORTING_PERIOD_TO", "31.12.2027"))));
    assertEquals(Optional.empty(), SteelSector.resolveReportingYear(List.of()));
  }
}
