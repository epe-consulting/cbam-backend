package com.cbam.backend.aluminium2.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/**
 * One test per formula of spec §3.3, with numbers of Appendix A (G05e §4, template
 * "6 CBAM SEE V2.1_Example Aluminium_final.xlsx" B_EmInst row 98, T4, T5, T8).
 */
class Al2CalculationServiceTest {

  private final Al2CalculationService s = new Al2CalculationService();

  private static BigDecimal d(String v) {
    return new BigDecimal(v);
  }

  private static void near(String expected, BigDecimal actual, String tol) {
    assertTrue(d(expected).subtract(actual).abs().compareTo(d(tol)) <= 0,
        () -> "expected " + expected + " +/- " + tol + " but was " + actual);
  }

  @Test
  void anodes_g05eTable42() {
    // 47 000 + 22 000 t, CC 100 % -> 3,664 t CO2/t -> 252 816 t CO2 (G05e Table 4-2, p. 27)
    BigDecimal ef = s.efFromCarbonContent(d("100"));
    assertEquals(0, d("3.664").compareTo(ef));
    near("172208", s.anodeEmissions(s.netAnodeConsumption(d("47000"), null), ef, null), "0");
    near("252816", s.anodeEmissions(d("69000"), ef, BigDecimal.ONE), "0");
    near("900", s.netAnodeConsumption(d("1000"), d("100")), "0");
    assertEquals("AL2_E_ANODE_NET_NEGATIVE", assertThrows(Al2CalculationException.class,
        () -> s.netAnodeConsumption(d("10"), d("11"))).getCode());
    assertEquals("AL2_E_PERCENT_RANGE", assertThrows(Al2CalculationException.class,
        () -> s.efFromCarbonContent(d("101"))).getCode());
  }

  @Test
  void flueGas_t5() {
    near("83.0", s.carbonateEmissions(d("200"), d("100"), d("0.415"), null), "0");
    near("39.6", s.carbonateEmissions(d("100"), d("90"), d("0.440"), BigDecimal.ONE), "0");
    near("25.58", s.gypsumEmissions(d("100")), "0");
    near("73.28", s.ureaEmissions(d("100")), "0");
  }

  @Test
  void pfcSlope_templateRow98() {
    BigDecimal aem = s.anodeEffectMinutes(d("0.60393585216050749"), d("0.25"));
    near("0.150983963040126872", aem, "0.000000000000000001");
    BigDecimal cf4 = s.cf4Slope(aem, d("0.102"), d("200000"));
    near("3.080072846", cf4, "0.000000001");
    BigDecimal c2f6 = s.c2f6(cf4, d("0.12"));
    near("0.369608742", c2f6, "0.000000001");
    BigDecimal duct = s.pfcCo2e(cf4, c2f6, d("6630"), d("11100"));
    near("24523.54", duct, "0.005");
    near("25282.0000", s.pfcTotal(duct, d("97")), "0.00005");
    near("24523.54", s.pfcTotal(duct, null), "0.005");
  }

  @Test
  void pfcSlopeTable_t4a() {
    BigDecimal cf4 = s.cf4Slope(BigDecimal.ONE, d("0.143"), d("100000"));
    near("14.3", cf4, "0");
    BigDecimal c2f6 = s.c2f6(cf4, d("0.121"));
    near("1.7303", c2f6, "0");
    BigDecimal duct = s.pfcCo2e(cf4, c2f6, d("6630"), d("11100"));
    near("114015.33", duct, "0.000001");
    near("120016.1368", s.pfcTotal(duct, d("95")), "0.0001");
  }

  @Test
  void pfcOvervoltage_t4b() {
    // CE used as percent number (OQ-AL2-4)
    BigDecimal cf4 = s.cf4Overvoltage(d("1.16"), d("1.5"), d("94.5"), d("100000"));
    near("1.841270", cf4, "0.000001");
    BigDecimal c2f6 = s.c2f6(cf4, d("0.121"));
    near("0.222794", c2f6, "0.000001");
    near("14680.63", s.pfcCo2e(cf4, c2f6, d("6630"), d("11100")), "0.005");
    // T11g: CE 0 or 120
    assertEquals("AL2_E_PERCENT_RANGE", assertThrows(Al2CalculationException.class,
        () -> s.cf4Overvoltage(d("1.16"), d("1.5"), d("0"), d("1"))).getCode());
    assertEquals("AL2_E_PERCENT_RANGE", assertThrows(Al2CalculationException.class,
        () -> s.cf4Overvoltage(d("1.16"), d("1.5"), d("120"), d("1"))).getCode());
    assertEquals("AL2_E_PERCENT_RANGE", assertThrows(Al2CalculationException.class,
        () -> s.pfcTotal(d("1"), d("0"))).getCode());
  }

  @Test
  void resultHelpers() {
    near("6.233", s.electricityProducedEmissions(d("100"), d("0.06233")), "0");
    // T3: default share 19 448 / (10 000 x 2,07944) = 93,525180 %
    near("93.525180", s.defaultShare(d("19448"), d("10000"), d("2.07944")), "0.000001");
    assertEquals(0, BigDecimal.ZERO.compareTo(s.defaultShare(d("0"), d("10"), d("0"))));
    near("0.92", s.scrapPerTonne(d("46000"), d("50000")), "0"); // T5
    near("169.809", s.embedded(d("100"), d("1.69809")), "0");
    assertEquals(0, d("1.1").compareTo(Al2DefaultValueService.markupFactor(2026)));
    assertEquals(0, d("1.2").compareTo(Al2DefaultValueService.markupFactor(2027)));
    assertEquals(0, d("1.3").compareTo(Al2DefaultValueService.markupFactor(2031)));
    assertEquals("AL2_E_PERIOD", assertThrows(Al2CalculationException.class,
        () -> Al2DefaultValueService.markupFactor(2025)).getCode());
  }
}
