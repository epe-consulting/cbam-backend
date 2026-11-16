package com.cbam.backend.ironsteel.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.cbam.backend.defaultvalue.service.CbamDefaultValueService;
import com.cbam.backend.defaultvalue.service.DefaultValueResult;
import com.cbam.backend.ironsteel.model.DefaultPathResult;
import com.cbam.backend.ironsteel.model.FuelStream;
import com.cbam.backend.ironsteel.model.MassBalanceStream;
import com.cbam.backend.ironsteel.model.PrecursorInput;
import com.cbam.backend.ironsteel.model.ProductionProcess;
import com.cbam.backend.ironsteel.model.SeeResult;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class SteelCalculationServiceTest {

  private final CbamDefaultValueService defaults = mock(CbamDefaultValueService.class);
  private final SteelCountryService countries = mock(SteelCountryService.class);
  private final SteelCalculationService calc = new SteelCalculationService(defaults, countries);

  private static BigDecimal dec(String v) {
    return new BigDecimal(v);
  }

  private static void assertClose(String expected, BigDecimal actual, String tolerance) {
    BigDecimal diff = dec(expected).subtract(actual).abs();
    assertTrue(diff.compareTo(dec(tolerance)) <= 0,
        () -> "expected " + expected + " +/- " + tolerance + " but was " + actual);
  }

  private static void assertExact(String expected, BigDecimal actual) {
    assertEquals(0, dec(expected).compareTo(actual),
        () -> "expected " + expected + " but was " + actual);
  }

  // Guidance-05d (iron and steel), section 4.3 Example 3, Table 4-12/4-13 (pp. 52-53):
  // natural gas 3,5 GJ/t product x 56,1 t CO2/TJ = 0,196 t CO2/t.
  @Test
  void naturalGasPerTonneOfScrews() {
    BigDecimal energyTj = dec("3.5").divide(dec("1000"));
    BigDecimal perTonne = calc.combustionEmissionsFromEnergy(energyTj, dec("56.1"));
    assertExact("0.19635", perTonne);
    assertClose("0.196", perTonne, "0.0005");
  }

  @Test
  void example3CarbonSteelScrewsWithGivenSpecificMass() {
    BigDecimal ae = calc.combustionEmissionsFromEnergy(dec("0.0035"), dec("56.1"));
    ProductionProcess p = new ProductionProcess("Carbon steel screws and nuts",
        ae.multiply(dec("17000")), dec("17000"),
        List.of(PrecursorInput.purchasedSpecific("Carbon steel", dec("1.176"), dec("1.567"),
            "South Korea")));
    SeeResult r = calc.specificEmbeddedEmissions(p);
    assertClose("2.039", r.specificEmbeddedEmissions(), "0.0005");
    // unrounded formula value with the guidance's rounded m_i 1,176
    assertClose("2.039142", r.specificEmbeddedEmissions(), "0.0000005");
    assertClose("0.196", r.specificAttributedEmissions(), "0.0005");
  }

  @Test
  void example3BothProductsFromMonitoredQuantities() {
    BigDecimal aePerT = calc.combustionEmissionsFromEnergy(dec("0.0035"), dec("56.1"));
    // Carbon steel: AL 17 000 t, consumed 20 000 t rods (m_i = 1,176), SEE_i 1,567
    ProductionProcess carbon = new ProductionProcess("carbon", aePerT.multiply(dec("17000")),
        dec("17000"),
        List.of(PrecursorInput.purchased("Carbon steel", dec("20000"), dec("1.567"), "X")));
    assertClose("1.176", calc.specificMassConsumption(dec("20000"), dec("17000")), "0.0005");
    assertClose("1.220", calc.specificMassConsumption(dec("10000"), dec("8200")), "0.0005");
    assertClose("2.039", calc.specificEmbeddedEmissions(carbon).specificEmbeddedEmissions(),
        "0.001");
    // spec T3: unrounded SEE 2,03988 (guidance prints rounded sum 2,039)
    assertClose("2.03988", calc.specificEmbeddedEmissions(carbon).specificEmbeddedEmissions(),
        "0.000005");
    // High alloy: AL 8 200 t, consumed 10 000 t rods (m_i = 1,220), SEE_i 1,783
    ProductionProcess alloy = new ProductionProcess("alloy", aePerT.multiply(dec("8200")),
        dec("8200"),
        List.of(PrecursorInput.purchased("High alloy", dec("10000"), dec("1.783"), "X")));
    assertClose("2.371", calc.specificEmbeddedEmissions(alloy).specificEmbeddedEmissions(),
        "0.001");
    SeeResult a = calc.specificEmbeddedEmissions(alloy);
    assertClose("17830", a.precursorEmbeddedEmissions(), "0.000001");
  }

  @Test
  void recursivePrecursorsAndZeroRatedOrigin() {
    when(countries.isZeroRatedOrigin("Austria")).thenReturn(true);
    // crude steel: AttrEm 1000 t, AL 500 t, pig iron 400 t at SEE 2 -> (1000 + 800) / 500 = 3.6
    ProductionProcess crude = new ProductionProcess("crude", dec("1000"), dec("500"),
        List.of(PrecursorInput.purchased("pig iron", dec("400"), dec("2"), "X")));
    // product: AttrEm 100, AL 100, crude 110 t (recursive) + 50 t EU-origin (zero)
    ProductionProcess product = new ProductionProcess("product", dec("100"), dec("100"),
        List.of(PrecursorInput.fromProcess("crude", dec("110"), crude),
            PrecursorInput.purchased("EU crude", dec("50"), dec("9"), "Austria")));
    SeeResult r = calc.specificEmbeddedEmissions(product);
    assertExact("3.6", calc.specificEmbeddedEmissions(crude).specificEmbeddedEmissions());
    assertExact("396", r.precursorEmbeddedEmissions());
    assertExact("4.96", r.specificEmbeddedEmissions());
    assertExact("1", r.specificAttributedEmissions());
    assertExact("496", r.embeddedEmissions());
  }

  @Test
  void combustionStandardMethod() {
    // 100 t natural gas, NCV 48,0 TJ/Gg (= 0,048 TJ/t), EF 56,1 t CO2/TJ (2025/2547 Annex II G T1)
    BigDecimal ncv = calc.ncvTjPerGgToTjPerTonne(dec("48.0"));
    assertExact("0.048", ncv);
    assertExact("269.28", calc.combustionEmissions(FuelStream.of(dec("100"), ncv, dec("56.1"))));
    // OF 0.99 and 20 % biomass
    assertExact("213.26976", calc.combustionEmissions(
        new FuelStream(dec("100"), ncv, dec("56.1"), dec("0.99"), dec("0.2"))));
    assertExact("538.56", calc.combustionEmissions(List.of(
        FuelStream.of(dec("100"), ncv, dec("56.1")), FuelStream.of(dec("100"), ncv, dec("56.1")))));
  }

  @Test
  void massBalanceOutputsAreNegative() {
    MassBalanceStream coke = MassBalanceStream.input(dec("100"), dec("0.8"));
    MassBalanceStream steel = MassBalanceStream.output(dec("1000"), dec("0.0109"));
    assertExact("293.12", calc.massBalanceEmissions(coke));
    assertExact("-39.9376", calc.massBalanceEmissions(steel));
    assertExact("253.1824", calc.massBalanceEmissions(List.of(coke, steel)));
    assertExact("1", calc.carbonContentFromEfPerTonne(dec("3.664")));
    assertExact("1", calc.carbonContentFromEfPerTj(dec("36.64"), dec("0.1")));
  }

  @Test
  void carbonatesAndProcessMaterials() {
    // CaCO3 0,440 t CO2/t (2025/2547 Annex II G Table 3)
    assertExact("44", calc.carbonateEmissions(dec("100"), dec("0.440")));
    assertExact("22", calc.processEmissions(dec("100"), dec("0.440"), dec("0.5")));
  }

  @Test
  void attributedEmissionsEquation55() {
    assertExact("80", calc.attributedDirectEmissions(dec("100"), dec("10"), dec("5"), dec("2"),
        dec("7"), dec("20")));
    assertExact("0", calc.attributedDirectEmissions(dec("10"), null, null, null, null, dec("20")));
    assertExact("1.122", calc.wasteGasImportCorrection(dec("10"), dec("2"), dec("0.0561")));
    assertExact("0.748374",
        calc.wasteGasExportCorrection(dec("10"), dec("2"), dec("0.0561"), null));
    assertExact("50", calc.heatImportEmissions(dec("0.5"), dec("100")));
  }

  @Test
  void defaultPathUsesValueOfReportingYear() {
    DefaultValueResult dv = new DefaultValueResult("72081000", "7208", "Bosnia and Herzegovina",
        "Bosnia and Herzegovina", false, 2026, dec("2.290"), null, dec("2.290"), dec("2.519"),
        "(C)", "2025/2621 Annex I");
    when(defaults.getDefault("72081000", "Bosnia and Herzegovina", 2026))
        .thenReturn(Optional.of(dv));
    DefaultPathResult r = calc.defaultPath(dec("10"), "72081000", "Bosnia and Herzegovina", 2026)
        .orElseThrow();
    assertExact("25.19", r.embeddedEmissions());
    assertExact("229", calc.defaultPathEmissions(dec("100"), dec("2.29")));
  }

  @Test
  void directAndIndirectSplitAndSinterCarryOver() {
    // 2547 Eq. 56: 30 000 MWh x 0,734 (2621 Annex II, BiH p. 2350) = 22 020 t
    BigDecimal indir = calc.indirectEmissions(dec("30000"), dec("0.734"));
    assertExact("22020", indir);
    ProductionProcess sinter = new ProductionProcess("sinter", dec("194870"), indir,
        dec("1000000"), List.of());
    ProductionProcess pig = new ProductionProcess("pig", dec("1184827.68"), BigDecimal.ZERO,
        dec("700000"), List.of(PrecursorInput.fromProcess("sinter", dec("1000000"), sinter)));
    SeeResult r = calc.specificEmbeddedEmissions(pig);
    assertClose("1.97100", r.seeDirect(), "0.000005");
    assertClose("0.03146", r.seeIndirect(), "0.000005");
  }

  @Test
  void heatEfHelpers() {
    assertExact("62.333333333333333333", calc.heatEfStandard(dec("56.1")));
    assertExact("62.333333333333333333", calc.heatEfFromFuelMix(dec("56.1"), dec("0.9")));
    // F_heat = (0.5/0.55)/(0.5/0.55 + 0.3/0.25) = 0.43103...; EF = 100 x F / 50
    assertClose("0.862069", calc.heatEfFromChp(dec("100"), dec("50"), dec("30"), dec("100"),
        null, null), "0.000001");
    assertThrows(SteelCalculationException.class,
        () -> calc.heatEfFromFuelMix(dec("56.1"), dec("1.5")));
  }

  @Test
  void rejectsInvalidInput() {
    assertThrows(IllegalArgumentException.class, () -> calc.specificEmbeddedEmissions(
        new ProductionProcess("x", dec("1"), BigDecimal.ZERO, List.of())));
    assertThrows(IllegalArgumentException.class, () -> calc.specificEmbeddedEmissions(
        new ProductionProcess("x", dec("1"), dec("1"),
            List.of(PrecursorInput.purchased("no see", dec("1"), null, "X")))));
  }
}
