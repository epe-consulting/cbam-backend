package com.cbam.backend.calculation_result.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ExpressionEvaluatorTest {

  private static BigDecimal eval(String expr, Map<String, BigDecimal> vars) {
    return ExpressionEvaluator.evaluate(expr, vars);
  }

  private static void assertNum(String expected, BigDecimal actual) {
    assertEquals(0, new BigDecimal(expected).compareTo(actual),
        () -> "expected " + expected + " but was " + actual);
  }

  @Test
  void evaluatesPrecedenceAndParentheses() {
    assertNum("14", eval("2 + 3 * 4", Map.of()));
    assertNum("20", eval("(2 + 3) * 4", Map.of()));
    assertNum("1", eval("10 - 4 - 5", Map.of()));
    assertNum("2", eval("16 / 4 / 2", Map.of()));
  }

  @Test
  void substitutesVariables() {
    assertNum("3300", eval("{QTY} * ({CARBON_PCT} / 100) * (44 / 12)",
        Map.of("QTY", new BigDecimal("1000"), "CARBON_PCT", new BigDecimal("90"))));
    assertNum("1.8", eval("{DIRECT} + {INDIRECT}",
        Map.of("DIRECT", new BigDecimal("1.5"), "INDIRECT", new BigDecimal("0.3"))));
  }

  @Test
  void handlesNegativeNumbersAndDecimals() {
    assertNum("-2.5", eval("-5 * 0.5", Map.of()));
    assertNum("1", eval("{A} + 3", Map.of("A", new BigDecimal("-2"))));
  }

  @Test
  void returnsNullWhenVariableMissing() {
    assertNull(eval("{QTY} * {EF_VALUE}", Map.of("QTY", BigDecimal.ONE)));
  }

  @Test
  void usesTwentyDigitPrecision() {
    assertEquals(new BigDecimal("3.6666666666666666667"), eval("44 / 12", Map.of()));
  }

  @Test
  void rejectsGarbage() {
    assertThrows(IllegalArgumentException.class, () -> eval("2 + x", Map.of()));
    assertThrows(ArithmeticException.class, () -> eval("1 / 0", Map.of()));
  }
}
