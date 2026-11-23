package com.cbam.backend.monitoringplan.service;

import com.cbam.backend.monitoringplan.model.MpFieldKey;
import com.cbam.backend.monitoringplan.model.MpGoodsCategory;
import com.cbam.backend.monitoringplan.model.MpOrigin;
import com.cbam.backend.monitoringplan.model.MpRecords.Field;
import com.cbam.backend.monitoringplan.model.MpRecords.FlowType;
import com.cbam.backend.monitoringplan.model.MpRecords.Link;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Derives the process links of the plan from the plan fields (processes, precursors, heat, waste
 * gases, electricity). Links feed the diagram of MA Annex II A.5 el. 13 (2025/2547, p. 32) and are
 * shown only after the user confirmed them. Confirmations are kept by link key.
 */
public final class MpLinkDeriver {

  public static final String DELIVERED = "OUT:DELIVERED";

  private MpLinkDeriver() {
  }

  public static List<Link> derive(Map<String, Field> fields, Set<String> confirmedKeys) {
    Map<String, Link> out = new LinkedHashMap<>();
    Field processes = fields.get(MpFieldKey.PROCESSES.key());
    Field precursors = fields.get(MpFieldKey.PRECURSORS.key());
    String h2Use = text(fields, MpFieldKey.HYDROGEN_USE);

    if (precursors != null && precursors.hasValue()) {
      for (JsonNode p : precursors.value()) {
        String to = p.path("processKey").asText();
        String cn = p.path("cn").asText();
        if ("INTERNAL_PROCESS".equals(p.path("source").asText())) {
          String from = p.path("sourceProcessKey").asText();
          add(out, from, to, FlowType.INTERNAL_PRECURSOR, cn, cn, origin(precursors), confirmedKeys);
        } else {
          String from = "SUPPLIER:" + p.path("supplierInstallation").asText("?") + "|"
              + p.path("country").asText("?");
          add(out, from, to, FlowType.PURCHASED_PRECURSOR, cn, cn, origin(precursors),
              confirmedKeys);
        }
      }
    }
    if (processes != null && processes.hasValue()) {
      for (JsonNode pr : processes.value()) {
        for (JsonNode o : pr.path("outputs")) {
          String cn = o.path("cn").asText();
          boolean hydrogen = MpCnClassifier.category(cn).orElse(null) == MpGoodsCategory.HYDROGEN;
          // Hydrogen used only for own ammonia leaves the process only as internal precursor
          // (MA Annex I 3.6.1; Art. 4(9)); it is not shown as delivered.
          if (hydrogen && "OWN_AMMONIA".equals(h2Use)) {
            continue;
          }
          add(out, pr.path("key").asText(), DELIVERED, FlowType.GOODS_DELIVERED, cn, cn,
              origin(processes), confirmedKeys);
        }
      }
    }
    flows(out, fields, MpFieldKey.HEAT_FLOWS, "PARTNER:HEAT", FlowType.HEAT_IMPORT,
        FlowType.HEAT_EXPORT, "heat", confirmedKeys);
    flows(out, fields, MpFieldKey.WASTE_GASES, "PARTNER:WASTE_GAS", FlowType.WASTE_GAS_IMPORT,
        FlowType.WASTE_GAS_EXPORT, "waste gas", confirmedKeys);
    Field el = fields.get(MpFieldKey.ELECTRICITY_CONSUMPTION.key());
    if (el != null && el.hasValue()) {
      for (JsonNode e : el.value()) {
        String from = "ELECTRICITY:" + e.path("source").asText("?") + "|"
            + e.path("country").asText("");
        add(out, from, e.path("processKey").asText(), FlowType.ELECTRICITY_IMPORT, "electricity",
            null, origin(el), confirmedKeys);
      }
    }
    return new ArrayList<>(out.values());
  }

  private static void flows(Map<String, Link> out, Map<String, Field> fields, MpFieldKey k,
      String partner, FlowType in, FlowType ex, String material, Set<String> confirmed) {
    Field f = fields.get(k.key());
    if (f == null || f.value() == null) {
      return;
    }
    for (JsonNode r : f.value().path("rows")) {
      String pk = r.path("processKey").asText();
      String dir = r.path("direction").asText();
      if ("IMPORT".equals(dir) || "INPUT".equals(dir)) {
        add(out, partner, pk, in, material, null, origin(f), confirmed);
      } else if ("EXPORT".equals(dir) || "OUTPUT".equals(dir)) {
        add(out, pk, partner, ex, material, null, origin(f), confirmed);
      }
    }
  }

  public static String key(String from, String to, FlowType type, String material) {
    return type + "|" + from + "|" + to + "|" + (material == null ? "" : material);
  }

  private static void add(Map<String, Link> out, String from, String to, FlowType type,
      String material, String cn, MpOrigin origin, Set<String> confirmed) {
    String k = key(from, to, type, material);
    out.putIfAbsent(k, new Link(k, from, to, type, material, cn, origin, List.of(),
        confirmed.contains(k)));
  }

  private static MpOrigin origin(Field f) {
    return f.origin();
  }

  private static String text(Map<String, Field> fields, MpFieldKey k) {
    Field f = fields.get(k.key());
    return f == null || f.value() == null || !f.value().isTextual() ? null : f.value().asText();
  }
}
