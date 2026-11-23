package com.cbam.backend.calculation_result.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.cbam.backend.anode_effect.repository.AnodeEffectFrequencyRepository;
import com.cbam.backend.anode_effect.repository.AnodeEffectOvervoltageRepository;
import com.cbam.backend.calculation.service.CalculationService;
import com.cbam.backend.calculation_answer.persistence.entity.CalculationAnswer;
import com.cbam.backend.calculation_answer.repository.CalculationAnswerRepository;
import com.cbam.backend.calculation_formula.repository.CalculationFormulaRepository;
import com.cbam.backend.calculation_result.repository.CalculationResultRepository;
import com.cbam.backend.emissions.repository.EmissionFactorRepository;
import com.cbam.backend.ironsteel.service.SteelResultCalculator;
import com.cbam.backend.question.persistence.entity.Question;
import com.cbam.backend.question.service.ChangelogSql;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Input units in input_snapshot must not depend on the (translatable) question label / help text:
 * the same unit must come out for the old Bosnian text, the standardised Bosnian text
 * (post/content/029), the English text (post/content/030) and an arbitrary text with parentheses.
 */
@ExtendWith(MockitoExtension.class)
class QuestionUnitLanguageIndependenceTest {

  @Mock private CalculationResultRepository resultRepository;
  @Mock private CalculationFormulaRepository formulaRepository;
  @Mock private CalculationAnswerRepository answerRepository;
  @Mock private EmissionFactorRepository emissionFactorRepository;
  @Mock private AnodeEffectFrequencyRepository aeFreqRepository;
  @Mock private AnodeEffectOvervoltageRepository aeOvervoltageRepository;
  @Mock private CalculationService calculationService;
  @Mock private SteelResultCalculator steelResultCalculator;
  @Spy private ObjectMapper objectMapper = new ObjectMapper();

  @InjectMocks private CalculationResultService service;

  private String unit(String code, String label, String help, String variable) throws Exception {
    Question q = new Question();
    q.setId(1L);
    q.setCode(code);
    q.setLabel(label);
    q.setHelpText(help);
    CalculationAnswer a = new CalculationAnswer();
    a.setQuestion(q);
    Method m = CalculationResultService.class.getDeclaredMethod("resolveUnitFromAnswer", CalculationAnswer.class, String.class);
    m.setAccessible(true);
    return (String) m.invoke(service, a, variable);
  }

  @Test
  void unitIsTheSameForEveryLanguageAndText() throws Exception {
    Map<String, String[]> en = ChangelogSql.enQuestionRows();
    Map<String, String[]> bs = ChangelogSql.bsQuestionUpdates();
    assertFalse(en.isEmpty());
    for (Map.Entry<String, String[]> e : en.entrySet()) {
      String code = e.getKey();
      String byCode = unit(code, code, null, "QTY");
      String[] bsRow = bs.get(code);
      if (bsRow != null) {
        assertEquals(byCode, unit(code, bsRow[0], bsRow[1], "QTY"), "bs text changes unit of " + code);
      }
      assertEquals(byCode, unit(code, e.getValue()[0], e.getValue()[1], "QTY"), "en text changes unit of " + code);
      assertEquals(byCode, unit(code, "Količina (tonnes)", "Jedinica (kg)", "QTY"), "label text changes unit of " + code);
    }
  }

  @Test
  void knownInputUnitsAreUnchanged() throws Exception {
    // QUESTION_INPUT_UNITS / code rules in CalculationResultService (unchanged by the text migrations)
    Map<String, String> expected = Map.ofEntries(
        Map.entry("ALU_ANODES_QTY", "t"),
        Map.entry("ALU_SODERBERG_PASTE_QTY", "t"),
        Map.entry("ALU_FLUE_GAS_SODA_ASH_QTY", "t"),
        Map.entry("ALU_FLUE_GAS_LIMESTONE_QTY", "t"),
        Map.entry("ALU_FLUE_GAS_MGCO3_QTY", "t"),
        Map.entry("ALU_FLUE_GAS_BACO3_QTY", "t"),
        Map.entry("ALU_FLUE_GAS_LI2CO3_QTY", "t"),
        Map.entry("ALU_FLUE_GAS_K2CO3_QTY", "t"),
        Map.entry("ALU_FLUE_GAS_SRCO3_QTY", "t"),
        Map.entry("ALU_FLUE_GAS_NAHCO3_QTY", "t"),
        Map.entry("ALU_FLUE_GAS_FECO3_QTY", "t"),
        Map.entry("ALU_PRIMARY_AL_QTY", "t"),
        Map.entry("ALU_PRIMARY_AL_QTY_OVERVOLTAGE", "t"),
        Map.entry("ALU_SECONDARY_UNWROUGHT_QTY", "t"),
        Map.entry("ALU_EXTERNAL_PURCHASED_QTY", "kg"),
        Map.entry("ALU_GRID_CONSUMPTION_AMOUNT", "kWh"),
        Map.entry("ALU_PPA_EF_VALUE", "kgCO2/kWh"),
        Map.entry("ALU_SECONDARY_EMBEDDED_EMISSIONS_VALUE", "kgCO2e/kg"),
        Map.entry("ALU_TOTAL_DIRECT_EMISSIONS", "t CO2e"),
        Map.entry("ALU_AEO_VALUE", "mV"),
        Map.entry("ALU_AE_AVG_DURATION", "min"),
        Map.entry("ALU_AE_FREQUENCY", "1/day"),
        Map.entry("ALU_CE_CURRENT_EFFICIENCY", "%"),
        Map.entry("ALU_ANODE_CARBON_PERCENT", "%"),
        Map.entry("ALU_SODERBERG_CARBON_PERCENT", "%"));
    for (Map.Entry<String, String> e : expected.entrySet()) {
      assertEquals(e.getValue(), unit(e.getKey(), "x", null, "QTY"), e.getKey());
    }
    // no unit for choice questions, whatever their text says
    assertEquals(null, unit("ALU_CELL_TECHNOLOGY_OVERVOLTAGE", "4) Koju tehnologiju elektrolitičkih ćelija koristite?",
        "Odaberite jednu opciju (za AEO metodu dostupne su samo CWPB i SWPB).", "TECH"));
    assertEquals(null, unit("ALU_OWN_PLANT_FUEL_TYPE", "x (y)", "z (w)", "FUEL"));
    assertFalse(Objects.equals("t", unit("ALU_DECLARATION_PRODUCT", "Koji CBAM proizvod (t)?", null, "QTY")));
  }
}
