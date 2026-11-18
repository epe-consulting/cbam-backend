package com.cbam.backend.cement.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cbam.backend.cement.model.CementDelivery;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Unit tests of the cement formulas (spec §3.3, §8 T7/T8). */
class CementCalculationServiceTest {

  private final CementCalculationService svc = new CementCalculationService();

  private static BigDecimal bd(String s) {
    return new BigDecimal(s);
  }

  private static void near(String expected, BigDecimal actual, String tol) {
    assertTrue(bd(expected).subtract(actual).abs().compareTo(bd(tol)) <= 0,
        () -> "expected " + expected + " but was " + actual);
  }

  @Test
  void constantsMatchTheSources() {
    // 2547 Annex II B.9.2.2 / B.9.2.3 p. 50, B.9.1.2 p. 49, Eq. 9 p. 35
    assertEquals(0, bd("0.525").compareTo(CementCalculationService.EF_CLINKER_STD));
    assertEquals(0, bd("0.525").compareTo(CementCalculationService.EF_CKD_STD));
    assertEquals(0, bd("0.7328").compareTo(CementCalculationService.EF_UREA_DENOX));
    assertEquals(0, bd("3.664").compareTo(CementCalculationService.F_CO2_C));
  }

  @Test
  void t7_equation27_cementBalance() {
    // (1 100 000 - 20 000) x 0,90 - 50 000 + 30 000 - 10 000 = 942 000
    BigDecimal cli = svc.clinkerFromCementBalance(
        List.of(new CementDelivery(bd("1100000"), bd("20000"), bd("0.90"))),
        bd("50000"), bd("30000"), bd("10000"));
    assertEquals(0, bd("942000").compareTo(cli));
    assertEquals(0, bd("494550").compareTo(
        svc.clinkerOutputEmissions(cli, CementCalculationService.EF_CLINKER_STD, null)));
  }

  @Test
  void equation27_sumsSeveralCementProducts() {
    BigDecimal cli = svc.clinkerFromCementBalance(List.of(
        new CementDelivery(bd("1000"), bd("0"), bd("0.9")),
        new CementDelivery(bd("500"), bd("100"), bd("0.5"))), bd("0"), bd("0"), bd("0"));
    assertEquals(0, bd("1100").compareTo(cli));
  }

  @Test
  void equation27_withoutCementRowsIsIncomplete() {
    CementCalculationException e = assertThrows(CementCalculationException.class,
        () -> svc.clinkerFromCementBalance(List.of(), bd("0"), bd("0"), bd("0")));
    assertEquals("CE_E_BALANCE_INCOMPLETE", e.getCode());
  }

  @Test
  void t1_clinkerOutputByWeighing() {
    assertEquals(0, bd("658875").compareTo(svc.clinkerOutputEmissions(bd("1255000"),
        CementCalculationService.EF_CLINKER_STD, BigDecimal.ONE)));
  }

  @Test
  void t7_ckdStandardAndEquation28() {
    assertEquals(0, bd("2625").compareTo(
        svc.ckdEmissions(bd("5000"), CementCalculationService.EF_CKD_STD)));
    BigDecimal ef = svc.ckdEmissionFactorEq28(bd("0.525"), bd("0.5"));
    near("0.207921", ef, "0.0000005");
    near("1039.60", svc.ckdEmissions(bd("5000"), ef), "0.005");
    // d = 0 -> no CO2 released from the dust
    assertEquals(0, BigDecimal.ZERO.compareTo(svc.ckdEmissionFactorEq28(bd("0.525"),
        BigDecimal.ZERO)));
    assertEquals("CE_E_FACTOR_RANGE", assertThrows(CementCalculationException.class,
        () -> svc.ckdEmissionFactorEq28(BigDecimal.ZERO, bd("0.5"))).getCode());
    assertEquals("CE_E_PERCENT_RANGE", assertThrows(CementCalculationException.class,
        () -> svc.ckdEmissionFactorEq28(bd("0.525"), bd("1.2"))).getCode());
  }

  @Test
  void t8_nonCarbonateCarbonEf() {
    // cc 0,2 % -> 0,002 x 3,664 = 0,007328; x 1 600 000 t = 11 724,8
    BigDecimal ef = svc.nonCarbonateCarbonEf(CementCalculationService.fraction(bd("0.2")));
    assertEquals(0, bd("0.007328").compareTo(ef));
    assertEquals(0, bd("11724.8").compareTo(bd("1600000").multiply(ef)));
  }

  @Test
  void functionalUnitsAndEquation64() {
    // T1: 1 321 052,6315789474 t cement x 0,95 = 1 255 000 t clinker
    near("1255000", svc.functionalUnits(bd("1321052.6315789474"), bd("0.95")), "0.0000001");
    assertEquals(0, bd("100").compareTo(svc.functionalUnits(bd("100"), null)));
    // T1: 0,92324 per t clinker x 0,95
    assertEquals(0, bd("0.877078").compareTo(svc.perTonneOfGood(bd("0.92324"), bd("0.95"))));
    assertEquals(0, bd("0.5").compareTo(svc.perTonneOfGood(bd("0.5"), null)));
  }

  @Test
  void markupFactorPerYear() {
    // 2026/1740 Annex I introduction, p. 4
    assertEquals(0, bd("1.1").compareTo(CementCalculationService.markupFactor(2026)));
    assertEquals(0, bd("1.2").compareTo(CementCalculationService.markupFactor(2027)));
    assertEquals(0, bd("1.3").compareTo(CementCalculationService.markupFactor(2028)));
    assertEquals(0, bd("1.3").compareTo(CementCalculationService.markupFactor(2031)));
    assertThrows(IllegalArgumentException.class, () -> CementCalculationService.markupFactor(2025));
    assertEquals(0, bd("1.012").compareTo(bd("0.92").multiply(
        CementCalculationService.markupFactor(2026)).setScale(3, RoundingMode.UNNECESSARY)));
  }
}
