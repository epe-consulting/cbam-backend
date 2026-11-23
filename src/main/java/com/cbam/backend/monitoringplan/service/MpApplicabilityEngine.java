package com.cbam.backend.monitoringplan.service;

import com.cbam.backend.monitoringplan.model.MpElement;
import com.cbam.backend.monitoringplan.model.MpFieldKey;
import com.cbam.backend.monitoringplan.model.MpGoodsCategory;
import com.cbam.backend.monitoringplan.model.MpGroup;
import com.cbam.backend.monitoringplan.model.MpOrigin;
import com.cbam.backend.monitoringplan.model.MpRecords.Field;
import com.cbam.backend.monitoringplan.model.MpRoute;
import com.cbam.backend.monitoringplan.model.MpSector;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Decides which plan questions apply and which of them are still open (user brief, section 2:
 * ask only what applies and is missing, needs confirmation or is in conflict).
 *
 * <p>All conditions cite docs/cbam-sources/OJ-L-202502547.pdf (MA = Implementing Regulation (EU)
 * 2025/2547) or the consolidated Regulation (EU) 2023/956 (CBAM-R).
 */
public final class MpApplicabilityEngine {

  /** Status of one question. */
  public enum Status {
    /** No value yet: the user must answer. */
    ASK,
    /** Prefilled (APP / SUGGESTION), not yet confirmed. */
    CONFIRM,
    /** Sources disagree: the user must choose or correct. */
    CONFLICT,
    /** Confirmed, or entered by the user. */
    DONE,
    /** Not relevant for this installation. */
    NOT_APPLICABLE
  }

  public record QuestionState(String key, int element, MpGroup group, Status status,
      boolean required, boolean appData, String reason) {

    public boolean open() {
      return status == Status.ASK || status == Status.CONFIRM || status == Status.CONFLICT;
    }
  }

  /** Facts that drive branching, derived from the current plan fields. */
  public record Profile(Set<MpGoodsCategory> categories, Set<MpRoute> routes,
      Set<MpSector> sectors, boolean indirectRelevant, String clinkerSource,
      String hydrogenUse, String indirectMethod, String electricityImportMethod,
      boolean hasPrecursors, boolean heatPresent, boolean ownElectricity,
      boolean wasteGasExchange) {

    public boolean has(MpGoodsCategory c) {
      return categories.contains(c);
    }
  }

  private record Rule(MpFieldKey key, boolean required, Predicate<Profile> applies,
      String reason) {
  }

  private static final List<Rule> RULES = List.of(
      always(MpFieldKey.OPERATOR_NAME, true),
      always(MpFieldKey.OPERATOR_REGISTRATION_NUMBER, false),
      always(MpFieldKey.OPERATOR_CONTACT_PERSON, false),
      always(MpFieldKey.INSTALLATION_NAME, true),
      always(MpFieldKey.INSTALLATION_ADDRESS, true),
      always(MpFieldKey.INSTALLATION_COUNTRY, true),
      // MA Annex II E(2)(b): UN/LOCODE, coordinates and unique id identify an installation.
      always(MpFieldKey.INSTALLATION_UNLOCODE, false),
      always(MpFieldKey.INSTALLATION_COORDINATES, false),
      always(MpFieldKey.INSTALLATION_REGISTRY_ID, false),
      always(MpFieldKey.INSTALLATION_DESCRIPTION, true),

      always(MpFieldKey.GOODS, true),
      new Rule(MpFieldKey.GOODS_CLINKER_CONTENT, true,
          p -> p.has(MpGoodsCategory.CEMENT) || p.has(MpGoodsCategory.CEMENT_CLINKER),
          "MA Annex II A.5 el. 3 (clinker content); MA Art. 4(5)"),
      new Rule(MpFieldKey.GOODS_NITROGEN_CONTENT, true,
          p -> p.sectors().contains(MpSector.FERTILISERS),
          "MA Annex II A.5 el. 3 (nitrogen content); MA Art. 4(4); MA Annex I 3.10.1"),

      always(MpFieldKey.PROCESSES, true),
      new Rule(MpFieldKey.CEMENT_CLINKER_SOURCE, true,
          p -> p.has(MpGoodsCategory.CEMENT) || p.has(MpGoodsCategory.CEMENT_CLINKER),
          "MA Annex I 3.3 / 3.4: own clinker production or purchased clinker (precursor)"),
      new Rule(MpFieldKey.HYDROGEN_USE, true, p -> p.has(MpGoodsCategory.HYDROGEN),
          "MA Annex I 3.6.1; MA Art. 4(9) (joint or separate process for own ammonia)"),
      always(MpFieldKey.NON_CBAM_GOODS, true),
      always(MpFieldKey.BENCHMARKS, true),

      always(MpFieldKey.METHODS_CALCULATION, true),
      always(MpFieldKey.METHODS_MEASUREMENT_SYSTEMS, true),
      always(MpFieldKey.CALC_FACTORS_SAMPLING, true),
      always(MpFieldKey.SOURCE_STREAMS, true),
      always(MpFieldKey.SOURCE_STREAM_METHODS, true),
      new Rule(MpFieldKey.CEMENT_KILN_METHOD, true,
          p -> p.has(MpGoodsCategory.CEMENT_CLINKER) || "OWN".equals(p.clinkerSource())
              || "BOTH".equals(p.clinkerSource()),
          "MA Annex I 3.3.2; MA Annex II B.9.2 (own clinker kiln only)"),
      always(MpFieldKey.MEASUREMENT_BASED, true),
      new Rule(MpFieldKey.NITRIC_ACID_N2O_SOURCES, true, p -> p.has(MpGoodsCategory.NITRIC_ACID),
          "MA Annex I 3.8.2 (all N2O sources, abated and unabated); MA Annex II B.6"),
      new Rule(MpFieldKey.PFC_METHOD, true, p -> p.routes().contains(MpRoute.PRIMARY_SMELTING),
          "MA Annex II A.5 el. 12; MA Annex I 3.17.2.1; MA Annex II B.7"),

      always(MpFieldKey.BOUNDARIES_DESCRIPTION, true),

      always(MpFieldKey.PRECURSORS, true),
      new Rule(MpFieldKey.PRECURSORS_MASS_TRACKING, true, Profile::hasPrecursors,
          "MA Annex II E (methods to determine the quantity of each precursor)"),
      always(MpFieldKey.ZERO_RATED_FUELS, true),
      always(MpFieldKey.HEAT_FLOWS, true),
      new Rule(MpFieldKey.HEAT_PARTNERS, true, Profile::heatPresent,
          "MA Annex II A.5 el. 16 (identification of the other installations)"),

      new Rule(MpFieldKey.ELECTRICITY_OWN_PRODUCTION, true, Profile::indirectRelevant,
          "MA Annex II A.5 el. 17 (for indirect emissions); CBAM-R Annex II"),
      new Rule(MpFieldKey.ELECTRICITY_OWN_PRODUCTION_DETAILS, true,
          p -> p.indirectRelevant() && p.ownElectricity(), "MA Annex II A.5 el. 17(a)-(d)"),
      new Rule(MpFieldKey.ELECTRICITY_CONSUMPTION, true, Profile::indirectRelevant,
          "MA Art. 5(4); MA Annex II D.3-D.4; CBAM-R Annex II"),
      new Rule(MpFieldKey.INDIRECT_METHOD, true, Profile::indirectRelevant, "MA Annex II D.4"),
      new Rule(MpFieldKey.INDIRECT_ACTUAL_EVIDENCE, true,
          p -> p.indirectRelevant() && "ACTUAL".equals(p.indirectMethod()),
          "MA Annex II A.5 el. 18; MA Annex II D.4.3"),
      new Rule(MpFieldKey.ELECTRICITY_IMPORT_METHOD, true,
          p -> p.has(MpGoodsCategory.ELECTRICITY), "MA Annex II D.2 (electricity as a good)"),
      new Rule(MpFieldKey.ELECTRICITY_IMPORT_EVIDENCE, true,
          p -> p.has(MpGoodsCategory.ELECTRICITY) && "ACTUAL".equals(p.electricityImportMethod()),
          "MA Annex II A.5 el. 19; MA Annex II D.2.4"),

      always(MpFieldKey.WASTE_GASES, true),
      new Rule(MpFieldKey.WASTE_GAS_PARTNERS, true, Profile::wasteGasExchange,
          "MA Annex II A.5 el. 20 (identification of the other installations)"),
      always(MpFieldKey.CCS, true),
      new Rule(MpFieldKey.UREA_CO2_RECEIVED, true, p -> p.has(MpGoodsCategory.UREA),
          "MA Annex I 3.9.2 (CO2 received from another installation)"),

      always(MpFieldKey.CONTROL_QA_EQUIPMENT, true),
      always(MpFieldKey.CONTROL_RISK_ASSESSMENT, true),
      always(MpFieldKey.CONTROL_IT_QA, true),
      always(MpFieldKey.CONTROL_SEGREGATION, true),
      always(MpFieldKey.CONTROL_INTERNAL_REVIEW, true),
      always(MpFieldKey.CONTROL_CORRECTIONS, true),
      always(MpFieldKey.CONTROL_OUTSOURCED, true),
      always(MpFieldKey.CONTROL_RECORDS, true));

  private static Rule always(MpFieldKey k, boolean required) {
    return new Rule(k, required, p -> true, k.element().source());
  }

  private MpApplicabilityEngine() {
  }

  /** Builds the branching profile from the current plan fields. */
  public static Profile profile(Map<String, Field> fields) {
    Set<MpGoodsCategory> cats = EnumSet.noneOf(MpGoodsCategory.class);
    Set<MpRoute> routes = EnumSet.noneOf(MpRoute.class);
    boolean indirect = false;
    JsonNode goods = value(fields, MpFieldKey.GOODS);
    for (JsonNode g : goods) {
      String cn = g.path("cn").asText();
      MpCnClassifier.category(cn).ifPresent(cats::add);
      MpGoodsCategory c = MpGoodsCategory.parse(g.path("category").asText());
      if (c != null) {
        cats.add(c);
      }
      if (!cn.isBlank() && MpCnClassifier.category(cn).isPresent()
          && !MpCnClassifier.directOnly(cn)) {
        indirect = true; // CBAM-R Annex II: not a direct-only good
      }
    }
    for (JsonNode p : value(fields, MpFieldKey.PROCESSES)) {
      MpGoodsCategory c = MpGoodsCategory.parse(p.path("category").asText());
      if (c != null) {
        cats.add(c);
      }
      for (JsonNode r : p.path("routes")) {
        MpRoute route = MpRoute.parse(r.asText());
        if (route != null) {
          routes.add(route);
        }
      }
      for (JsonNode o : p.path("outputs")) {
        String cn = o.path("cn").asText();
        MpCnClassifier.category(cn).ifPresent(cats::add);
        if (MpCnClassifier.category(cn).isPresent() && !MpCnClassifier.directOnly(cn)) {
          indirect = true;
        }
      }
    }
    Set<MpSector> sectors = EnumSet.noneOf(MpSector.class);
    cats.forEach(c -> sectors.add(c.sector()));
    JsonNode heat = value(fields, MpFieldKey.HEAT_FLOWS);
    JsonNode own = value(fields, MpFieldKey.ELECTRICITY_OWN_PRODUCTION);
    boolean wasteExchange = false;
    for (JsonNode w : value(fields, MpFieldKey.WASTE_GASES).path("rows")) {
      String d = w.path("direction").asText();
      wasteExchange |= "IMPORT".equals(d) || "EXPORT".equals(d);
    }
    if (value(fields, MpFieldKey.WASTE_GASES).path("partnersNeeded").asBoolean(false)) {
      wasteExchange = true;
    }
    return new Profile(cats, routes, sectors, indirect,
        text(fields, MpFieldKey.CEMENT_CLINKER_SOURCE), text(fields, MpFieldKey.HYDROGEN_USE),
        text(fields, MpFieldKey.INDIRECT_METHOD), text(fields, MpFieldKey.ELECTRICITY_IMPORT_METHOD),
        value(fields, MpFieldKey.PRECURSORS).size() > 0,
        heat.path("present").asBoolean(false),
        own.path("present").asBoolean(false), wasteExchange);
  }

  /** All questions with their status (NOT_APPLICABLE included, for transparency). */
  public static List<QuestionState> evaluate(Map<String, Field> fields) {
    Profile p = profile(fields);
    List<QuestionState> out = new ArrayList<>();
    for (Rule r : RULES) {
      MpElement e = r.key().element();
      if (!r.applies().test(p)) {
        out.add(new QuestionState(r.key().key(), e.number(), e.group(), Status.NOT_APPLICABLE,
            r.required(), r.key().appData(), r.reason()));
        continue;
      }
      Field f = fields.get(r.key().key());
      Status s;
      if (f == null || !f.hasValue()) {
        s = Status.ASK;
      } else if (f.conflict()) {
        s = Status.CONFLICT;
      } else if (f.confirmed() || f.origin() == MpOrigin.USER) {
        s = Status.DONE;
      } else {
        s = Status.CONFIRM;
      }
      out.add(new QuestionState(r.key().key(), e.number(), e.group(), s, r.required(),
          r.key().appData(), r.reason()));
    }
    return out;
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
