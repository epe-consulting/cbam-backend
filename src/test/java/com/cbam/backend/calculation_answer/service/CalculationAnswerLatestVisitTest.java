package com.cbam.backend.calculation_answer.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cbam.backend.calculation_answer.persistence.entity.CalculationAnswer;
import com.cbam.backend.calculation_answer.repository.CalculationAnswerRepository;
import com.cbam.backend.question.persistence.entity.Question;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Back on the aluminium flue gas step (visited by the primary, secondary and products stage) deletes
 * only the latest visit: rows with id >= the latest answer of the anchor question (ALU_FLUE_GAS_TREATMENT,
 * saved first on every visit). Earlier visits stay.
 */
@ExtendWith(MockitoExtension.class)
class CalculationAnswerLatestVisitTest {

  @Mock
  private CalculationAnswerRepository repository;

  @InjectMocks
  private CalculationAnswerService service;

  private static CalculationAnswer answer(long id, long questionId) {
    Question q = new Question();
    q.setId(questionId);
    CalculationAnswer a = new CalculationAnswer();
    a.setId(id);
    a.setQuestion(q);
    return a;
  }

  @Test
  void deletesFromTheLatestAnchorAnswer() {
    // treatment question 10: visit 1 -> answer 100, visit 2 -> answer 140
    when(repository.findByCalculation_IdAndQuestion_IdOrderByIdAsc(7L, 10L))
        .thenReturn(List.of(answer(100, 10), answer(140, 10)));
    when(repository.deleteLatestVisit(7L, List.of(10L, 11L, 12L), 140L)).thenReturn(3);

    int deleted = service.deleteLatestVisit(7L, List.of(10L, 11L, 12L), 10L);

    assertEquals(3, deleted);
    verify(repository).deleteLatestVisit(7L, List.of(10L, 11L, 12L), 140L);
    verify(repository, never()).deleteByCalculation_IdAndQuestion_IdIn(any(), anyList());
  }

  @Test
  void noAnchorAnswerDeletesNothing() {
    when(repository.findByCalculation_IdAndQuestion_IdOrderByIdAsc(7L, 10L)).thenReturn(List.of());

    assertEquals(0, service.deleteLatestVisit(7L, List.of(10L, 11L), 10L));
    verify(repository, never()).deleteLatestVisit(anyLong(), anyList(), anyLong());
  }
}
