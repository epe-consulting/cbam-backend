package com.cbam.backend.calculation_result.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cbam.backend.anode_effect.persistence.entity.AnodeEffectFrequency;
import com.cbam.backend.anode_effect.persistence.entity.AnodeEffectOvervoltage;
import com.cbam.backend.anode_effect.repository.AnodeEffectFrequencyRepository;
import com.cbam.backend.anode_effect.repository.AnodeEffectOvervoltageRepository;
import com.cbam.backend.calculation.persistence.entity.Calculation;
import com.cbam.backend.calculation.service.CalculationService;
import com.cbam.backend.calculation_answer.persistence.entity.CalculationAnswer;
import com.cbam.backend.calculation_answer.repository.CalculationAnswerRepository;
import com.cbam.backend.calculation_formula.persistence.entity.CalculationFormula;
import com.cbam.backend.calculation_formula.persistence.entity.CalculationFormulaInput;
import com.cbam.backend.calculation_formula.repository.CalculationFormulaRepository;
import com.cbam.backend.calculation_result.persistence.entity.CalculationResult;
import com.cbam.backend.calculation_result.persistence.entity.CalculationResultItem;
import com.cbam.backend.calculation_result.repository.CalculationResultRepository;
import com.cbam.backend.company.persistence.entity.Companies;
import com.cbam.backend.emissions.persistence.entity.Denominator;
import com.cbam.backend.emissions.persistence.entity.EmissionFactor;
import com.cbam.backend.emissions.persistence.entity.EmissionFactorValue;
import com.cbam.backend.emissions.persistence.entity.Nominator;
import com.cbam.backend.emissions.repository.EmissionFactorRepository;
import com.cbam.backend.ironsteel.service.SteelResultCalculator;
import com.cbam.backend.question.persistence.entity.Question;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import web.dto.response.CalculationResultResponse;

/**
 * Golden tests pinning the aluminium results of {@link CalculationResultService}.
 *
 * <p>The expected numbers were first captured from the service BEFORE the steel sector
 * groundwork was added. Apart from the change below they must not change: any other diff
 * means aluminium behaviour changed.
 *
 * <p>2026-11-17, approved by the user: unit normalisation (post/content/026, pre/037). All
 * aluminium emissions items and the total are now in t CO2e. Before, fuel / electricity /
 * flue gas / embedded / PFC items were kg CO2e and were summed with t CO2 items (anodes,
 * Söderberg paste, direct+indirect). The expected values were restated by recomputation:
 * kg-based items / 1000; flue gas = t × Table 3 factor (IR 2025/2547 Annex II G, p. 63); PFC per
 * IR 2025/2547 Annex II B.7.1-B.7.3, Eq. 21-26 (GWP Annex II G Table 6, p. 64). Anode /
 * Söderberg / direct+indirect values are unchanged. Steel totals are unchanged.
 * Formula expressions mirror the seeded rows in post/content/010, 015, pre/030 as updated by
 * post/content/026 (see {@link FormulaUnitMigrationTest}).
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AluminiumGoldenResultTest {

  private static final long CALC_ID = 42L;

  @Mock
  private CalculationResultRepository resultRepository;
  @Mock
  private CalculationFormulaRepository formulaRepository;
  @Mock
  private CalculationAnswerRepository answerRepository;
  @Mock
  private EmissionFactorRepository emissionFactorRepository;
  @Mock
  private AnodeEffectFrequencyRepository aeFreqRepository;
  @Mock
  private AnodeEffectOvervoltageRepository aeOvervoltageRepository;
  @Mock
  private CalculationService calculationService;
  @Mock
  private SteelResultCalculator steelResultCalculator;
  @Spy
  private ObjectMapper objectMapper = new ObjectMapper();

  @InjectMocks
  private CalculationResultService service;

  private final Map<String, Question> questions = new HashMap<>();
  private final List<CalculationAnswer> answers = new ArrayList<>();
  private final List<CalculationFormula> formulas = new ArrayList<>();
  private long nextQuestionId = 1;
  private long nextAnswerId = 1000;
  private long nextFormulaId = 1;
  private Calculation calculation;

  @BeforeEach
  void setUp() {
    Companies company = new Companies();
    company.setCountry("Bosnia and Herzegovina");
    calculation = new Calculation();
    calculation.setId(CALC_ID);
    calculation.setCompany(company);
    when(calculationService.getById(CALC_ID)).thenReturn(calculation);
    when(resultRepository.findByCalculation_Id(CALC_ID)).thenReturn(Optional.empty());
    when(resultRepository.save(any(CalculationResult.class)))
        .thenAnswer(inv -> inv.getArgument(0));
    when(answerRepository.findByCalculation_IdOrderByIdAsc(CALC_ID)).thenReturn(answers);
    when(formulaRepository.findByIsActiveTrue()).thenReturn(formulas);
    answer("CBAM_PRODUCT_CATEGORY", "PRODUCT_INFO", "Aluminium");
    answer("CBAM_REPORTING_PERIOD_FROM", "PRODUCT_INFO", "2026-01-01");
  }

  @Test
  void answerSetA_fuelAnodesGridPrecursors() {
    formula("FUEL_COMBUSTION_EMISSIONS", FormulaUnitMigrationTest.EF_PER_UNIT, null, "FUEL_INPUT");
    answerWithEf("FUEL_QTY", "FUEL_INPUT", "1000", "0.2");
    answerWithEf("FUEL_QTY", "FUEL_INPUT", "500", "2.5");

    formula("ALU_ANODE_PREBAKED_WITH_CARBON", "{QTY} * ({CARBON_PCT} / 100) * (44 / 12)",
        "ALUMINIUM", "ALU_ANODES_INPUT", "QTY", "ALU_ANODES_QTY", "CARBON_PCT",
        "ALU_ANODE_CARBON_PERCENT");
    formula("ALU_ANODE_PREBAKED_DEFAULT", "{QTY} * (44 / 12) * 0.99", "ALUMINIUM",
        "ALU_ANODES_INPUT", "QTY", "ALU_ANODES_QTY");
    answer("ALU_HAS_CARBON_PERCENT", "ALU_ANODES_INPUT", "YES");
    answer("ALU_ANODES_QTY", "ALU_ANODES_INPUT", "1000");
    answer("ALU_ANODE_CARBON_PERCENT", "ALU_ANODES_INPUT", "90");

    formula("ALU_GRID_ELECTRICITY_EMISSIONS", FormulaUnitMigrationTest.EF_PER_UNIT, "ALUMINIUM",
        "ALU_GRID_CONSUMPTION", "QTY", "ALU_GRID_CONSUMPTION_AMOUNT");
    answer("ALU_GRID_CONSUMPTION_AMOUNT", "ALU_GRID_CONSUMPTION", "10000");
    when(emissionFactorRepository.findByCountryAndYear("Bosnia and Herzegovina", 2025))
        .thenReturn(List.of(ef("0.9")));

    formula("ALU_PRECURSOR_EMBEDDED_EMISSIONS", FormulaUnitMigrationTest.KG_EMBEDDED, "ALUMINIUM",
        "ALU_PRODUCTS_PRECURSORS");
    answer("ALU_PRECURSOR_ENTRY", "ALU_PRODUCTS_PRECURSORS",
        "{\"kolicina\":\"100\",\"emisije_poznate\":\"YES\",\"ugradjene_emisije\":\"8.5\"}");
    answer("ALU_PRECURSOR_ENTRY", "ALU_PRODUCTS_PRECURSORS",
        "{\"kolicina\":\"50\",\"emisije_poznate\":\"NO\"}");

    CalculationResult result = service.computeAndStore(CALC_ID);

    // Report year = year of the reporting period (2026-01-01); factor rows are still looked up for
    // their data year 2025 (see the grid EF stub above), so the emission values are unchanged.
    assertEquals(2026, result.getReportYear());
    // 1000 × 0.2 / 1000 + 500 × 2.5 / 1000 (was 1450 kg)
    assertSum(result, "FUEL_COMBUSTION_EMISSIONS", "1.45");
    // 1000 t × 0.90 × 44/12 (unchanged, already t CO2)
    assertSum(result, "ALU_ANODE_PREBAKED_WITH_CARBON", "3300");
    assertSum(result, "ALU_ANODE_PREBAKED_DEFAULT", "0");
    // 10 000 kWh × 0.9 kgCO2e/kWh / 1000 (was 9000 kg)
    assertSum(result, "ALU_GRID_ELECTRICITY_EMISSIONS", "9");
    // 100 kg × 8.5 / 1000 + 50 kg × 10.49 / 1000 (was 1374.5 kg)
    assertSum(result, "ALU_PRECURSOR_EMBEDDED_EMISSIONS", "1.3745");
    assertEquals(6, result.getItems().size());
    assertAllItemsTco2e(result);
    // 1.45 + 3300 + 9 + 1.3745 (was 15124.5 mixed kg / t)
    assertDecimal("3311.8245", result.getTotalEmissions());
  }

  @Test
  void answerSetB_flueGasPfcExternalDirectIndirect() {
    // Since post-024 each flue gas formula has its own quantity question.
    flueGasFormulas();
    answer("ALU_FLUE_GAS_TREATMENT", "ALU_FLUE_GAS_TREATMENT", "SODA_ASH");
    answer("ALU_FLUE_GAS_SODA_ASH_QTY", "ALU_FLUE_GAS_TREATMENT", "2");
    answer("ALU_FLUE_GAS_TREATMENT", "ALU_FLUE_GAS_TREATMENT", "LIMESTONE");
    answer("ALU_FLUE_GAS_LIMESTONE_QTY", "ALU_FLUE_GAS_TREATMENT", "3");

    // Since post-027 only direct emissions (indirect question removed): Guidance 05e pp. 8-9, p. 26.
    formula("ALU_DIRECT_INDIRECT_SUM", "{DIRECT}", "ALUMINIUM",
        "ALU_EMISSIONS_INPUT", "DIRECT", "ALU_TOTAL_DIRECT_EMISSIONS");
    answer("ALU_TOTAL_DIRECT_EMISSIONS", "ALU_EMISSIONS_INPUT", "1.5");

    formula("ALU_PFC_ANODE_EFFECT_FREQUENCY", FormulaUnitMigrationTest.PFC_METHOD_A, "ALUMINIUM",
        "ALU_PFC_METHOD_A", "FREQ", "ALU_AE_FREQUENCY", "DURATION", "ALU_AE_AVG_DURATION",
        "QTY_ALU", "ALU_PRIMARY_AL_QTY", "SEF_CF4", "ALU_CELL_TECHNOLOGY", "FC2F6",
        "ALU_CELL_TECHNOLOGY");
    answer("ALU_AE_FREQUENCY", "ALU_PFC_METHOD_A", "0.5");
    answer("ALU_AE_AVG_DURATION", "ALU_PFC_METHOD_A", "2");
    answer("ALU_PRIMARY_AL_QTY", "ALU_PFC_METHOD_A", "1000");
    answer("ALU_CELL_TECHNOLOGY", "ALU_PFC_METHOD_A", "CWPB");
    AnodeEffectFrequency freq = new AnodeEffectFrequency();
    freq.setTechnologyCode("CWPB");
    freq.setSefCf4(new BigDecimal("0.143"));
    freq.setFc2f6(new BigDecimal("0.121"));
    when(aeFreqRepository.findByTechnologyCode("CWPB")).thenReturn(Optional.of(freq));

    formula("ALU_EXTERNAL_UNWROUGHT_EMBEDDED_EMISSIONS", FormulaUnitMigrationTest.KG_EMBEDDED,
        "ALUMINIUM",
        "ALU_EXTERNAL_UNWROUGHT");
    formula("ALU_EXTERNAL_EMBEDDED_DEFAULT", FormulaUnitMigrationTest.EXTERNAL_DEFAULT, "ALUMINIUM",
        "ALU_EXTERNAL_PURCHASED_QTY", "QTY", "ALU_EXTERNAL_PURCHASED_QTY");
    answer("ALU_EXTERNAL_EMBEDDED_DATA", "ALU_EXTERNAL_DATA", "NO");
    answer("ALU_EXTERNAL_PURCHASED_QTY", "ALU_EXTERNAL_PURCHASED_QTY", "999");
    answer("ALU_EXTERNAL_UNWROUGHT_ENTRY", "ALU_EXTERNAL_UNWROUGHT",
        "{\"kolicina\":\"10\",\"clanica_eu\":\"EU_MEMBER\"}");
    answer("ALU_EXTERNAL_UNWROUGHT_ENTRY", "ALU_EXTERNAL_UNWROUGHT",
        "{\"kolicina\":\"20\",\"emisije_poznate\":\"YES\",\"ugradjene_emisije\":\"3\"}");

    CalculationResult result = service.computeAndStore(CALC_ID);

    // 2 t × 0.415 and 3 t × 0.440 (IR 2025/2547 Annex II G Table 3, p. 63; was 830 / 1320 kg)
    assertSum(result, "ALU_FLUE_GAS_SODA_ASH", "0.83");
    assertSum(result, "ALU_FLUE_GAS_LIMESTONE", "1.32");
    // user-entered direct t CO2e only (indirect not included for aluminium, post-027)
    assertSum(result, "ALU_DIRECT_INDIRECT_SUM", "1.5");
    // Eq. 21-26: AEM 1; CF4 0.143 t; C2F6 0.017303 t; 0.143 × 6630 + 0.017303 × 11100
    assertSum(result, "ALU_PFC_ANODE_EFFECT_FREQUENCY", "1140.1533");
    // EU row counts as zero (IR 2025/2547 Annex III B, p. 72; was 10 kg × 10.49 / 1000) + 20 kg × 3 / 1000
    assertSum(result, "ALU_EXTERNAL_UNWROUGHT_EMBEDDED_EMISSIONS", "0.06");
    assertSum(result, "ALU_EXTERNAL_EMBEDDED_DEFAULT", "0");
    assertEquals(6, result.getItems().size());
    assertAllItemsTco2e(result);
    // 0.83 + 1.32 + 1.5 + 1140.1533 + 0.06 (was 1143.9682 with the EU row at 10.49)
    assertDecimal("1143.8633", result.getTotalEmissions());
  }

  @Test
  void externalUnwrought_euAndAnnexIIIOriginsCountAsZero() {
    // IR 2025/2547 Annex III, point B (p. 72): precursor from the Union or from a country of
    // Annex III point 1 to Reg. 2023/956 (Iceland, Liechtenstein, Norway, Switzerland, ...) = 0.
    formula("ALU_EXTERNAL_UNWROUGHT_EMBEDDED_EMISSIONS", FormulaUnitMigrationTest.KG_EMBEDDED,
        "ALUMINIUM", "ALU_EXTERNAL_UNWROUGHT");
    answer("ALU_EXTERNAL_UNWROUGHT_ENTRY", "ALU_EXTERNAL_UNWROUGHT",
        "{\"drzava\":\"Germany\",\"kolicina\":\"1000\",\"clanica_eu\":\"EU_MEMBER\"}");
    answer("ALU_EXTERNAL_UNWROUGHT_ENTRY", "ALU_EXTERNAL_UNWROUGHT",
        "{\"drzava\":\"Norway\",\"kolicina\":\"1000\",\"clanica_eu\":\"NON_EU_MEMBER\",\"emisije_poznate\":\"YES\",\"ugradjene_emisije\":\"5\"}");
    answer("ALU_EXTERNAL_UNWROUGHT_ENTRY", "ALU_EXTERNAL_UNWROUGHT",
        "{\"drzava\":\"Switzerland\",\"kolicina\":\"1000\",\"clanica_eu\":\"NON_EU_MEMBER\",\"emisije_poznate\":\"NO\"}");
    // non-EU, emissions known: 1000 kg × 2 / 1000 = 2 t
    answer("ALU_EXTERNAL_UNWROUGHT_ENTRY", "ALU_EXTERNAL_UNWROUGHT",
        "{\"drzava\":\"Serbia\",\"kolicina\":\"1000\",\"clanica_eu\":\"NON_EU_MEMBER\",\"emisije_poznate\":\"YES\",\"ugradjene_emisije\":\"2\"}");
    // non-EU, emissions unknown: existing default 10.49 (unsourced, OPEN_QUESTIONS.md) -> 10.49 t
    answer("ALU_EXTERNAL_UNWROUGHT_ENTRY", "ALU_EXTERNAL_UNWROUGHT",
        "{\"drzava\":\"Serbia\",\"kolicina\":\"1000\",\"clanica_eu\":\"NON_EU_MEMBER\",\"emisije_poznate\":\"NO\"}");

    CalculationResult result = service.computeAndStore(CALC_ID);

    List<BigDecimal> values = result.getItems().stream()
        .filter(i -> "ALU_EXTERNAL_UNWROUGHT_EMBEDDED_EMISSIONS".equals(i.getFormulaCode()))
        .map(CalculationResultItem::getResultValue)
        .toList();
    assertEquals(5, values.size());
    assertDecimal("0", values.get(0));     // Germany (EU)
    assertDecimal("0", values.get(1));     // Norway, even with an entered value
    assertDecimal("0", values.get(2));     // Switzerland
    assertDecimal("2", values.get(3));     // Serbia, known
    assertDecimal("10.49", values.get(4)); // Serbia, unknown
    assertDecimal("12.49", result.getTotalEmissions());
  }

  @Test
  void zeroOriginRule() {
    assertTrue(CalculationResultService.isZeroEmbeddedOrigin("EU_MEMBER", "Germany"));
    assertTrue(CalculationResultService.isZeroEmbeddedOrigin("NON_EU_MEMBER", " norway "));
    assertTrue(CalculationResultService.isZeroEmbeddedOrigin(null, "Liechtenstein"));
    assertTrue(CalculationResultService.isZeroEmbeddedOrigin(null, "Iceland"));
    assertFalse(CalculationResultService.isZeroEmbeddedOrigin("NON_EU_MEMBER", "Serbia"));
    assertFalse(CalculationResultService.isZeroEmbeddedOrigin(null, null));
  }

  @Test
  void flueGas_allCarbonatesOfTable3() {
    // post/content/045: every carbonate of IR 2025/2547 Annex II, Section G, Table 3 (p. 63),
    // Method A per B.9.1.1 (p. 49). The sources have no worked example for aluminium flue gas,
    // so the expected values are quantity × Table 3 factor (see OPEN_QUESTIONS.md).
    flueGasFormulas();
    FlueGasCarbonatesMigrationTest.EXPRESSIONS.forEach((code, expr) -> formula(code, expr, "ALUMINIUM",
        "ALU_FLUE_GAS_TREATMENT", "QTY", FlueGasCarbonatesMigrationTest.QUANTITY_QUESTIONS.get(code)));
    answer("ALU_FLUE_GAS_TREATMENT", "ALU_FLUE_GAS_TREATMENT", "CARBONATES");
    answer("ALU_FLUE_GAS_SODA_ASH_QTY", "ALU_FLUE_GAS_TREATMENT", "2");
    answer("ALU_FLUE_GAS_LIMESTONE_QTY", "ALU_FLUE_GAS_TREATMENT", "3");
    answer("ALU_FLUE_GAS_MGCO3_QTY", "ALU_FLUE_GAS_TREATMENT", "1");
    answer("ALU_FLUE_GAS_BACO3_QTY", "ALU_FLUE_GAS_TREATMENT", "1");
    answer("ALU_FLUE_GAS_LI2CO3_QTY", "ALU_FLUE_GAS_TREATMENT", "1");
    answer("ALU_FLUE_GAS_K2CO3_QTY", "ALU_FLUE_GAS_TREATMENT", "1");
    answer("ALU_FLUE_GAS_SRCO3_QTY", "ALU_FLUE_GAS_TREATMENT", "1");
    answer("ALU_FLUE_GAS_NAHCO3_QTY", "ALU_FLUE_GAS_TREATMENT", "1");
    answer("ALU_FLUE_GAS_FECO3_QTY", "ALU_FLUE_GAS_TREATMENT", "2.5");

    CalculationResult result = service.computeAndStore(CALC_ID);

    // soda ash and limestone unchanged: 2 × 0.415, 3 × 0.440
    assertSum(result, "ALU_FLUE_GAS_SODA_ASH", "0.83");
    assertSum(result, "ALU_FLUE_GAS_LIMESTONE", "1.32");
    // 1 t each × Table 3 factor
    assertSum(result, "ALU_FLUE_GAS_MGCO3", "0.522");
    assertSum(result, "ALU_FLUE_GAS_BACO3", "0.223");
    assertSum(result, "ALU_FLUE_GAS_LI2CO3", "0.596");
    assertSum(result, "ALU_FLUE_GAS_K2CO3", "0.318");
    assertSum(result, "ALU_FLUE_GAS_SRCO3", "0.298");
    assertSum(result, "ALU_FLUE_GAS_NAHCO3", "0.524");
    // 2.5 t × 0.380
    assertSum(result, "ALU_FLUE_GAS_FECO3", "0.95");
    assertEquals(9, result.getItems().size());
    assertAllItemsTco2e(result);
    // 0.83 + 1.32 + 0.522 + 0.223 + 0.596 + 0.318 + 0.298 + 0.524 + 0.95
    assertDecimal("5.581", result.getTotalEmissions());
  }

  @Test
  void flueGas_unansweredCarbonatesGiveNoItems() {
    // Only soda ash answered: the 7 new formulas produce nothing (old calculations unchanged).
    flueGasFormulas();
    FlueGasCarbonatesMigrationTest.EXPRESSIONS.forEach((code, expr) -> formula(code, expr, "ALUMINIUM",
        "ALU_FLUE_GAS_TREATMENT", "QTY", FlueGasCarbonatesMigrationTest.QUANTITY_QUESTIONS.get(code)));
    answer("ALU_FLUE_GAS_TREATMENT", "ALU_FLUE_GAS_TREATMENT", "SODA_ASH");
    answer("ALU_FLUE_GAS_SODA_ASH_QTY", "ALU_FLUE_GAS_TREATMENT", "2");

    CalculationResult result = service.computeAndStore(CALC_ID);

    assertSum(result, "ALU_FLUE_GAS_SODA_ASH", "0.83");
    assertEquals(1, result.getItems().size());
    assertDecimal("0.83", result.getTotalEmissions());
  }

  @Test
  void answerSetC_ownPlantAndSoderbergDefault() {
    formula("ALU_OWN_PLANT_ELECTRICITY_EMISSIONS", FormulaUnitMigrationTest.EF_PER_UNIT, "ALUMINIUM",
        "ALU_OWN_PLANT_CONSUMPTION", "QTY", "ALU_OWN_PLANT_CONSUMPTION_AMOUNT", "EF_VALUE",
        "ALU_OWN_PLANT_FUEL_TYPE");
    answer("ALU_OWN_PLANT_FUEL_TYPE", "ALU_OWN_PLANT_CONSUMPTION", "NATURAL_GAS");
    answer("ALU_OWN_PLANT_CONSUMPTION_AMOUNT", "ALU_OWN_PLANT_CONSUMPTION", "1000");
    answer("ALU_OWN_PLANT_FUEL_TYPE", "ALU_OWN_PLANT_CONSUMPTION", "RENEWABLES");
    answer("ALU_OWN_PLANT_CONSUMPTION_AMOUNT", "ALU_OWN_PLANT_CONSUMPTION", "500");
    when(emissionFactorRepository.findByFuelNameAndYear("Natural gas", 2025))
        .thenReturn(Optional.of(ef("0.18")));

    formula("ALU_ANODE_SODERBERG_DEFAULT", "{QTY} * (44 / 12) * 0.85", "ALUMINIUM",
        "ALU_ANODES_SODERBERG", "QTY", "ALU_SODERBERG_PASTE_QTY");
    formula("ALU_ANODE_SODERBERG_WITH_CARBON", "{QTY} * ({CARBON_PCT} / 100) * (44 / 12)",
        "ALUMINIUM", "ALU_ANODES_SODERBERG", "QTY", "ALU_SODERBERG_PASTE_QTY", "CARBON_PCT",
        "ALU_SODERBERG_CARBON_PERCENT");
    answer("ALU_SODERBERG_HAS_CARBON_PERCENT", "ALU_ANODES_SODERBERG", "NO");
    answer("ALU_SODERBERG_PASTE_QTY", "ALU_ANODES_SODERBERG", "100");

    CalculationResult result = service.computeAndStore(CALC_ID);

    // 1000 kWh × 0.18 / 1000 + renewables 0 (was 180 kg)
    assertSum(result, "ALU_OWN_PLANT_ELECTRICITY_EMISSIONS", "0.18");
    // 100 t × 44/12 × 0.85 (unchanged)
    assertSum(result, "ALU_ANODE_SODERBERG_DEFAULT", "311.66666667");
    assertSum(result, "ALU_ANODE_SODERBERG_WITH_CARBON", "0");
    assertEquals(3, result.getItems().size());
    assertAllItemsTco2e(result);
    // 0.18 + 311.66666667 (was 491.66666667)
    assertDecimal("311.84666667", result.getTotalEmissions());
  }

  @Test
  void aluminiumCalculation_doesNotRunSteelFormulas() {
    formula("FUEL_COMBUSTION_EMISSIONS", FormulaUnitMigrationTest.EF_PER_UNIT, null, "FUEL_INPUT");
    answerWithEf("FUEL_QTY", "FUEL_INPUT", "1000", "0.2");
    formula("IS_TEST_ONLY", "{QTY} * 1000", "IRON_AND_STEEL", "IS_STEP", "QTY", "IS_QTY");
    answer("IS_QTY", "IS_STEP", "5");

    CalculationResult result = service.computeAndStore(CALC_ID);

    assertSum(result, "IS_TEST_ONLY", "0");
    // 1000 × 0.2 kgCO2e / 1000 (was 200 kg)
    assertDecimal("0.2", result.getTotalEmissions());
    verify(formulaRepository, never()).findByFlowCodeAndIsActiveTrue("IRON_AND_STEEL");
  }

  @Test
  void steelCalculation_usesSteelCalculatorAndItsTotalAndYear() {
    answers.clear();
    answer("CBAM_PRODUCT_CATEGORY", "PRODUCT_INFO", "Iron and Steel");
    answer("CBAM_REPORTING_PERIOD_FROM", "PRODUCT_INFO", "2026-01-01");
    formula("FUEL_COMBUSTION_EMISSIONS", FormulaUnitMigrationTest.EF_PER_UNIT, null, "FUEL_INPUT");
    answerWithEf("FUEL_QTY", "FUEL_INPUT", "1000", "0.2");
    CalculationResultItem steelItem = new CalculationResultItem();
    steelItem.setFormulaCode("IS_RESULT_EMBEDDED_TOTAL");
    steelItem.setOutputCode("IS_RESULT_EMBEDDED_TOTAL");
    steelItem.setResultValue(new BigDecimal("251.9"));
    steelItem.setExpression("x");
    when(steelResultCalculator.compute(any(), any())).thenReturn(new SteelResultCalculator.Outcome(
        List.of(steelItem), List.of(Map.of("code", "IS_W_DV_FALLBACK_OTHER")),
        new BigDecimal("251.9"), 2026, false));
    when(formulaRepository.findByFlowCodeAndIsActiveTrue("IRON_AND_STEEL")).thenReturn(List.of());

    CalculationResult result = service.computeAndStore(CALC_ID);

    assertEquals(2026, result.getReportYear());
    assertEquals("COMPUTED", result.getStatus());
    assertEquals(1, result.getItems().size());
    assertSum(result, "FUEL_COMBUSTION_EMISSIONS", "0");
    // Steel total comes from SteelResultCalculator and is not touched by the unit change.
    assertDecimal("251.9", result.getTotalEmissions());
    // unit label from docs/steel-api-contract.md §4.1
    assertEquals("t CO2e", result.getItems().get(0).getUnit());
    assertEquals("[{\"code\":\"IS_W_DV_FALLBACK_OTHER\"}]", result.getWarningsJson());
    verify(formulaRepository, never()).findByIsActiveTrue();
  }

  @Test
  void steelPeriodErrorSetsStatusError() {
    answers.clear();
    answer("CBAM_PRODUCT_CATEGORY", "PRODUCT_INFO", "Iron and Steel");
    when(steelResultCalculator.compute(any(), any())).thenReturn(new SteelResultCalculator.Outcome(
        List.of(), List.of(Map.of("code", "IS_E_PERIOD", "severity", "ERROR")),
        BigDecimal.ZERO, 2025, true));
    when(formulaRepository.findByFlowCodeAndIsActiveTrue("IRON_AND_STEEL")).thenReturn(List.of());

    CalculationResult result = service.computeAndStore(CALC_ID);

    assertEquals("ERROR", result.getStatus());
    assertEquals(2025, result.getReportYear());
    assertEquals(0, result.getItems().size());
  }

  @Test
  void aluminiumResultHasNoWarnings() {
    formula("FUEL_COMBUSTION_EMISSIONS", FormulaUnitMigrationTest.EF_PER_UNIT, null, "FUEL_INPUT");
    answerWithEf("FUEL_QTY", "FUEL_INPUT", "1000", "0.2");
    CalculationResult result = service.computeAndStore(CALC_ID);
    assertEquals(null, result.getWarningsJson());
    verify(steelResultCalculator, never()).compute(any());
    verify(steelResultCalculator, never()).compute(any(), any());
  }

  // ------------------------------------------------- flue gas: soda ash + limestone (post-024)
  // Factors: IR (EU) 2025/2547 Annex II, Section G, Table 3, p. 63 (Na2CO3 0,415; CaCO3 0,440
  // t CO2/t), Method A per point B.9.1.1 (p. 49). The sources contain no worked example for
  // aluminium flue gas treatment, so the expected values are quantity [t] × factor = t CO2
  // (since post-026; before: × 1000 = kg).

  @Test
  void flueGas_bothCarbonatesInSameProcess() {
    flueGasFormulas();
    answer("ALU_FLUE_GAS_TREATMENT", "ALU_FLUE_GAS_TREATMENT", "SODA_ASH_AND_LIMESTONE");
    answer("ALU_FLUE_GAS_SODA_ASH_QTY", "ALU_FLUE_GAS_TREATMENT", "2");
    answer("ALU_FLUE_GAS_LIMESTONE_QTY", "ALU_FLUE_GAS_TREATMENT", "3");

    CalculationResult result = service.computeAndStore(CALC_ID);

    assertSum(result, "ALU_FLUE_GAS_SODA_ASH", "0.83");
    assertSum(result, "ALU_FLUE_GAS_LIMESTONE", "1.32");
    assertEquals(2, result.getItems().size());
    assertDecimal("2.15", result.getTotalEmissions());
  }

  @Test
  void flueGas_nothingOnFirstRouteThenSodaAshOnSecond() {
    flueGasFormulas();
    answer("ALU_FLUE_GAS_TREATMENT", "ALU_FLUE_GAS_TREATMENT", "NOTHING");
    answer("ALU_FLUE_GAS_TREATMENT", "ALU_FLUE_GAS_TREATMENT", "SODA_ASH");
    answer("ALU_FLUE_GAS_SODA_ASH_QTY", "ALU_FLUE_GAS_TREATMENT", "2");

    CalculationResult result = service.computeAndStore(CALC_ID);

    assertSum(result, "ALU_FLUE_GAS_SODA_ASH", "0.83");
    assertSum(result, "ALU_FLUE_GAS_LIMESTONE", "0");
    assertEquals(1, result.getItems().size());
  }

  @Test
  void flueGas_bothRoutesEachWithBothCarbonates() {
    flueGasFormulas();
    answer("ALU_FLUE_GAS_TREATMENT", "ALU_FLUE_GAS_TREATMENT", "SODA_ASH_AND_LIMESTONE");
    answer("ALU_FLUE_GAS_SODA_ASH_QTY", "ALU_FLUE_GAS_TREATMENT", "2");
    answer("ALU_FLUE_GAS_LIMESTONE_QTY", "ALU_FLUE_GAS_TREATMENT", "3");
    answer("ALU_FLUE_GAS_TREATMENT", "ALU_FLUE_GAS_TREATMENT", "SODA_ASH");
    answer("ALU_FLUE_GAS_SODA_ASH_QTY", "ALU_FLUE_GAS_TREATMENT", "1");

    CalculationResult result = service.computeAndStore(CALC_ID);

    assertSum(result, "ALU_FLUE_GAS_SODA_ASH", "1.245");
    assertSum(result, "ALU_FLUE_GAS_LIMESTONE", "1.32");
    assertEquals(3, result.getItems().size());
  }

  @Test
  void flueGas_nothingSelectedGivesNoItems() {
    flueGasFormulas();
    answer("ALU_FLUE_GAS_TREATMENT", "ALU_FLUE_GAS_TREATMENT", "NOTHING");

    CalculationResult result = service.computeAndStore(CALC_ID);

    assertEquals(0, result.getItems().size());
  }

  /**
   * Aluminium products route (post-025): flue gas treatment emissions are included
   * (IR (EU) 2025/2547 Annex I point 3.18.2) and computed like the unwrought routes.
   */
  @Test
  void flueGas_aluminiumProductsRoute() {
    flueGasFormulas();
    answer("ALU_DECLARATION_PRODUCT", "ALU_DECLARATION", "ALU_PRODUCTS");
    answer("ALU_PRODUCTS_REMAINING_FUEL_ENTRY", "ALU_PRODUCTS_REMAINING_FUEL_INPUT", "3");
    answer("ALU_FLUE_GAS_TREATMENT", "ALU_FLUE_GAS_TREATMENT", "SODA_ASH_AND_LIMESTONE");
    answer("ALU_FLUE_GAS_SODA_ASH_QTY", "ALU_FLUE_GAS_TREATMENT", "0.5");
    answer("ALU_FLUE_GAS_LIMESTONE_QTY", "ALU_FLUE_GAS_TREATMENT", "1.5");

    CalculationResult result = service.computeAndStore(CALC_ID);

    assertSum(result, "ALU_FLUE_GAS_SODA_ASH", "0.2075");
    assertSum(result, "ALU_FLUE_GAS_LIMESTONE", "0.66");
    assertEquals(2, result.getItems().size());
    assertDecimal("0.8675", result.getTotalEmissions());
  }

  // ------------------------------------------------- unit normalisation (post-026, pre-037)

  @Test
  void unit_fuel1000kWhTimes0point20Is0point2Tonnes() throws Exception {
    formula("FUEL_COMBUSTION_EMISSIONS", FormulaUnitMigrationTest.EF_PER_UNIT, null, "FUEL_INPUT");
    answerWithEf("FUEL_QTY", "FUEL_INPUT", "1000", "0.20");

    CalculationResult result = service.computeAndStore(CALC_ID);

    assertEquals(1, result.getItems().size());
    CalculationResultItem item = result.getItems().get(0);
    assertDecimal("0.2", item.getResultValue());
    assertEquals("t CO2e", item.getUnit());
    assertDecimal("0.2", result.getTotalEmissions());
    Map<?, ?> snap = objectMapper.readValue(item.getInputSnapshot(), Map.class);
    assertEquals("1000 kWh", snap.get("QTY"));
    assertEquals("0.2 kgCO2e/kWh", snap.get("EF_VALUE"));
  }

  @Test
  void unit_grid10000kWhTimes0point9Is9Tonnes() throws Exception {
    formula("ALU_GRID_ELECTRICITY_EMISSIONS", FormulaUnitMigrationTest.EF_PER_UNIT, "ALUMINIUM",
        "ALU_GRID_CONSUMPTION", "QTY", "ALU_GRID_CONSUMPTION_AMOUNT");
    answer("ALU_GRID_CONSUMPTION_AMOUNT", "ALU_GRID_CONSUMPTION", "10000");
    when(emissionFactorRepository.findByCountryAndYear("Bosnia and Herzegovina", 2025))
        .thenReturn(List.of(ef("0.9")));

    CalculationResult result = service.computeAndStore(CALC_ID);

    assertSum(result, "ALU_GRID_ELECTRICITY_EMISSIONS", "9");
    assertEquals("t CO2e", result.getItems().get(0).getUnit());
    assertDecimal("9", result.getTotalEmissions());
    Map<?, ?> snap = objectMapper.readValue(result.getItems().get(0).getInputSnapshot(), Map.class);
    assertEquals("10000 kWh", snap.get("QTY"));
    // unit built from the factor's nominator / denominator (no longer hard-coded)
    assertEquals("0.9 kgCO2e/kWh", snap.get("EF_VALUE"));
  }

  @Test
  void unit_ppaWithUserFactor() {
    formula("ALU_PPA_ELECTRICITY_EMISSIONS", FormulaUnitMigrationTest.PPA_WITH_EF, "ALUMINIUM",
        "ALU_PPA_EMISSION_FACTOR_AND_CONSUMPTION", "QTY", "ALU_PPA_EF_CONSUMPTION", "EF",
        "ALU_PPA_EF_VALUE");
    answer("ALU_PPA_EF_VALUE", "ALU_PPA_EMISSION_FACTOR_AND_CONSUMPTION", "0.5");
    answer("ALU_PPA_EF_CONSUMPTION", "ALU_PPA_EMISSION_FACTOR_AND_CONSUMPTION", "2000");

    CalculationResult result = service.computeAndStore(CALC_ID);

    // 2000 kWh × 0.5 kgCO2/kWh / 1000
    assertSum(result, "ALU_PPA_ELECTRICITY_EMISSIONS", "1");
    assertDecimal("1", result.getTotalEmissions());
  }

  @Test
  void unit_efWithOtherNominatorFailsClearly() {
    formula("FUEL_COMBUSTION_EMISSIONS", FormulaUnitMigrationTest.EF_PER_UNIT, null, "FUEL_INPUT");
    CalculationAnswer a = answer("FUEL_QTY", "FUEL_INPUT", "1000");
    a.setEmissionFactor(ef("10.012", "kWh", "L"));

    EmissionFactorUnitException ex = assertThrows(EmissionFactorUnitException.class,
        () -> service.computeAndStore(CALC_ID));
    assertTrue(ex.getMessage().contains("expected 'kgCO2e'"), ex.getMessage());
    verify(resultRepository, never()).save(any(CalculationResult.class));
  }

  @Test
  void unit_flueGasSnapshotShowsTonnes() throws Exception {
    flueGasFormulas();
    answer("ALU_FLUE_GAS_TREATMENT", "ALU_FLUE_GAS_TREATMENT", "SODA_ASH_AND_LIMESTONE");
    answer("ALU_FLUE_GAS_SODA_ASH_QTY", "ALU_FLUE_GAS_TREATMENT", "2");
    answer("ALU_FLUE_GAS_LIMESTONE_QTY", "ALU_FLUE_GAS_TREATMENT", "3");

    CalculationResult result = service.computeAndStore(CALC_ID);

    for (CalculationResultItem item : result.getItems()) {
      Map<?, ?> snap = objectMapper.readValue(item.getInputSnapshot(), Map.class);
      String expected = "ALU_FLUE_GAS_SODA_ASH".equals(item.getFormulaCode()) ? "2 t" : "3 t";
      assertEquals(expected, snap.get("QTY"));
    }
  }

  /** IR 2025/2547 Annex II B.7.1 (Eq. 21-23), B.7.3 (Eq. 26); Table 2 CWPB 0,143 / 0,121. */
  @Test
  void unit_pfcMethodA() {
    formula("ALU_PFC_ANODE_EFFECT_FREQUENCY", FormulaUnitMigrationTest.PFC_METHOD_A, "ALUMINIUM",
        "ALU_PFC_METHOD_A", "FREQ", "ALU_AE_FREQUENCY", "DURATION", "ALU_AE_AVG_DURATION",
        "QTY_ALU", "ALU_PRIMARY_AL_QTY", "SEF_CF4", "ALU_CELL_TECHNOLOGY", "FC2F6",
        "ALU_CELL_TECHNOLOGY");
    answer("ALU_AE_FREQUENCY", "ALU_PFC_METHOD_A", "0.5");
    answer("ALU_AE_AVG_DURATION", "ALU_PFC_METHOD_A", "2");
    answer("ALU_PRIMARY_AL_QTY", "ALU_PFC_METHOD_A", "1000");
    answer("ALU_CELL_TECHNOLOGY", "ALU_PFC_METHOD_A", "CWPB");
    AnodeEffectFrequency freq = new AnodeEffectFrequency();
    freq.setTechnologyCode("CWPB");
    freq.setSefCf4(new BigDecimal("0.143"));
    freq.setFc2f6(new BigDecimal("0.121"));
    when(aeFreqRepository.findByTechnologyCode("CWPB")).thenReturn(Optional.of(freq));

    CalculationResult result = service.computeAndStore(CALC_ID);

    // AEM = 0.5 × 2 = 1; CF4 = 1 × 0.143/1000 × 1000 = 0.143 t; C2F6 = 0.143 × 0.121 = 0.017303 t
    // CO2e = 0.143 × 6630 + 0.017303 × 11100 = 948.09 + 192.0633
    assertSum(result, "ALU_PFC_ANODE_EFFECT_FREQUENCY", "1140.1533");
    assertEquals("t CO2e", result.getItems().get(0).getUnit());
  }

  /** IR 2025/2547 Annex II B.7.2 (Eq. 24-25), B.7.3 (Eq. 26); Table 3 CWPB 1,16 / 0,121. */
  @Test
  void unit_pfcMethodB() {
    formula("ALU_PFC_ANODE_EFFECT_OVERVOLTAGE", FormulaUnitMigrationTest.PFC_METHOD_B, "ALUMINIUM",
        "ALU_PFC_METHOD_B", "AEO", "ALU_AEO_VALUE", "CE", "ALU_CE_CURRENT_EFFICIENCY",
        "QTY_ALU", "ALU_PRIMARY_AL_QTY_OVERVOLTAGE", "SEF_CF4", "ALU_CELL_TECHNOLOGY_OVERVOLTAGE",
        "FC2F6", "ALU_CELL_TECHNOLOGY_OVERVOLTAGE");
    answer("ALU_AEO_VALUE", "ALU_PFC_METHOD_B", "10");
    answer("ALU_CE_CURRENT_EFFICIENCY", "ALU_PFC_METHOD_B", "95");
    answer("ALU_PRIMARY_AL_QTY_OVERVOLTAGE", "ALU_PFC_METHOD_B", "1000");
    answer("ALU_CELL_TECHNOLOGY_OVERVOLTAGE", "ALU_PFC_METHOD_B", "CWPB");
    AnodeEffectOvervoltage ov = new AnodeEffectOvervoltage();
    ov.setTechnologyCode("CWPB");
    ov.setSefCf4(new BigDecimal("1.16"));
    ov.setFc2f6(new BigDecimal("0.121"));
    when(aeOvervoltageRepository.findByTechnologyCode("CWPB")).thenReturn(Optional.of(ov));

    CalculationResult result = service.computeAndStore(CALC_ID);

    // CF4 = 1.16 × (10 / 95) × 1000 × 0.001 = 0.12210526 t; C2F6 = CF4 × 0.121 = 0.01477474 t
    // CO2e = CF4 × 6630 + C2F6 × 11100 = 973.55747368 t
    BigDecimal pfc = result.getItems().get(0).getResultValue();
    assertTrue(pfc.subtract(new BigDecimal("973.557473684")).abs()
        .compareTo(new BigDecimal("0.000001")) < 0, pfc.toPlainString());
    assertEquals("t CO2e", result.getItems().get(0).getUnit());
  }

  @Test
  void unit_secondaryAndExternalEmbedded() {
    formula("ALU_SECONDARY_EMBEDDED_WITH_VALUE", FormulaUnitMigrationTest.T_EMBEDDED, "ALUMINIUM",
        "ALU_SECONDARY_EMBEDDED_EMISSIONS_VALUE", "QTY", "ALU_SECONDARY_UNWROUGHT_QTY",
        "EMBEDDED_EF", "ALU_SECONDARY_EMBEDDED_EMISSIONS_VALUE");
    answer("ALU_SECONDARY_UNWROUGHT_QTY", "ALU_SECONDARY_UNWROUGHT_QTY", "2");
    answer("ALU_SECONDARY_EMBEDDED_EMISSIONS", "ALU_SECONDARY_EMBEDDED_EMISSIONS", "YES");
    answer("ALU_SECONDARY_EMBEDDED_EMISSIONS_VALUE", "ALU_SECONDARY_EMBEDDED_EMISSIONS_VALUE", "5");
    formula("ALU_EXTERNAL_EMBEDDED_WITH_VALUE", FormulaUnitMigrationTest.KG_EMBEDDED, "ALUMINIUM",
        "ALU_EXTERNAL_PURCHASED_QTY", "QTY", "ALU_EXTERNAL_PURCHASED_QTY", "EMBEDDED_EF",
        "ALU_EXTERNAL_EMBEDDED_VALUE");
    answer("ALU_EXTERNAL_EMBEDDED_DATA", "ALU_EXTERNAL_DATA", "YES");
    answer("ALU_EXTERNAL_EMBEDDED_VALUE", "ALU_EXTERNAL_PURCHASED_QTY", "3");
    answer("ALU_EXTERNAL_PURCHASED_QTY", "ALU_EXTERNAL_PURCHASED_QTY", "1000");

    CalculationResult result = service.computeAndStore(CALC_ID);

    // 2 t × 5 kgCO2e/kg (= t/t) (was × 1000 = 10 000 kg)
    assertSum(result, "ALU_SECONDARY_EMBEDDED_WITH_VALUE", "10");
    // 1000 kg × 3 kgCO2e/kg / 1000 (was 3000 kg)
    assertSum(result, "ALU_EXTERNAL_EMBEDDED_WITH_VALUE", "3");
    assertAllItemsTco2e(result);
    assertDecimal("13", result.getTotalEmissions());
  }

  @Test
  void unit_itemOfUnknownFormulaIsNotAddedToTotal() {
    formula("FUEL_COMBUSTION_EMISSIONS", FormulaUnitMigrationTest.EF_PER_UNIT, null, "FUEL_INPUT");
    answerWithEf("FUEL_QTY", "FUEL_INPUT", "1000", "0.2");
    formula("SOME_NEW_FORMULA", "{X} * 1000", "ALUMINIUM", "NEW_STEP", "X", "NEW_X");
    answer("NEW_X", "NEW_STEP", "5");

    CalculationResult result = service.computeAndStore(CALC_ID);

    assertEquals(2, result.getItems().size());
    assertSum(result, "SOME_NEW_FORMULA", "5000");
    assertDecimal("0.2", result.getTotalEmissions());
  }

  @Test
  void unit_responseCarriesUnitAndTotalEmissionsUnit() throws Exception {
    formula("FUEL_COMBUSTION_EMISSIONS", FormulaUnitMigrationTest.EF_PER_UNIT, null, "FUEL_INPUT");
    answerWithEf("FUEL_QTY", "FUEL_INPUT", "1000", "0.2");

    CalculationResultResponse dto = CalculationResultResponse.from(service.computeAndStore(CALC_ID));

    assertEquals("t CO2e", dto.getTotalEmissionsUnit());
    assertEquals("t CO2e", dto.getItems().get(0).getUnit());
    String json = new ObjectMapper().findAndRegisterModules().writeValueAsString(dto);
    assertTrue(json.contains("\"totalEmissionsUnit\":\"t CO2e\""), json);
    assertTrue(json.contains("\"unit\":\"t CO2e\""), json);
  }

  /** Mirrors post/content/010 formulas with the post-024 quantity questions and post-026 expressions. */
  private void flueGasFormulas() {
    formula("ALU_FLUE_GAS_SODA_ASH", FormulaUnitMigrationTest.FLUE_GAS_SODA_ASH, "ALUMINIUM",
        "ALU_FLUE_GAS_TREATMENT", "QTY", "ALU_FLUE_GAS_SODA_ASH_QTY");
    formula("ALU_FLUE_GAS_LIMESTONE", FormulaUnitMigrationTest.FLUE_GAS_LIMESTONE, "ALUMINIUM",
        "ALU_FLUE_GAS_TREATMENT", "QTY", "ALU_FLUE_GAS_LIMESTONE_QTY");
  }

  // ---------------------------------------------------------------- helpers

  private Question question(String code, String stepCode) {
    return questions.computeIfAbsent(code, c -> {
      Question q = new Question();
      q.setId(nextQuestionId++);
      q.setCode(c);
      q.setStepCode(stepCode);
      q.setLabel(c);
      return q;
    });
  }

  private CalculationAnswer answer(String questionCode, String stepCode, String value) {
    CalculationAnswer a = new CalculationAnswer();
    a.setId(nextAnswerId++);
    a.setCalculation(calculation);
    a.setQuestion(question(questionCode, stepCode));
    a.setValueText(value);
    answers.add(a);
    return a;
  }

  private void answerWithEf(String questionCode, String stepCode, String value, String ef) {
    CalculationAnswer a = answer(questionCode, stepCode, value);
    a.setEmissionFactor(ef(ef));
  }

  /** Emission factor as seeded in post-006 / post-013: nominator kgCO2e, denominator kWh. */
  private EmissionFactor ef(String value) {
    return ef(value, "kgCO2e", "kWh");
  }

  private EmissionFactor ef(String value, String nominator, String denominator) {
    EmissionFactorValue v = new EmissionFactorValue();
    v.setValue(new BigDecimal(value));
    v.setYear(2025);
    EmissionFactor ef = new EmissionFactor();
    ef.setEmissionFactorValue(v);
    Nominator n = new Nominator();
    n.setNominator(nominator);
    ef.setNominator(n);
    Denominator d = new Denominator();
    d.setDenominator(denominator);
    ef.setDenominator(d);
    return ef;
  }

  private CalculationFormula formula(String code, String expression, String flowCode,
      String stepCode, String... varAndQuestionCodes) {
    CalculationFormula f = new CalculationFormula();
    f.setId(nextFormulaId++);
    f.setCode(code);
    f.setOutputCode(code);
    f.setExpression(expression);
    f.setFlowCode(flowCode);
    f.setStepCode(stepCode);
    f.setIsActive(true);
    for (int i = 0; i + 1 < varAndQuestionCodes.length; i += 2) {
      CalculationFormulaInput in = new CalculationFormulaInput();
      in.setFormula(f);
      in.setVariableName(varAndQuestionCodes[i]);
      in.setQuestion(question(varAndQuestionCodes[i + 1], stepCode));
      in.setSortOrder(i);
      f.getInputs().add(in);
    }
    formulas.add(f);
    return f;
  }

  private static void assertSum(CalculationResult result, String formulaCode, String expected) {
    BigDecimal sum = result.getItems().stream()
        .filter(i -> formulaCode.equals(i.getFormulaCode()))
        .map(CalculationResultItem::getResultValue)
        .reduce(BigDecimal.ZERO, BigDecimal::add);
    assertDecimal(expected, sum);
  }

  private static void assertAllItemsTco2e(CalculationResult result) {
    for (CalculationResultItem item : result.getItems()) {
      assertEquals("t CO2e", item.getUnit(), "unit of " + item.getFormulaCode());
    }
  }

  private static void assertDecimal(String expected, BigDecimal actual) {
    assertEquals(new BigDecimal(expected).setScale(8, RoundingMode.HALF_UP),
        actual.setScale(8, RoundingMode.HALF_UP));
  }
}
