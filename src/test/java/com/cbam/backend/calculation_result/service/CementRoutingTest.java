package com.cbam.backend.calculation_result.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cbam.backend.calculation.persistence.entity.Calculation;
import com.cbam.backend.calculation.service.CalculationService;
import com.cbam.backend.calculation_answer.persistence.entity.CalculationAnswer;
import com.cbam.backend.calculation_answer.repository.CalculationAnswerRepository;
import com.cbam.backend.calculation_formula.repository.CalculationFormulaRepository;
import com.cbam.backend.calculation_result.persistence.entity.CalculationResult;
import com.cbam.backend.calculation_result.persistence.entity.CalculationResultItem;
import com.cbam.backend.calculation_result.repository.CalculationResultRepository;
import com.cbam.backend.cement.service.CementResultCalculator;
import com.cbam.backend.company.persistence.entity.Companies;
import com.cbam.backend.ironsteel.SteelFixtures;
import com.cbam.backend.ironsteel.service.SteelResultCalculator;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.ArrayList;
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
 * BE-1 category branch (cement spec §3.1): 'Cement' goes to {@link CementResultCalculator} and
 * never through the aluminium formula loop; aluminium and steel do not reach the cement calculator.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CementRoutingTest {

  private static final long CALC_ID = 7L;

  @Mock
  private CalculationResultRepository resultRepository;
  @Mock
  private CalculationFormulaRepository formulaRepository;
  @Mock
  private CalculationAnswerRepository answerRepository;
  @Mock
  private CalculationService calculationService;
  @Mock
  private SteelResultCalculator steelResultCalculator;
  @Mock
  private CementResultCalculator cementResultCalculator;
  @Spy
  private ObjectMapper objectMapper = new ObjectMapper();
  @InjectMocks
  private CalculationResultService service;

  private final List<CalculationAnswer> answers = new ArrayList<>();

  @BeforeEach
  void setUp() {
    Calculation calculation = new Calculation();
    calculation.setId(CALC_ID);
    calculation.setCompany(new Companies());
    when(calculationService.getById(CALC_ID)).thenReturn(calculation);
    when(resultRepository.findByCalculation_Id(CALC_ID)).thenReturn(Optional.empty());
    when(resultRepository.save(any(CalculationResult.class))).thenAnswer(i -> i.getArgument(0));
    when(answerRepository.findByCalculation_IdOrderByIdAsc(CALC_ID)).thenReturn(answers);
    when(formulaRepository.findByIsActiveTrue()).thenReturn(List.of());
  }

  @Test
  void cementUsesTheCementCalculatorOnly() {
    answers.add(SteelFixtures.answer(1, "CBAM_PRODUCT_CATEGORY", "Cement"));
    CalculationResultItem item = new CalculationResultItem();
    item.setOutputCode("CE_RESULT_EMBEDDED_TOTAL");
    item.setResultValue(new BigDecimal("107.8"));
    when(cementResultCalculator.compute(anyList(), isNull())).thenReturn(
        new CementResultCalculator.Outcome(List.of(item), List.<Map<String, Object>>of(),
            new BigDecimal("107.8"), 2026, false));
    CalculationResult r = service.computeAndStore(CALC_ID);
    assertEquals(0, new BigDecimal("107.8").compareTo(r.getTotalEmissions()));
    assertEquals(2026, r.getReportYear());
    assertEquals("COMPUTED", r.getStatus());
    assertEquals(1, r.getItems().size());
    verify(formulaRepository, never()).findByIsActiveTrue();
    verify(formulaRepository, never()).findByFlowCodeAndIsActiveTrue(any());
    verify(steelResultCalculator, never()).compute(anyList(), any());
  }

  @Test
  void aluminiumAndSteelNeverReachTheCementCalculator() {
    answers.add(SteelFixtures.answer(1, "CBAM_PRODUCT_CATEGORY", "Aluminium"));
    service.computeAndStore(CALC_ID);
    verify(formulaRepository).findByIsActiveTrue();
    answers.clear();
    answers.add(SteelFixtures.answer(1, "CBAM_PRODUCT_CATEGORY", "Iron and Steel"));
    when(steelResultCalculator.compute(anyList(), any())).thenReturn(
        new SteelResultCalculator.Outcome(List.of(), List.of(), BigDecimal.ZERO, 2026, false));
    service.computeAndStore(CALC_ID);
    verify(cementResultCalculator, never()).compute(anyList(), any());
  }
}
