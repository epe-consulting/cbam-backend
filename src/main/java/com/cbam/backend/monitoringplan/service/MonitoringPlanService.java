package com.cbam.backend.monitoringplan.service;

import com.cbam.backend.calculation.persistence.entity.Calculation;
import com.cbam.backend.calculation.repository.CalculationRepository;
import com.cbam.backend.calculation_answer.persistence.entity.CalculationAnswer;
import com.cbam.backend.calculation_answer.repository.CalculationAnswerRepository;
import com.cbam.backend.company.persistence.entity.Companies;
import com.cbam.backend.company.repository.CompaniesRepository;
import com.cbam.backend.installation.persistence.entity.Installation;
import com.cbam.backend.installation.repository.InstallationRepository;
import com.cbam.backend.monitoringplan.MonitoringPlanRules;
import com.cbam.backend.monitoringplan.model.MpFieldKey;
import com.cbam.backend.monitoringplan.model.MpOrigin;
import com.cbam.backend.monitoringplan.model.MpRecords.AnswerText;
import com.cbam.backend.monitoringplan.model.MpRecords.CalcSource;
import com.cbam.backend.monitoringplan.model.MpRecords.ConflictValue;
import com.cbam.backend.monitoringplan.model.MpRecords.Field;
import com.cbam.backend.monitoringplan.model.MpRecords.Link;
import com.cbam.backend.monitoringplan.model.MpRecords.PrefillResult;
import com.cbam.backend.monitoringplan.model.MpRecords.Site;
import com.cbam.backend.monitoringplan.model.MpRecords.SourceData;
import com.cbam.backend.monitoringplan.model.MpRecords.SourceRef;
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
import com.cbam.backend.monitoringplan.service.MpApplicabilityEngine.QuestionState;
import com.cbam.backend.monitoringplan.service.MpBoundaryChecker.Issue;
import com.cbam.backend.monitoringplan.service.MpPlanLogic.ConfirmBlocker;
import com.cbam.backend.monitoringplan.service.MpPlanLogic.Patch;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Monitoring plan use cases. Source records (companies, installations, calculations, answers,
 * results) are only read; the plan tables are the only ones written.
 */
@Service
public class MonitoringPlanService {

  /** The acting user. {@code companyId} null for users without a company. */
  public record Actor(Long userId, Long companyId, boolean admin) {
  }

  /** Thrown when a plan cannot be internally confirmed yet. */
  public static class NotConfirmableException extends RuntimeException {
    private final transient List<ConfirmBlocker> blockers;

    public NotConfirmableException(List<ConfirmBlocker> blockers) {
      super("Plan cannot be confirmed: " + blockers.size() + " open item(s)");
      this.blockers = blockers;
    }

    public List<ConfirmBlocker> blockers() {
      return blockers;
    }
  }

  /** Full view of a plan for the UI. */
  public record PlanView(MonitoringPlan plan, String verificationNote, List<Field> fields,
      List<QuestionState> questions, List<Issue> issues, List<Link> links,
      MpDiagramBuilder.Diagram diagram, List<Long> usedCalculationIds,
      List<Long> linkedCalculationIds, List<Integer> versions) {
  }

  private static final List<String> INSTALLATION_REF_CODES =
      List.of("IS_INSTALLATION_REF", "CE_INSTALLATION_REF", "AL2_INSTALLATION_REF");

  private final MonitoringPlanRepository plans;
  private final MonitoringPlanFieldRepository fieldRepo;
  private final MonitoringPlanProcessLinkRepository linkRepo;
  private final MonitoringPlanCalcLinkRepository calcLinkRepo;
  private final MonitoringPlanVersionRepository versionRepo;
  private final InstallationRepository installations;
  private final CompaniesRepository companies;
  private final CalculationRepository calculations;
  private final CalculationAnswerRepository answers;
  private final ObjectMapper mapper;
  private final MpPrefillEngine engine;

  public MonitoringPlanService(MonitoringPlanRepository plans,
      MonitoringPlanFieldRepository fieldRepo, MonitoringPlanProcessLinkRepository linkRepo,
      MonitoringPlanCalcLinkRepository calcLinkRepo, MonitoringPlanVersionRepository versionRepo,
      InstallationRepository installations, CompaniesRepository companies,
      CalculationRepository calculations, CalculationAnswerRepository answers,
      ObjectMapper mapper) {
    this.plans = plans;
    this.fieldRepo = fieldRepo;
    this.linkRepo = linkRepo;
    this.calcLinkRepo = calcLinkRepo;
    this.versionRepo = versionRepo;
    this.installations = installations;
    this.companies = companies;
    this.calculations = calculations;
    this.answers = answers;
    this.mapper = mapper;
    this.engine = new MpPrefillEngine(mapper);
  }

  // ------------------------------------------------------------------ use cases

  /** "Kreiraj plan": resumes the installation's plan if one exists, else creates a prefilled draft. */
  @Transactional
  public PlanView createOrResume(Actor actor, Long installationId) {
    Installation inst = installations.findById(installationId)
        .orElseThrow(() -> new IllegalArgumentException("Installation not found"));
    assertCompany(actor, inst.getCompanyId());
    List<MonitoringPlan> existing = plans.findByInstallationIdOrderByIdDesc(installationId);
    if (!existing.isEmpty()) {
      return view(existing.get(0));
    }
    MonitoringPlan plan = new MonitoringPlan();
    plan.setCompanyId(inst.getCompanyId());
    plan.setInstallationId(installationId);
    plan.setRuleVersion(MonitoringPlanRules.RULE_VERSION);
    plan.setCreatedByUserId(actor.userId());
    plan.setModifiedByUserId(actor.userId());
    plan = plans.save(plan);
    PrefillResult r = engine.prefill(sourceData(plan));
    saveFields(plan, new LinkedHashMap<>(), r.fields());
    return view(plan);
  }

  public List<MonitoringPlan> listForInstallation(Actor actor, Long installationId) {
    Installation inst = installations.findById(installationId)
        .orElseThrow(() -> new IllegalArgumentException("Installation not found"));
    assertCompany(actor, inst.getCompanyId());
    return plans.findByInstallationIdOrderByIdDesc(installationId);
  }

  public PlanView get(Actor actor, Long planId) {
    return view(load(actor, planId));
  }

  /** Autosave. A change after internal confirmation opens the next version. */
  @Transactional
  public PlanView autosave(Actor actor, Long planId, List<Patch> patches) {
    MonitoringPlan plan = load(actor, planId);
    Map<String, Field> before = fields(plan);
    Map<String, Field> after = MpPlanLogic.applyPatches(before, patches);
    saveFields(plan, before, after);
    touch(plan, actor, !before.equals(after));
    return view(plan);
  }

  /** Confirms (or un-confirms) process links; only confirmed links enter the diagram. */
  @Transactional
  public PlanView confirmLinks(Actor actor, Long planId, List<String> linkKeys, boolean confirmed) {
    MonitoringPlan plan = load(actor, planId);
    Map<String, MonitoringPlanProcessLink> stored = new LinkedHashMap<>();
    linkRepo.findByPlanIdOrderByIdAsc(planId).forEach(l -> stored.put(l.getLinkKey(), l));
    boolean changed = false;
    for (Link l : MpLinkDeriver.derive(fields(plan), confirmedKeys(planId))) {
      if (!linkKeys.contains(l.key())) {
        continue;
      }
      MonitoringPlanProcessLink e = stored.getOrDefault(l.key(), new MonitoringPlanProcessLink());
      e.setPlanId(planId);
      e.setLinkKey(l.key());
      e.setFromNode(l.from());
      e.setToNode(l.to());
      e.setFlowType(l.type().name());
      e.setMaterial(l.material());
      e.setCnCode(l.cnCode());
      e.setOrigin(l.origin().name());
      changed |= !Boolean.valueOf(confirmed).equals(e.getConfirmed());
      e.setConfirmed(confirmed);
      linkRepo.save(e);
    }
    touch(plan, actor, changed);
    return view(plan);
  }

  /** Documented link to a calculation of the same company (e.g. without installation answer). */
  @Transactional
  public PlanView linkCalculation(Actor actor, Long planId, Long calculationId, String note) {
    MonitoringPlan plan = load(actor, planId);
    Calculation calc = calculations.findById(calculationId)
        .orElseThrow(() -> new IllegalArgumentException("Calculation not found"));
    if (calc.getCompany() == null || !plan.getCompanyId().equals(calc.getCompany().getId())) {
      throw new AccessDeniedException("Calculation belongs to another company");
    }
    if (calcLinkRepo.findByPlanIdAndCalculationId(planId, calculationId).isEmpty()) {
      MonitoringPlanCalcLink l = new MonitoringPlanCalcLink();
      l.setPlanId(planId);
      l.setCalculationId(calculationId);
      l.setNote(note);
      l.setLinkedByUserId(actor.userId());
      calcLinkRepo.save(l);
    }
    return refresh(actor, planId);
  }

  /** Re-reads the app data into the draft (USER values are never overwritten). */
  @Transactional
  public PlanView refresh(Actor actor, Long planId) {
    MonitoringPlan plan = load(actor, planId);
    Map<String, Field> before = fields(plan);
    PrefillResult r = engine.prefill(sourceData(plan));
    Map<String, Field> after = MpPlanLogic.mergeRefresh(before, r.fields());
    saveFields(plan, before, after);
    touch(plan, actor, !before.equals(after));
    return view(plan);
  }

  /** Internal confirmation ("Interno potvrđen"): stores an immutable snapshot of this version. */
  @Transactional
  public PlanView confirm(Actor actor, Long planId) {
    MonitoringPlan plan = load(actor, planId);
    if (MonitoringPlanRules.STATUS_INTERNALLY_CONFIRMED.equals(plan.getStatus())) {
      return view(plan);
    }
    Map<String, Field> f = fields(plan);
    List<Link> links = MpLinkDeriver.derive(f, confirmedKeys(planId));
    List<Issue> issues = MpBoundaryChecker.check(f);
    List<ConfirmBlocker> blockers =
        MpPlanLogic.blockers(MpApplicabilityEngine.evaluate(f), issues, links);
    if (!blockers.isEmpty()) {
      throw new NotConfirmableException(blockers);
    }
    OffsetDateTime now = OffsetDateTime.now();
    Map<String, Field> withMeta =
        MpPlanLogic.withDateAndVersion(f, now.toLocalDate(), plan.getVersionNo());
    saveFields(plan, f, withMeta);
    MonitoringPlanVersion v = new MonitoringPlanVersion();
    v.setPlanId(planId);
    v.setVersionNo(plan.getVersionNo());
    v.setRuleVersion(MonitoringPlanRules.RULE_VERSION);
    v.setSnapshotJson(MpPlanLogic.snapshot(mapper, planId, plan.getCompanyId(),
        plan.getInstallationId(), plan.getVersionNo(), withMeta, links, issues, now.toString()));
    v.setConfirmedByUserId(actor.userId());
    v.setConfirmedAt(now);
    versionRepo.save(v);
    plan.setStatus(MonitoringPlanRules.STATUS_INTERNALLY_CONFIRMED);
    plan.setRuleVersion(MonitoringPlanRules.RULE_VERSION);
    plan.setModifiedByUserId(actor.userId());
    plan.setModifiedAt(now);
    plans.save(plan);
    return view(plan);
  }

  public List<MonitoringPlanVersion> versions(Actor actor, Long planId) {
    load(actor, planId);
    return versionRepo.findByPlanIdOrderByVersionNoAsc(planId);
  }

  public MonitoringPlanVersion version(Actor actor, Long planId, int versionNo) {
    load(actor, planId);
    return versionRepo.findByPlanIdAndVersionNo(planId, versionNo)
        .orElseThrow(() -> new IllegalArgumentException("Version not found"));
  }

  /** Compares two confirmed versions; {@code to} = 0 compares with the current draft. */
  public List<MpPlanLogic.Diff> compare(Actor actor, Long planId, int from, int to) {
    MonitoringPlan plan = load(actor, planId);
    Map<String, JsonNode> before = MpPlanLogic.snapshotValues(mapper,
        version(actor, planId, from).getSnapshotJson());
    Map<String, JsonNode> after;
    if (to == 0) {
      after = new LinkedHashMap<>();
      for (Field f : fields(plan).values()) {
        after.put(f.key(), f.value());
      }
    } else {
      after = MpPlanLogic.snapshotValues(mapper, version(actor, planId, to).getSnapshotJson());
    }
    return MpPlanLogic.compare(before, after);
  }

  // ------------------------------------------------------------------ internals

  private void touch(MonitoringPlan plan, Actor actor, boolean changed) {
    if (!changed) {
      return;
    }
    if (MonitoringPlanRules.STATUS_INTERNALLY_CONFIRMED.equals(plan.getStatus())) {
      // A change after confirmation starts the next version; the snapshot stays unchanged.
      plan.setStatus(MonitoringPlanRules.STATUS_DRAFT);
      plan.setVersionNo(plan.getVersionNo() + 1);
    }
    plan.setModifiedByUserId(actor.userId());
    plan.setModifiedAt(OffsetDateTime.now());
    plans.save(plan);
  }

  private MonitoringPlan load(Actor actor, Long planId) {
    MonitoringPlan plan = plans.findById(planId)
        .orElseThrow(() -> new IllegalArgumentException("Plan not found"));
    assertCompany(actor, plan.getCompanyId());
    return plan;
  }

  static void assertCompany(Actor actor, Long companyId) {
    if (actor.admin()) {
      return;
    }
    if (actor.companyId() == null || !actor.companyId().equals(companyId)) {
      throw new AccessDeniedException("You can only access monitoring plans of your own company");
    }
  }

  private Set<String> confirmedKeys(Long planId) {
    Set<String> out = new HashSet<>();
    for (MonitoringPlanProcessLink l : linkRepo.findByPlanIdOrderByIdAsc(planId)) {
      if (Boolean.TRUE.equals(l.getConfirmed())) {
        out.add(l.getLinkKey());
      }
    }
    return out;
  }

  private PlanView view(MonitoringPlan plan) {
    Map<String, Field> f = fields(plan);
    List<Link> links = MpLinkDeriver.derive(f, confirmedKeys(plan.getId()));
    PrefillResult r = engine.prefill(sourceData(plan));
    List<Long> linked = new ArrayList<>();
    calcLinkRepo.findByPlanId(plan.getId()).forEach(l -> linked.add(l.getCalculationId()));
    List<Integer> versions = new ArrayList<>();
    versionRepo.findByPlanIdOrderByVersionNoAsc(plan.getId())
        .forEach(v -> versions.add(v.getVersionNo()));
    return new PlanView(plan, MonitoringPlanRules.VERIFICATION_NOTE, new ArrayList<>(f.values()),
        MpApplicabilityEngine.evaluate(f), MpBoundaryChecker.check(f), links,
        MpDiagramBuilder.build(links), r.usedCalculationIds(), linked, versions);
  }

  /** Read-only source data of the plan's company and installation. */
  SourceData sourceData(MonitoringPlan plan) {
    Installation inst = installations.findById(plan.getInstallationId())
        .orElseThrow(() -> new IllegalArgumentException("Installation not found"));
    Companies c = companies.findById(plan.getCompanyId())
        .orElseThrow(() -> new IllegalArgumentException("Company not found"));
    Site site = new Site(c.getId(), c.getName(), c.getCountry(), c.getRegistrationNumber(),
        c.getContactPerson(), inst.getId(), inst.getCompanyId(), inst.getInstallationName(),
        inst.getAddress(), inst.getCountry(), inst.getUnLocode(),
        inst.getLatitude() == null ? null : inst.getLatitude().toPlainString(),
        inst.getLongitude() == null ? null : inst.getLongitude().toPlainString(),
        inst.getCbamRegistryInstallationId());
    Set<Long> linked = new HashSet<>();
    if (plan.getId() != null) {
      calcLinkRepo.findByPlanId(plan.getId()).forEach(l -> linked.add(l.getCalculationId()));
    }
    List<CalcSource> calcs = new ArrayList<>();
    // Only the plan's company (repository filter); installation filter in MpPrefillEngine.
    for (Calculation calc : calculations.findByCompany_Id(plan.getCompanyId())) {
      calcs.add(toSource(calc, linked.contains(calc.getId())));
    }
    return new SourceData(site, calcs, null, null, null);
  }

  private CalcSource toSource(Calculation calc, boolean linked) {
    Map<String, List<AnswerText>> byCode = new LinkedHashMap<>();
    for (CalculationAnswer a : answers.findByCalculation_IdOrderByIdAsc(calc.getId())) {
      if (a.getQuestion() == null || a.getQuestion().getCode() == null) {
        continue;
      }
      String text = a.getValueText();
      if ((text == null || text.isBlank()) && a.getSelectedOption() != null) {
        text = a.getSelectedOption().getCode();
      }
      byCode.computeIfAbsent(a.getQuestion().getCode(), k -> new ArrayList<>())
          .add(new AnswerText(a.getId(), text));
    }
    String category = latest(byCode, "CBAM_PRODUCT_CATEGORY");
    Long ref = null;
    for (String code : INSTALLATION_REF_CODES) {
      String v = latest(byCode, code);
      if (v != null && v.trim().matches("\\d+")) {
        ref = Long.valueOf(v.trim());
      }
    }
    boolean completed = calc.getStatus() == Calculation.CalculationStatus.COMPLETED;
    return new CalcSource(calc.getId(), calc.getCompany() == null ? null : calc.getCompany().getId(),
        category, ref, linked, completed, byCode, calc.getModifiedAt());
  }

  private static String latest(Map<String, List<AnswerText>> byCode, String code) {
    List<AnswerText> l = byCode.get(code);
    return l == null || l.isEmpty() ? null : l.get(l.size() - 1).text();
  }

  Map<String, Field> fields(MonitoringPlan plan) {
    Map<String, Field> out = new LinkedHashMap<>();
    for (MonitoringPlanField e : fieldRepo.findByPlanIdOrderByIdAsc(plan.getId())) {
      out.put(e.getFieldKey(), toField(e));
    }
    return out;
  }

  private Field toField(MonitoringPlanField e) {
    try {
      MpFieldKey k = MpFieldKey.ofKey(e.getFieldKey());
      JsonNode v = e.getValueJson() == null ? null : mapper.readTree(e.getValueJson());
      List<SourceRef> src = e.getSourcesJson() == null ? List.of()
          : mapper.readValue(e.getSourcesJson(), new TypeReference<List<SourceRef>>() { });
      List<ConflictValue> cv = e.getConflictJson() == null ? List.of()
          : mapper.readValue(e.getConflictJson(), new TypeReference<List<ConflictValue>>() { });
      return new Field(e.getFieldKey(), k == null ? null : k.element(), v,
          MpOrigin.valueOf(e.getOrigin()), src, Boolean.TRUE.equals(e.getConfirmed()),
          Boolean.TRUE.equals(e.getConflict()), cv);
    } catch (Exception ex) {
      throw new IllegalStateException("Unreadable plan field " + e.getFieldKey(), ex);
    }
  }

  private void saveFields(MonitoringPlan plan, Map<String, Field> before,
      Map<String, Field> after) {
    for (Field f : after.values()) {
      if (f.equals(before.get(f.key()))) {
        continue;
      }
      MonitoringPlanField e = fieldRepo.findByPlanIdAndFieldKey(plan.getId(), f.key())
          .orElseGet(MonitoringPlanField::new);
      e.setPlanId(plan.getId());
      e.setFieldKey(f.key());
      e.setElementNo(f.element() == null ? 0 : f.element().number());
      try {
        e.setValueJson(f.value() == null ? null : mapper.writeValueAsString(f.value()));
        e.setSourcesJson(mapper.writeValueAsString(f.sources()));
        e.setConflictJson(f.conflicts().isEmpty() ? null : mapper.writeValueAsString(f.conflicts()));
      } catch (Exception ex) {
        throw new IllegalStateException(ex);
      }
      e.setOrigin(f.origin().name());
      e.setConfirmed(f.confirmed());
      e.setConflict(f.conflict());
      e.setModifiedAt(OffsetDateTime.now());
      fieldRepo.save(e);
    }
  }
}
