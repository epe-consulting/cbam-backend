package com.cbam.backend.monitoringplan;

import static com.cbam.backend.monitoringplan.MpFixtures.COMPANY;
import static com.cbam.backend.monitoringplan.MpFixtures.OTHER_COMPANY;
import static com.cbam.backend.monitoringplan.MpFixtures.SITE_A;
import static com.cbam.backend.monitoringplan.MpFixtures.SITE_B;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cbam.backend.calculation.persistence.entity.Calculation;
import com.cbam.backend.calculation.repository.CalculationRepository;
import com.cbam.backend.calculation_answer.persistence.entity.CalculationAnswer;
import com.cbam.backend.calculation_answer.repository.CalculationAnswerRepository;
import com.cbam.backend.company.persistence.entity.Companies;
import com.cbam.backend.company.repository.CompaniesRepository;
import com.cbam.backend.installation.persistence.entity.Installation;
import com.cbam.backend.installation.repository.InstallationRepository;
import com.cbam.backend.monitoringplan.model.MpFieldKey;
import com.cbam.backend.monitoringplan.model.MpRecords.Link;
import com.cbam.backend.monitoringplan.persistence.entity.MonitoringPlan;
import com.cbam.backend.monitoringplan.persistence.entity.MonitoringPlanCalcLink;
import com.cbam.backend.monitoringplan.persistence.entity.MonitoringPlanField;
import com.cbam.backend.monitoringplan.persistence.entity.MonitoringPlanProcessLink;
import com.cbam.backend.monitoringplan.persistence.entity.MonitoringPlanVersion;
import com.cbam.backend.monitoringplan.repository.MonitoringPlanCalcLinkRepository;
import com.cbam.backend.monitoringplan.repository.MonitoringPlanFieldRepository;
import com.cbam.backend.monitoringplan.repository.MonitoringPlanProcessLinkRepository;
import com.cbam.backend.monitoringplan.repository.MonitoringPlanRepository;
import com.cbam.backend.monitoringplan.repository.MonitoringPlanVersionRepository;
import com.cbam.backend.monitoringplan.service.MonitoringPlanService;
import com.cbam.backend.monitoringplan.service.MonitoringPlanService.Actor;
import com.cbam.backend.monitoringplan.service.MonitoringPlanService.NotConfirmableException;
import com.cbam.backend.monitoringplan.service.MonitoringPlanService.PlanView;
import com.cbam.backend.monitoringplan.service.MpApplicabilityEngine.QuestionState;
import com.cbam.backend.monitoringplan.service.MpApplicabilityEngine.Status;
import com.cbam.backend.monitoringplan.service.MpPlanLogic.Patch;
import com.cbam.backend.question.persistence.entity.Question;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

/** Service-level checks with in-memory repositories (no database). */
class MonitoringPlanServiceTest {

  private final AtomicLong ids = new AtomicLong(1);
  private final Map<Long, MonitoringPlan> planStore = new LinkedHashMap<>();
  private final Map<Long, MonitoringPlanField> fieldStore = new LinkedHashMap<>();
  private final Map<Long, MonitoringPlanProcessLink> linkStore = new LinkedHashMap<>();
  private final Map<Long, MonitoringPlanCalcLink> calcLinkStore = new LinkedHashMap<>();
  private final Map<Long, MonitoringPlanVersion> versionStore = new LinkedHashMap<>();
  private final Map<Long, List<CalculationAnswer>> answerStore = new LinkedHashMap<>();
  private final List<Calculation> calcStore = new ArrayList<>();

  private CalculationAnswerRepository answers;
  private MonitoringPlanService service;
  private final Actor user = new Actor(1L, COMPANY, false);

  @BeforeEach
  void setUp() {
    MonitoringPlanRepository plans = mock(MonitoringPlanRepository.class);
    when(plans.save(any())).thenAnswer(i -> {
      MonitoringPlan p = i.getArgument(0);
      if (p.getId() == null) {
        p.setId(ids.getAndIncrement());
      }
      planStore.put(p.getId(), p);
      return p;
    });
    when(plans.findById(anyLong())).thenAnswer(i -> Optional.ofNullable(planStore.get((Long) i.getArgument(0))));
    when(plans.findByInstallationIdOrderByIdDesc(anyLong())).thenAnswer(i -> planStore.values().stream()
        .filter(p -> p.getInstallationId().equals(i.getArgument(0))).toList());

    MonitoringPlanFieldRepository fields = mock(MonitoringPlanFieldRepository.class);
    when(fields.save(any())).thenAnswer(i -> {
      MonitoringPlanField f = i.getArgument(0);
      if (f.getId() == null) {
        f.setId(ids.getAndIncrement());
      }
      fieldStore.put(f.getId(), f);
      return f;
    });
    when(fields.findByPlanIdOrderByIdAsc(anyLong())).thenAnswer(i -> fieldStore.values().stream()
        .filter(f -> f.getPlanId().equals(i.getArgument(0)))
        .sorted(Comparator.comparing(MonitoringPlanField::getId)).toList());
    when(fields.findByPlanIdAndFieldKey(anyLong(), anyString())).thenAnswer(i -> fieldStore.values()
        .stream().filter(f -> f.getPlanId().equals(i.getArgument(0))
            && f.getFieldKey().equals(i.getArgument(1))).findFirst());

    MonitoringPlanProcessLinkRepository links = mock(MonitoringPlanProcessLinkRepository.class);
    when(links.save(any())).thenAnswer(i -> {
      MonitoringPlanProcessLink l = i.getArgument(0);
      if (l.getId() == null) {
        l.setId(ids.getAndIncrement());
      }
      linkStore.put(l.getId(), l);
      return l;
    });
    when(links.findByPlanIdOrderByIdAsc(anyLong())).thenAnswer(i -> linkStore.values().stream()
        .filter(l -> l.getPlanId().equals(i.getArgument(0))).toList());

    MonitoringPlanCalcLinkRepository calcLinks = mock(MonitoringPlanCalcLinkRepository.class);
    when(calcLinks.save(any())).thenAnswer(i -> {
      MonitoringPlanCalcLink l = i.getArgument(0);
      l.setId(ids.getAndIncrement());
      calcLinkStore.put(l.getId(), l);
      return l;
    });
    when(calcLinks.findByPlanId(anyLong())).thenAnswer(i -> calcLinkStore.values().stream()
        .filter(l -> l.getPlanId().equals(i.getArgument(0))).toList());
    when(calcLinks.findByPlanIdAndCalculationId(anyLong(), anyLong())).thenAnswer(i -> calcLinkStore
        .values().stream().filter(l -> l.getPlanId().equals(i.getArgument(0))
            && l.getCalculationId().equals(i.getArgument(1))).findFirst());

    MonitoringPlanVersionRepository versions = mock(MonitoringPlanVersionRepository.class);
    when(versions.save(any())).thenAnswer(i -> {
      MonitoringPlanVersion v = i.getArgument(0);
      v.setId(ids.getAndIncrement());
      versionStore.put(v.getId(), v);
      return v;
    });
    when(versions.findByPlanIdOrderByVersionNoAsc(anyLong())).thenAnswer(i -> versionStore.values()
        .stream().filter(v -> v.getPlanId().equals(i.getArgument(0))).toList());
    when(versions.findByPlanIdAndVersionNo(anyLong(), anyInt())).thenAnswer(i -> versionStore
        .values().stream().filter(v -> v.getPlanId().equals(i.getArgument(0))
            && v.getVersionNo().equals(i.getArgument(1))).findFirst());

    Companies company = new Companies();
    company.setId(COMPANY);
    company.setName("Panonia Test d.o.o.");
    Companies other = new Companies();
    other.setId(OTHER_COMPANY);
    other.setName("Other d.o.o.");
    CompaniesRepository companies = mock(CompaniesRepository.class);
    when(companies.findById(COMPANY)).thenReturn(Optional.of(company));
    when(companies.findById(OTHER_COMPANY)).thenReturn(Optional.of(other));

    InstallationRepository installations = mock(InstallationRepository.class);
    when(installations.findById(SITE_A)).thenReturn(Optional.of(inst(SITE_A, COMPANY)));
    when(installations.findById(SITE_B)).thenReturn(Optional.of(inst(SITE_B, COMPANY)));
    when(installations.findById(300L)).thenReturn(Optional.of(inst(300L, OTHER_COMPANY)));

    CalculationRepository calculations = mock(CalculationRepository.class);
    when(calculations.findByCompany_Id(anyLong())).thenAnswer(i -> calcStore.stream()
        .filter(c -> c.getCompany().getId().equals(i.getArgument(0))).toList());
    when(calculations.findById(anyLong())).thenAnswer(i -> calcStore.stream()
        .filter(c -> c.getId().equals(i.getArgument(0))).findFirst());

    answers = mock(CalculationAnswerRepository.class);
    when(answers.findByCalculation_IdOrderByIdAsc(anyLong()))
        .thenAnswer(i -> answerStore.getOrDefault((Long) i.getArgument(0), List.of()));

    calc(41L, company, Map.of(
        "CBAM_PRODUCT_CATEGORY", List.of("Cement"),
        "CE_INSTALLATION_REF", List.of(String.valueOf(SITE_A)),
        "CBAM_PRODUCT_ENTRY", List.of("{\"product_name\":\"CEM II\",\"cn_code\":\"2523 29 00\",\"klinker_udio_posto\":\"80\"}"),
        "CE_PROCESS_ENTRY", List.of("{\"process_id\":\"P1\",\"naziv\":\"Cementni mlin\",\"kategorija\":\"CEMENT\","
            + "\"proizvodi\":[{\"cn_code\":\"2523 29 00\",\"kolicina\":\"500000\"}]}"),
        "CE_PRECURSOR_ENTRY", List.of("{\"process_id\":\"P1\",\"kategorija\":\"CEMENT_CLINKER\",\"cn_code\":\"2523 10 00\","
            + "\"izvor\":\"PURCHASED\",\"drzava\":\"Serbia\",\"postrojenje\":\"Clinker Works Beočin\"}")));
    calc(42L, company, Map.of(
        "CBAM_PRODUCT_CATEGORY", List.of("Iron and Steel"),
        "IS_INSTALLATION_REF", List.of(String.valueOf(SITE_B)),
        "CBAM_PRODUCT_ENTRY", List.of("{\"cn_code\":\"7208 51 20\"}")));

    service = new MonitoringPlanService(plans, fields, links, calcLinks, versions, installations,
        companies, calculations, answers, MpFixtures.M);
  }

  private static Installation inst(long id, long company) {
    Installation i = new Installation();
    i.setId(id);
    i.setCompanyId(company);
    i.setInstallationName("Plant " + id);
    i.setAddress("Address " + id);
    i.setCountry("Bosnia and Herzegovina");
    return i;
  }

  private void calc(long id, Companies company, Map<String, List<String>> byCode) {
    Calculation c = new Calculation();
    c.setId(id);
    c.setCompany(company);
    c.setStatus(Calculation.CalculationStatus.COMPLETED);
    calcStore.add(c);
    List<CalculationAnswer> list = new ArrayList<>();
    long aid = id * 100;
    for (Map.Entry<String, List<String>> e : byCode.entrySet()) {
      for (String v : e.getValue()) {
        list.add(answer(aid++, e.getKey(), v));
      }
    }
    answerStore.put(id, list);
  }

  private static CalculationAnswer answer(long id, String code, String text) {
    Question q = new Question();
    q.setId((long) code.hashCode());
    q.setCode(code);
    CalculationAnswer a = new CalculationAnswer();
    a.setId(id);
    a.setQuestion(q);
    a.setValueText(text);
    return a;
  }

  private void completeAndConfirm(Long planId) {
    PlanView v = service.get(user, planId);
    List<Patch> patches = new ArrayList<>();
    for (QuestionState q : v.questions()) {
      if (q.status() == Status.CONFIRM) {
        patches.add(new Patch(q.key(), null, true));
      } else if (q.status() == Status.ASK) {
        patches.add(new Patch(q.key(), MpFixtures.json("\"See procedure " + q.element() + "\""), true));
      }
    }
    v = service.autosave(user, planId, patches);
    service.confirmLinks(user, planId, v.links().stream().map(Link::key).toList(), true);
    service.confirm(user, planId);
  }

  @Test
  void createPrefillsOnlyTheSelectedSite_andResumesTheSamePlan() {
    PlanView v = service.createOrResume(user, SITE_A);
    assertThat(v.usedCalculationIds()).containsExactly(41L);
    String goods = v.fields().stream().filter(f -> f.key().equals(MpFieldKey.GOODS.key()))
        .findFirst().orElseThrow().value().toString();
    assertThat(goods).contains("2523 29 00").doesNotContain("7208");
    assertThat(service.createOrResume(user, SITE_A).plan().getId()).isEqualTo(v.plan().getId());
    assertThat(planStore).hasSize(1);
  }

  @Test
  void otherCompanyCannotCreateOrRead() {
    assertThatThrownBy(() -> service.createOrResume(user, 300L)).isInstanceOf(AccessDeniedException.class);
    Long planId = service.createOrResume(user, SITE_A).plan().getId();
    Actor stranger = new Actor(9L, OTHER_COMPANY, false);
    assertThatThrownBy(() -> service.get(stranger, planId)).isInstanceOf(AccessDeniedException.class);
  }

  @Test
  void confirmWithOpenItems_isRefused() {
    Long planId = service.createOrResume(user, SITE_A).plan().getId();
    assertThatThrownBy(() -> service.confirm(user, planId)).isInstanceOf(NotConfirmableException.class);
    assertThat(versionStore).isEmpty();
  }

  @Test
  void calculatorEditAfterConfirmation_keepsSnapshot_andOpensVersion2OnChange() {
    Long planId = service.createOrResume(user, SITE_A).plan().getId();
    completeAndConfirm(planId);
    MonitoringPlan plan = planStore.get(planId);
    assertThat(plan.getStatus()).isEqualTo(MonitoringPlanRules.STATUS_INTERNALLY_CONFIRMED);
    assertThat(versionStore).hasSize(1);
    String snapshot = versionStore.values().iterator().next().getSnapshotJson();
    assertThat(snapshot).contains("Clinker Works Beočin").contains(MonitoringPlanRules.RULE_VERSION)
        .contains("\"diagram\"");

    // Edit the calculator: new supplier.
    answerStore.get(41L).removeIf(a -> a.getQuestion().getCode().equals("CE_PRECURSOR_ENTRY"));
    answerStore.get(41L).add(answer(9999, "CE_PRECURSOR_ENTRY", "{\"process_id\":\"P1\",\"kategorija\":\"CEMENT_CLINKER\","
        + "\"cn_code\":\"2523 10 00\",\"izvor\":\"PURCHASED\",\"drzava\":\"Croatia\",\"postrojenje\":\"Other Clinker\"}"));

    // Reading the plan does not change anything.
    service.get(user, planId);
    assertThat(plan.getStatus()).isEqualTo(MonitoringPlanRules.STATUS_INTERNALLY_CONFIRMED);

    PlanView refreshed = service.refresh(user, planId);
    assertThat(versionStore).hasSize(1);
    assertThat(versionStore.values().iterator().next().getSnapshotJson()).isEqualTo(snapshot);
    assertThat(plan.getStatus()).isEqualTo(MonitoringPlanRules.STATUS_DRAFT);
    assertThat(plan.getVersionNo()).isEqualTo(2);
    assertThat(refreshed.questions().stream()
        .filter(q -> q.key().equals(MpFieldKey.PRECURSORS.key())).findFirst().orElseThrow().status())
        .isEqualTo(Status.CONFLICT);
    // Source records are never written by the plan.
    verify(answers, never()).save(any());
    assertThat(service.compare(user, planId, 1, 0)).isEmpty(); // conflict keeps the confirmed value
  }
}
