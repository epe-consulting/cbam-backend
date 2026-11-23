package com.cbam.backend.monitoringplan.service;

import com.cbam.backend.monitoringplan.MonitoringPlanRules;
import com.cbam.backend.monitoringplan.model.MpFieldKey;
import com.cbam.backend.monitoringplan.model.MpOrigin;
import com.cbam.backend.monitoringplan.model.MpRecords.ConflictValue;
import com.cbam.backend.monitoringplan.model.MpRecords.Field;
import com.cbam.backend.monitoringplan.model.MpRecords.Link;
import com.cbam.backend.monitoringplan.model.MpRecords.SourceRef;
import com.cbam.backend.monitoringplan.service.MpApplicabilityEngine.QuestionState;
import com.cbam.backend.monitoringplan.service.MpApplicabilityEngine.Status;
import com.cbam.backend.monitoringplan.service.MpBoundaryChecker.Issue;
import com.cbam.backend.monitoringplan.service.MpBoundaryChecker.Severity;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Pure plan operations (no persistence): autosave patches, merging a fresh prefill into a draft,
 * confirmation checks, snapshots and version comparison.
 */
public final class MpPlanLogic {

  private static final JsonNodeFactory F = JsonNodeFactory.instance;

  /** One autosave change. {@code value} null = keep the value; {@code confirmed} null = keep. */
  public record Patch(String key, JsonNode value, Boolean confirmed) {
  }

  public record ConfirmBlocker(String code, String subject) {
  }

  public record Diff(String key, int element, String change, JsonNode before, JsonNode after) {
  }

  private MpPlanLogic() {
  }

  /** Applies autosave patches. Unknown keys are rejected (no free-form fields). */
  public static Map<String, Field> applyPatches(Map<String, Field> fields, List<Patch> patches) {
    Map<String, Field> out = new LinkedHashMap<>(fields);
    for (Patch p : patches) {
      MpFieldKey k = MpFieldKey.ofKey(p.key());
      if (k == null || k == MpFieldKey.PLAN_DATE || k == MpFieldKey.PLAN_VERSION) {
        throw new IllegalArgumentException("Unknown or read-only plan field: " + p.key());
      }
      Field cur = out.get(p.key());
      if (p.value() != null) {
        boolean changed = cur == null || !p.value().equals(cur.value());
        List<SourceRef> sources = cur == null ? List.of() : cur.sources();
        out.put(p.key(), new Field(p.key(), k.element(), p.value(),
            changed ? MpOrigin.USER : cur.origin(), sources,
            p.confirmed() != null ? p.confirmed() : !changed && cur.confirmed(), false, List.of()));
      } else if (p.confirmed() != null) {
        if (cur == null || !cur.hasValue()) {
          throw new IllegalArgumentException("Nothing to confirm for " + p.key());
        }
        if (cur.conflict() && p.confirmed()) {
          throw new IllegalArgumentException(
              "Field " + p.key() + " is in conflict: choose or enter a value first");
        }
        out.put(p.key(), new Field(cur.key(), cur.element(), cur.value(), cur.origin(),
            cur.sources(), p.confirmed(), cur.conflict(), cur.conflicts()));
      }
    }
    return out;
  }

  /**
   * Merges a fresh prefill into the draft. Never overwrites USER values. A confirmed prefilled
   * value that the source changed becomes a conflict (old and new value kept); an unconfirmed
   * prefilled value is replaced.
   */
  public static Map<String, Field> mergeRefresh(Map<String, Field> draft,
      Map<String, Field> fresh) {
    Map<String, Field> out = new LinkedHashMap<>(draft);
    for (Field nf : fresh.values()) {
      Field cur = out.get(nf.key());
      if (cur == null || (!cur.hasValue() && cur.origin() != MpOrigin.USER)) {
        out.put(nf.key(), nf);
        continue;
      }
      if (cur.origin() == MpOrigin.USER || equalValue(cur, nf)) {
        continue;
      }
      if (cur.confirmed()) {
        List<ConflictValue> cv = new ArrayList<>();
        cv.add(new ConflictValue(cur.value(), cur.sources()));
        cv.add(new ConflictValue(nf.value(), nf.sources()));
        out.put(nf.key(), new Field(cur.key(), cur.element(), cur.value(), cur.origin(),
            cur.sources(), false, true, cv));
      } else {
        out.put(nf.key(), nf);
      }
    }
    return out;
  }

  private static boolean equalValue(Field a, Field b) {
    return a.value() != null && a.value().equals(b.value());
  }

  /** What prevents internal confirmation (empty = may be confirmed). */
  public static List<ConfirmBlocker> blockers(List<QuestionState> questions, List<Issue> issues,
      List<Link> links) {
    List<ConfirmBlocker> out = new ArrayList<>();
    for (QuestionState q : questions) {
      if (q.required() && q.open()) {
        out.add(new ConfirmBlocker("QUESTION_" + q.status(), q.key()));
      }
    }
    for (Issue i : issues) {
      if (i.severity() == Severity.ERROR) {
        out.add(new ConfirmBlocker("BOUNDARY_" + i.code(), i.subject()));
      }
    }
    for (Link l : links) {
      if (!l.confirmed()) {
        out.add(new ConfirmBlocker("LINK_UNCONFIRMED", l.key()));
      }
    }
    return out;
  }

  /** Sets element 1 (date and version number, A.5 el. 1) at confirmation. */
  public static Map<String, Field> withDateAndVersion(Map<String, Field> fields, LocalDate date,
      int versionNo) {
    Map<String, Field> out = new LinkedHashMap<>(fields);
    SourceRef src = new SourceRef("RULE", null, "plan", "Set at internal confirmation");
    out.put(MpFieldKey.PLAN_DATE.key(), new Field(MpFieldKey.PLAN_DATE.key(),
        MpFieldKey.PLAN_DATE.element(), F.textNode(date.toString()), MpOrigin.APP, List.of(src),
        true, false, List.of()));
    out.put(MpFieldKey.PLAN_VERSION.key(), new Field(MpFieldKey.PLAN_VERSION.key(),
        MpFieldKey.PLAN_VERSION.element(), F.numberNode(versionNo), MpOrigin.APP, List.of(src),
        true, false, List.of()));
    return out;
  }

  /** Immutable snapshot JSON: fields, links, diagram, warnings and rule version. */
  public static String snapshot(ObjectMapper mapper, long planId, long companyId,
      long installationId, int versionNo, Map<String, Field> fields, List<Link> links,
      List<Issue> issues, String confirmedAt) {
    ObjectNode s = F.objectNode();
    s.put("planId", planId);
    s.put("companyId", companyId);
    s.put("installationId", installationId);
    s.put("versionNo", versionNo);
    s.put("ruleVersion", MonitoringPlanRules.RULE_VERSION);
    s.put("status", MonitoringPlanRules.STATUS_INTERNALLY_CONFIRMED);
    s.put("verificationNote", MonitoringPlanRules.VERIFICATION_NOTE);
    s.put("confirmedAt", confirmedAt);
    s.set("fields", mapper.valueToTree(fields.values()));
    s.set("links", mapper.valueToTree(links));
    s.set("diagram", mapper.valueToTree(MpDiagramBuilder.build(links)));
    s.set("warnings", mapper.valueToTree(issues));
    try {
      return mapper.writeValueAsString(s);
    } catch (Exception e) {
      throw new IllegalStateException(e);
    }
  }

  /** Field values of a snapshot, by key. */
  public static Map<String, JsonNode> snapshotValues(ObjectMapper mapper, String snapshotJson) {
    Map<String, JsonNode> out = new LinkedHashMap<>();
    try {
      for (JsonNode f : mapper.readTree(snapshotJson).path("fields")) {
        out.put(f.path("key").asText(), f.path("value"));
      }
    } catch (Exception e) {
      throw new IllegalStateException("Unreadable snapshot", e);
    }
    return out;
  }

  /** Previous / new comparison of two versions (user brief, section 6). */
  public static List<Diff> compare(Map<String, JsonNode> before, Map<String, JsonNode> after) {
    Set<String> keys = new LinkedHashSet<>(before.keySet());
    keys.addAll(after.keySet());
    List<Diff> out = new ArrayList<>();
    for (String k : keys) {
      if (MpFieldKey.PLAN_DATE.key().equals(k) || MpFieldKey.PLAN_VERSION.key().equals(k)) {
        continue;
      }
      JsonNode b = before.get(k);
      JsonNode a = after.get(k);
      MpFieldKey fk = MpFieldKey.ofKey(k);
      int el = fk == null ? 0 : fk.element().number();
      if (b == null || b.isNull() || b.isMissingNode()) {
        if (a != null && !a.isNull() && !a.isMissingNode()) {
          out.add(new Diff(k, el, "ADDED", null, a));
        }
      } else if (a == null || a.isNull() || a.isMissingNode()) {
        out.add(new Diff(k, el, "REMOVED", b, null));
      } else if (!a.equals(b)) {
        out.add(new Diff(k, el, "CHANGED", b, a));
      }
    }
    return out;
  }

  /** Open items for the draft export (user brief, section 6: draft with open items marked). */
  public static ArrayNode openItems(List<QuestionState> questions) {
    ArrayNode arr = F.arrayNode();
    for (QuestionState q : questions) {
      if (q.status() != Status.NOT_APPLICABLE && q.open()) {
        arr.add(F.objectNode().put("key", q.key()).put("element", q.element())
            .put("status", q.status().name()).put("required", q.required()));
      }
    }
    return arr;
  }
}
