package com.cbam.backend.monitoringplan;

import com.cbam.backend.monitoringplan.model.MpFieldKey;
import com.cbam.backend.monitoringplan.model.MpOrigin;
import com.cbam.backend.monitoringplan.model.MpRecords.AnswerText;
import com.cbam.backend.monitoringplan.model.MpRecords.CalcSource;
import com.cbam.backend.monitoringplan.model.MpRecords.Field;
import com.cbam.backend.monitoringplan.model.MpRecords.Site;
import com.cbam.backend.monitoringplan.model.MpRecords.SourceData;
import com.cbam.backend.monitoringplan.service.MpApplicabilityEngine;
import com.cbam.backend.monitoringplan.service.MpApplicabilityEngine.QuestionState;
import com.cbam.backend.monitoringplan.service.MpApplicabilityEngine.Status;
import com.cbam.backend.monitoringplan.service.MpPrefillEngine;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Test data for the monitoring plan. Answer JSON follows the calculator contracts
 * (docs/steel-api-contract.md §2, docs/cement-api-contract.md §2,
 * docs/aluminium2-implementation-spec.md §4). Process names / routes follow the structure of the
 * official examples in docs/cbam-sources/communication-templates (shape only: the sources have no
 * worked example of a monitoring plan).
 */
public final class MpFixtures {

  public static final ObjectMapper M = new ObjectMapper();
  public static final long COMPANY = 10L;
  public static final long OTHER_COMPANY = 20L;
  public static final long SITE_A = 100L;
  public static final long SITE_B = 200L;

  private MpFixtures() {
  }

  public static Site site(long installationId) {
    return new Site(COMPANY, "Panonia Test d.o.o.", "Bosnia and Herzegovina", "4200000000000",
        "A. Operator", installationId, COMPANY, "Plant " + installationId, "Industrijska 1, Tuzla",
        "Bosnia and Herzegovina", "BATZL", "44.5384", "18.6671", "BA-INST-" + installationId);
  }

  /** Builder of one calculation's answers. */
  public static final class Calc {
    private final long id;
    private final long company;
    private final String category;
    private Long installationRef;
    private boolean linked;
    private boolean completed = true;
    private final Map<String, List<AnswerText>> answers = new LinkedHashMap<>();
    private long nextAnswerId;

    public Calc(long id, long company, String category) {
      this.id = id;
      this.company = company;
      this.category = category;
      this.nextAnswerId = id * 1000;
      add("CBAM_PRODUCT_CATEGORY", category);
    }

    public Calc site(Long installationRef) {
      this.installationRef = installationRef;
      String prefix = category.startsWith("Iron") ? "IS_" : category.equals("Cement") ? "CE_"
          : category.equals("Aluminium II") ? "AL2_" : null;
      if (prefix != null && installationRef != null) {
        add(prefix + "INSTALLATION_REF", String.valueOf(installationRef));
      }
      return this;
    }

    public Calc linked() {
      this.linked = true;
      return this;
    }

    public Calc draft() {
      this.completed = false;
      return this;
    }

    public Calc add(String code, String json) {
      answers.computeIfAbsent(code, k -> new ArrayList<>())
          .add(new AnswerText(nextAnswerId++, json));
      return this;
    }

    public Calc replace(String code, String json) {
      answers.remove(code);
      return add(code, json);
    }

    public CalcSource build() {
      return new CalcSource(id, company, category, installationRef, linked, completed,
          answers, OffsetDateTime.parse("2026-11-01T10:00:00Z"));
    }
  }

  public static Map<String, Field> prefill(long installationId, Calc... calcs) {
    List<CalcSource> list = new ArrayList<>();
    for (Calc c : calcs) {
      list.add(c.build());
    }
    return new MpPrefillEngine(M)
        .prefill(new SourceData(site(installationId), list, null, null, null)).fields();
  }

  public static Map<String, QuestionState> questions(Map<String, Field> fields) {
    Map<String, QuestionState> out = new LinkedHashMap<>();
    for (QuestionState q : MpApplicabilityEngine.evaluate(fields)) {
      out.put(q.key(), q);
    }
    return out;
  }

  public static Status status(Map<String, Field> fields, MpFieldKey k) {
    return questions(fields).get(k.key()).status();
  }

  public static JsonNode json(String s) {
    try {
      return M.readTree(s);
    } catch (Exception e) {
      throw new IllegalArgumentException(s, e);
    }
  }

  /** A field entered by the user (for sectors without a calculator in the app). */
  public static void user(Map<String, Field> fields, MpFieldKey k, String jsonValue) {
    fields.put(k.key(), new Field(k.key(), k.element(), json(jsonValue), MpOrigin.USER, List.of(),
        false, false, List.of()));
  }
}
