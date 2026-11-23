package com.cbam.backend.monitoringplan.service;

import com.cbam.backend.monitoringplan.model.MpFieldKey;
import com.cbam.backend.monitoringplan.model.MpGoodsCategory;
import com.cbam.backend.monitoringplan.model.MpRecords.Field;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Checks for MA Annex II A.5 el. 13 ("providing evidence that there is neither double counting
 * nor data gaps", 2025/2547 p. 32). MA = Implementing Regulation (EU) 2025/2547.
 */
public final class MpBoundaryChecker {

  public enum Severity { ERROR, WARNING }

  public record Issue(String code, Severity severity, String subject, String source) {
  }

  /** Categories with more than one route in MA Annex I point 3 (route must be named). */
  private static final Set<MpGoodsCategory> MULTI_ROUTE = EnumSet.of(
      MpGoodsCategory.SINTERED_ORE, MpGoodsCategory.PIG_IRON, MpGoodsCategory.CRUDE_STEEL,
      MpGoodsCategory.UNWROUGHT_ALUMINIUM, MpGoodsCategory.HYDROGEN, MpGoodsCategory.AMMONIA);

  private MpBoundaryChecker() {
  }

  public static List<Issue> check(Map<String, Field> fields) {
    List<Issue> issues = new ArrayList<>();
    JsonNode processes = value(fields, MpFieldKey.PROCESSES);
    JsonNode precursors = value(fields, MpFieldKey.PRECURSORS);

    Map<String, Set<String>> outputsByProcess = new HashMap<>();
    Map<String, Set<String>> processesByCn = new LinkedHashMap<>();
    Map<String, String> typeByProcess = new HashMap<>();
    for (JsonNode p : processes) {
      String key = p.path("key").asText();
      typeByProcess.put(key, p.path("type").asText());
      Set<String> outs = new LinkedHashSet<>();
      for (JsonNode o : p.path("outputs")) {
        String d = MpCnClassifier.digits(o.path("cn").asText());
        if (!d.isEmpty()) {
          outs.add(d);
          processesByCn.computeIfAbsent(d, x -> new LinkedHashSet<>()).add(key);
        }
      }
      outputsByProcess.put(key, outs);
      if (outs.isEmpty()) {
        // MA Annex II F: activity level = goods leaving the process.
        issues.add(new Issue("PROCESS_WITHOUT_OUTPUT", Severity.WARNING, key, "MA Annex II F"));
      }
      MpGoodsCategory cat = MpGoodsCategory.parse(p.path("category").asText());
      if (cat != null && MULTI_ROUTE.contains(cat) && p.path("routes").isEmpty()) {
        issues.add(new Issue("PROCESS_ROUTE_MISSING", Severity.WARNING, key,
            "MA Annex I point " + cat.annexIPoint() + "; MA Annex II A.5 el. 4"));
      }
    }
    // Same CN = same functional unit -> one production process (MA Art. 4(1), 4(2), 4(6)).
    processesByCn.forEach((cn, ps) -> {
      if (ps.size() > 1) {
        issues.add(new Issue("CN_IN_SEVERAL_PROCESSES", Severity.ERROR, cn + " " + ps,
            "MA Art. 4(1), 4(2), 4(6)"));
      }
    });

    for (JsonNode pr : precursors) {
      if (!"INTERNAL_PROCESS".equals(pr.path("source").asText())) {
        if (pr.path("supplierInstallation").asText("").isBlank()
            || pr.path("country").asText("").isBlank()) {
          // A.5 el. 14: name and country of origin of the suppliers; MA Annex II E(2)(a)-(b).
          issues.add(new Issue("PRECURSOR_SUPPLIER_INCOMPLETE", Severity.WARNING,
              pr.path("processKey").asText() + " " + pr.path("cn").asText(),
              "MA Annex II A.5 el. 14; MA Annex II E(2)"));
        }
        continue;
      }
      String to = pr.path("processKey").asText();
      String from = pr.path("sourceProcessKey").asText();
      String cn = MpCnClassifier.digits(pr.path("cn").asText());
      if (from.equals(to)) {
        // Inside one (joint) process the precursor is monitored jointly (MA Art. 4(9)); only
        // precursors from other processes / installations are added (MA Annex II E).
        issues.add(new Issue("PRECURSOR_FROM_SAME_PROCESS", Severity.ERROR, to + " " + cn,
            "MA Art. 4(9); MA Annex II E"));
      } else if (!outputsByProcess.containsKey(from)) {
        issues.add(new Issue("PRECURSOR_SOURCE_PROCESS_MISSING", Severity.ERROR, from,
            "MA Annex II A.5 el. 13, el. 14"));
      } else if (!cn.isEmpty() && !outputsByProcess.get(from).contains(cn)) {
        issues.add(new Issue("PRECURSOR_NOT_AN_OUTPUT_OF_SOURCE", Severity.WARNING,
            from + " -> " + to + " " + cn, "MA Annex II A.5 el. 13; MA Annex II E(1)"));
      }
    }

    // Own ammonia from own hydrogen: the hydrogen must reach the ammonia process as an internal
    // precursor, or both must be one joint process (MA Annex I 3.6.1; Art. 4(9)).
    if ("OWN_AMMONIA".equals(text(fields, MpFieldKey.HYDROGEN_USE))) {
      boolean linked = false;
      for (JsonNode pr : precursors) {
        if ("INTERNAL_PROCESS".equals(pr.path("source").asText())
            && MpCnClassifier.category(pr.path("cn").asText()).orElse(null)
            == MpGoodsCategory.HYDROGEN) {
          linked = true;
        }
      }
      boolean joint = false;
      for (JsonNode p : processes) {
        Set<String> covered = new LinkedHashSet<>();
        p.path("coveredCategories").forEach(c -> covered.add(c.asText()));
        if ("JOINT".equals(p.path("type").asText()) && covered.contains("HYDROGEN")
            && covered.contains("AMMONIA")) {
          joint = true;
        }
      }
      if (!linked && !joint) {
        issues.add(new Issue("HYDROGEN_TO_AMMONIA_LINK_MISSING", Severity.ERROR, "hydrogen",
            "MA Annex I 3.6.1; MA Art. 4(9); MA Annex II A.5 el. 13"));
      }
    }

    // The same source stream in two processes: possible double counting unless metered separately.
    Map<String, Set<String>> streamProcesses = new LinkedHashMap<>();
    for (JsonNode s : value(fields, MpFieldKey.SOURCE_STREAMS)) {
      String k = s.path("kind").asText() + ":" + s.path("name").asText().toLowerCase();
      streamProcesses.computeIfAbsent(k, x -> new LinkedHashSet<>())
          .add(s.path("processKey").asText());
    }
    streamProcesses.forEach((k, ps) -> {
      if (ps.size() > 1) {
        issues.add(new Issue("SOURCE_STREAM_IN_SEVERAL_PROCESSES", Severity.WARNING,
            k + " " + ps, "MA Annex II B.1; MA Annex II A.5 el. 9, el. 13"));
      }
    });
    return issues;
  }

  private static JsonNode value(Map<String, Field> fields, MpFieldKey k) {
    Field f = fields.get(k.key());
    return f == null || f.value() == null
        ? com.fasterxml.jackson.databind.node.MissingNode.getInstance() : f.value();
  }

  private static String text(Map<String, Field> fields, MpFieldKey k) {
    JsonNode v = value(fields, k);
    return v.isTextual() ? v.asText() : null;
  }
}
