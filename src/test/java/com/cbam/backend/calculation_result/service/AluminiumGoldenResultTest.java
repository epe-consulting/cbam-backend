package com.cbam.backend.calculation_result.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cbam.backend.anode_effect.persistence.entity.AnodeEffectFrequency;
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
import com.cbam.backend.emissions.persistence.entity.EmissionFactor;
import com.cbam.backend.emissions.persistence.entity.EmissionFactorValue;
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

/**
 * Golden tests pinning the aluminium results of {@link CalculationResultService}.
 *
 * <p>The expected numbers were captured from the service BEFORE the steel sector
 * groundwork was added. They must never change: any diff means aluminium behaviour changed.
 * Formula expressions mirror the seeded rows in post/content/010 and 015.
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
    formula("FUEL_COMBUSTION_EMISSIONS", "{QTY} * {EF_VALUE}", null, "FUEL_INPUT");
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

    formula("ALU_GRID_ELECTRICITY_EMISSIONS", "{QTY} * {EF_VALUE}", "ALUMINIUM",
        "ALU_GRID_CONSUMPTION", "QTY", "ALU_GRID_CONSUMPTION_AMOUNT");
    answer("ALU_GRID_CONSUMPTION_AMOUNT", "ALU_GRID_CONSUMPTION", "10000");
    when(emissionFactorRepository.findByCountryAndYear("Bosnia and Herzegovina", 2025))
        .thenReturn(List.of(ef("0.9")));

    formula("ALU_PRECURSOR_EMBEDDED_EMISSIONS", "{QTY} * {EMBEDDED_EF}", "ALUMINIUM",
        "ALU_PRODUCTS_PRECURSORS");
    answer("ALU_PRECURSOR_ENTRY", "ALU_PRODUCTS_PRECURSORS",
        "{\"kolicina\":\"100\",\"emisije_poznate\":\"YES\",\"ugradjene_emisije\":\"8.5\"}");
    answer("ALU_PRECURSOR_ENTRY", "ALU_PRODUCTS_PRECURSORS",
        "{\"kolicina\":\"50\",\"emisije_poznate\":\"NO\"}");

    CalculationResult result = service.computeAndStore(CALC_ID);

    assertEquals(2025, result.getReportYear());
    assertSum(result, "FUEL_COMBUSTION_EMISSIONS", "1450");
    assertSum(result, "ALU_ANODE_PREBAKED_WITH_CARBON", "3300");
    assertSum(result, "ALU_ANODE_PREBAKED_DEFAULT", "0");
    assertSum(result, "ALU_GRID_ELECTRICITY_EMISSIONS", "9000");
    assertSum(result, "ALU_PRECURSOR_EMBEDDED_EMISSIONS", "1374.5");
    assertEquals(6, result.getItems().size());
    assertDecimal("15124.5", result.getTotalEmissions());
  }

  @Test
  void answerSetB_flueGasPfcExternalDirectIndirect() {
    formula("ALU_FLUE_GAS_SODA_ASH", "{QTY} * 1000 * 0.415", "ALUMINIUM",
        "ALU_FLUE_GAS_TREATMENT", "QTY", "ALU_FLUE_GAS_QTY");
    formula("ALU_FLUE_GAS_LIMESTONE", "{QTY} * 1000 * 0.44", "ALUMINIUM",
        "ALU_FLUE_GAS_TREATMENT", "QTY", "ALU_FLUE_GAS_QTY");
    answer("ALU_FLUE_GAS_TREATMENT", "ALU_FLUE_GAS_TREATMENT", "SODA_ASH");
    answer("ALU_FLUE_GAS_QTY", "ALU_FLUE_GAS_TREATMENT", "2");
    answer("ALU_FLUE_GAS_TREATMENT", "ALU_FLUE_GAS_TREATMENT", "LIMESTONE");
    answer("ALU_FLUE_GAS_QTY", "ALU_FLUE_GAS_TREATMENT", "3");

    formula("ALU_DIRECT_INDIRECT_SUM", "{DIRECT} + {INDIRECT}", "ALUMINIUM",
        "ALU_EMISSIONS_INPUT", "DIRECT", "ALU_TOTAL_DIRECT_EMISSIONS", "INDIRECT",
        "ALU_TOTAL_INDIRECT_EMISSIONS");
    answer("ALU_TOTAL_DIRECT_EMISSIONS", "ALU_EMISSIONS_INPUT", "1.5");
    answer("ALU_TOTAL_INDIRECT_EMISSIONS", "ALU_EMISSIONS_INPUT", "0.3");

    formula("ALU_PFC_ANODE_EFFECT_FREQUENCY",
        "{FREQ} * {DURATION} * {SEF_CF4} * {QTY_ALU} * (11100 * {FC2F6} + 6630)", "ALUMINIUM",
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

    formula("ALU_EXTERNAL_UNWROUGHT_EMBEDDED_EMISSIONS", "{QTY} * {EMBEDDED_EF}", "ALUMINIUM",
        "ALU_EXTERNAL_UNWROUGHT");
    formula("ALU_EXTERNAL_EMBEDDED_DEFAULT", "{QTY} * 10.49", "ALUMINIUM",
        "ALU_EXTERNAL_PURCHASED_QTY", "QTY", "ALU_EXTERNAL_PURCHASED_QTY");
    answer("ALU_EXTERNAL_EMBEDDED_DATA", "ALU_EXTERNAL_DATA", "NO");
    answer("ALU_EXTERNAL_PURCHASED_QTY", "ALU_EXTERNAL_PURCHASED_QTY", "999");
    answer("ALU_EXTERNAL_UNWROUGHT_ENTRY", "ALU_EXTERNAL_UNWROUGHT",
        "{\"kolicina\":\"10\",\"clanica_eu\":\"EU_MEMBER\"}");
    answer("ALU_EXTERNAL_UNWROUGHT_ENTRY", "ALU_EXTERNAL_UNWROUGHT",
        "{\"kolicina\":\"20\",\"emisije_poznate\":\"YES\",\"ugradjene_emisije\":\"3\"}");

    CalculationResult result = service.computeAndStore(CALC_ID);

    assertSum(result, "ALU_FLUE_GAS_SODA_ASH", "830");
    assertSum(result, "ALU_FLUE_GAS_LIMESTONE", "1320");
    assertSum(result, "ALU_DIRECT_INDIRECT_SUM", "1.8");
    assertSum(result, "ALU_PFC_ANODE_EFFECT_FREQUENCY", "1140153.3");
    assertSum(result, "ALU_EXTERNAL_UNWROUGHT_EMBEDDED_EMISSIONS", "164.9");
    assertSum(result, "ALU_EXTERNAL_EMBEDDED_DEFAULT", "0");
    assertEquals(6, result.getItems().size());
    assertDecimal("1142470.0", result.getTotalEmissions());
  }

  @Test
  void answerSetC_ownPlantAndSoderbergDefault() {
    formula("ALU_OWN_PLANT_ELECTRICITY_EMISSIONS", "{QTY} * {EF_VALUE}", "ALUMINIUM",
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

    assertSum(result, "ALU_OWN_PLANT_ELECTRICITY_EMISSIONS", "180");
    assertSum(result, "ALU_ANODE_SODERBERG_DEFAULT", "311.66666667");
    assertSum(result, "ALU_ANODE_SODERBERG_WITH_CARBON", "0");
    assertEquals(3, result.getItems().size());
    assertDecimal("491.66666667", result.getTotalEmissions());
  }

  @Test
  void aluminiumCalculation_doesNotRunSteelFormulas() {
    formula("FUEL_COMBUSTION_EMISSIONS", "{QTY} * {EF_VALUE}", null, "FUEL_INPUT");
    answerWithEf("FUEL_QTY", "FUEL_INPUT", "1000", "0.2");
    formula("IS_TEST_ONLY", "{QTY} * 1000", "IRON_AND_STEEL", "IS_STEP", "QTY", "IS_QTY");
    answer("IS_QTY", "IS_STEP", "5");

    CalculationResult result = service.computeAndStore(CALC_ID);

    assertSum(result, "IS_TEST_ONLY", "0");
    assertDecimal("200", result.getTotalEmissions());
    verify(formulaRepository, never()).findByFlowCodeAndIsActiveTrue("IRON_AND_STEEL");
  }

  @Test
  void steelCalculation_usesSteelCalculatorAndItsTotalAndYear() {
    answers.clear();
    answer("CBAM_PRODUCT_CATEGORY", "PRODUCT_INFO", "Iron and Steel");
    answer("CBAM_REPORTING_PERIOD_FROM", "PRODUCT_INFO", "2026-01-01");
    formula("FUEL_COMBUSTION_EMISSIONS", "{QTY} * {EF_VALUE}", null, "FUEL_INPUT");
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
    assertDecimal("251.9", result.getTotalEmissions());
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
    formula("FUEL_COMBUSTION_EMISSIONS", "{QTY} * {EF_VALUE}", null, "FUEL_INPUT");
    answerWithEf("FUEL_QTY", "FUEL_INPUT", "1000", "0.2");
    CalculationResult result = service.computeAndStore(CALC_ID);
    assertEquals(null, result.getWarningsJson());
    verify(steelResultCalculator, never()).compute(any());
    verify(steelResultCalculator, never()).compute(any(), any());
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

  private EmissionFactor ef(String value) {
    EmissionFactorValue v = new EmissionFactorValue();
    v.setValue(new BigDecimal(value));
    v.setYear(2025);
    EmissionFactor ef = new EmissionFactor();
    ef.setEmissionFactorValue(v);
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

  private static void assertDecimal(String expected, BigDecimal actual) {
    assertEquals(new BigDecimal(expected).setScale(8, RoundingMode.HALF_UP),
        actual.setScale(8, RoundingMode.HALF_UP));
  }
}
