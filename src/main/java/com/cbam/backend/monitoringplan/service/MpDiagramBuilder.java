package com.cbam.backend.monitoringplan.service;

import com.cbam.backend.monitoringplan.model.MpRecords.Link;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Diagram model for MA Annex II A.5 el. 13 (2025/2547, p. 32), built only from confirmed links
 * (user brief: "diagram generated from the confirmed process links"). Rendering (SVG, document)
 * is done by the frontend / export.
 */
public final class MpDiagramBuilder {

  public record Node(String id, String kind, String label) {
  }

  public record Edge(String from, String to, String type, String material) {
  }

  public record Diagram(List<Node> nodes, List<Edge> edges, int unconfirmedLinks) {
  }

  private MpDiagramBuilder() {
  }

  public static Diagram build(List<Link> links) {
    Map<String, Node> nodes = new LinkedHashMap<>();
    List<Edge> edges = new ArrayList<>();
    int pending = 0;
    for (Link l : links) {
      if (!l.confirmed()) {
        pending++;
        continue;
      }
      nodes.computeIfAbsent(l.from(), MpDiagramBuilder::node);
      nodes.computeIfAbsent(l.to(), MpDiagramBuilder::node);
      edges.add(new Edge(l.from(), l.to(), l.type().name(), l.material()));
    }
    return new Diagram(new ArrayList<>(nodes.values()), edges, pending);
  }

  private static Node node(String id) {
    int i = id.indexOf(':');
    String prefix = i > 0 ? id.substring(0, i) : "";
    String rest = i > 0 ? id.substring(i + 1) : id;
    String kind = switch (prefix) {
      case "P" -> "PROCESS";
      case "SUPPLIER" -> "SUPPLIER";
      case "OUT" -> "OUTPUT";
      case "ELECTRICITY" -> "ELECTRICITY_SOURCE";
      case "PARTNER" -> "PARTNER_INSTALLATION";
      default -> "OTHER";
    };
    return new Node(id, kind, rest.replace('|', ' ').trim());
  }
}
