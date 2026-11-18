package com.cbam.backend.question.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cbam.backend.question.persistence.entity.Question;
import com.cbam.backend.question.persistence.entity.QuestionOption;
import com.cbam.backend.question.repository.QuestionRepository;
import com.cbam.backend.question.repository.QuestionWithOptionRow;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import web.dto.response.QuestionDto;
import web.dto.response.QuestionOptionDto;

/** Fallback to the Bosnian base text when a translation (or one of its fields) is missing. */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class QuestionTranslationServiceTest {

  @Spy
  @InjectMocks
  private QuestionTranslationService translations;

  @Mock
  private QuestionRepository questionRepository;

  private static Question question(long id, String label, String help) {
    Question q = new Question();
    q.setId(id);
    q.setCode("Q" + id);
    q.setLabel(label);
    q.setHelpText(help);
    q.setStepCode("STEP");
    q.setSortOrder(1);
    q.setIsRouting(true);
    q.setRequired(false);
    return q;
  }

  private static QuestionOption option(long id, String label) {
    QuestionOption o = new QuestionOption();
    o.setId(id);
    o.setCode("YES");
    o.setLabel(label);
    o.setSortOrder(2);
    return o;
  }

  @Test
  void translatedTextIsUsed_whenPresent() {
    QuestionDto dto = QuestionTranslationService.toDto(question(1, "Jedinica", "Pomoć"),
        new QuestionTranslationService.QuestionText("Unit", "Help"));
    assertEquals("Unit", dto.label);
    assertEquals("Help", dto.helpText);
    assertEquals("Q1", dto.code);
    assertEquals("VALUE", dto.questionType);
    assertEquals("STEP", dto.stepCode);
    assertEquals(true, dto.isRouting);
    assertEquals(false, dto.required);
  }

  @Test
  void missingTranslation_fallsBackToBosnian() {
    QuestionDto dto = QuestionTranslationService.toDto(question(1, "Jedinica", "Pomoć"), null);
    assertEquals("Jedinica", dto.label);
    assertEquals("Pomoć", dto.helpText);
  }

  @Test
  void missingOrBlankTranslatedField_fallsBackToBosnianField() {
    QuestionDto noHelp = QuestionTranslationService.toDto(question(1, "Jedinica", "Pomoć"),
        new QuestionTranslationService.QuestionText("Unit", null));
    assertEquals("Unit", noHelp.label);
    assertEquals("Pomoć", noHelp.helpText);
    QuestionDto blank = QuestionTranslationService.toDto(question(1, "Jedinica", null),
        new QuestionTranslationService.QuestionText("  ", null));
    assertEquals("Jedinica", blank.label);
    assertEquals(null, blank.helpText);
  }

  @Test
  void optionFallsBackToBosnian() {
    assertEquals("Yes", QuestionTranslationService.toDto(option(5, "Da"), "Yes").label);
    QuestionOptionDto dto = QuestionTranslationService.toDto(option(5, "Da"), null);
    assertEquals("Da", dto.label);
    assertEquals("YES", dto.code);
    assertEquals(2, dto.sortOrder);
  }

  @Test
  void localizeQuestions_mixesTranslatedAndUntranslatedRows_andNormalizesLanguage() {
    Question translated = question(1, "Jedinica", null);
    Question untranslated = question(2, "Količina", null);
    org.mockito.Mockito.doReturn(Map.of(1L, new QuestionTranslationService.QuestionText("Unit", null)))
        .when(translations).findQuestionTexts(any(), anyString());

    List<QuestionDto> dtos = translations.localizeQuestions(List.of(translated, untranslated), "en-US");

    assertEquals("Unit", dtos.get(0).label);
    assertEquals("Količina", dtos.get(1).label);
    verify(translations).findQuestionTexts(any(), eq("en"));
  }

  @Test
  void localizeQuestions_unsupportedLanguage_usesBosnian() {
    org.mockito.Mockito.doReturn(Map.of()).when(translations).findQuestionTexts(any(), anyString());
    translations.localizeQuestions(List.of(question(1, "Jedinica", null)), "de");
    verify(translations).findQuestionTexts(any(), eq("bs"));
  }

  @Test
  void withOptionsQuery_receivesNormalizedLanguage() {
    QuestionService service = new QuestionService();
    org.springframework.test.util.ReflectionTestUtils.setField(service, "questionRepository", questionRepository);
    when(questionRepository.findQuestionsWithOptionsByStepCode(anyString(), anyString()))
        .thenReturn(List.<QuestionWithOptionRow>of());

    service.getQuestionsWithOptionsByStepCode("alu_data", "EN");
    verify(questionRepository).findQuestionsWithOptionsByStepCode("ALU_DATA", "en");

    service.getQuestionsWithOptionsByStepCode("ALU_DATA", "fr");
    service.getQuestionsWithOptionsByStepCode("ALU_DATA");
    verify(questionRepository, org.mockito.Mockito.times(2)).findQuestionsWithOptionsByStepCode("ALU_DATA", "bs");
  }
}
