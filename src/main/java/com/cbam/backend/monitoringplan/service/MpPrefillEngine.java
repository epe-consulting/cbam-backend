package com.cbam.backend.monitoringplan.service;

import com.cbam.backend.monitoringplan.model.MpFieldKey;
import com.cbam.backend.monitoringplan.model.MpGoodsCategory;
import com.cbam.backend.monitoringplan.model.MpOrigin;
import com.cbam.backend.monitoringplan.model.MpRecords.AnswerText;
import com.cbam.backend.monitoringplan.model.MpRecords.CalcSource;
import com.cbam.backend.monitoringplan.model.MpRecords.ConflictValue;
import com.cbam.backend.monitoringplan.model.MpRecords.Field;
import com.cbam.backend.monitoringplan.model.MpRecords.PrefillResult;
import com.cbam.backend.monitoringplan.model.MpRecords.Site;
import com.cbam.backend.monitoringplan.model.MpRecords.SkippedCalculation;
import com.cbam.backend.monitoringplan.model.MpRecords.SourceData;
import com.cbam.backend.monitoringplan.model.MpRecords.SourceRef;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Builds the prefilled draft of a monitoring plan from read-only app data. Pure function: it never
 * writes and never reads anything outside {@link SourceData}.
 *
 * <p>Rules (user brief, sections 3 and 7):
 * <ul>
 *   <li>Only the plan's company. A calculation of another company is skipped.</li>
 *   <li>Only the plan's installation: a calculation is used when its IS_/CE_/AL2_INSTALLATION_REF
 *       answer equals the installation id, or when a documented link (monitoring_plan_calc_link)
 *       exists. Linked calculations give "Prijedlog za potvrdu" (SUGGESTION) values only.</li>
 *   <li>Values copied unchanged from a record are APP ("Preuzeto iz aplikacije"); derived values
 *       and values from an earlier confirmed plan are SUGGESTION.</li>
 *   <li>Two sources with different values for the same row give a conflict, never a silent pick.</li>
 * </ul>
 * Answer JSON shapes: docs/steel-api-contract.md §2, docs/cement-api-contract.md §2,
 * docs/aluminium2-implementation-spec.md §4.
 */
public final class MpPrefillEngine {

  private static final JsonNodeFactory F = JsonNodeFactory.instance;

  private final ObjectMapper mapper;

  public MpPrefillEngine(ObjectMapper mapper) {
    this.mapper = mapper;
  }

  /** Calculator prefix of a CBAM_PRODUCT_CATEGORY value; null for categories without plan support. */
  static String prefixOf(String productCategory) {
    if (productCategory == null) {
      return null;
    }
    String c = productCategory.trim();
    if (c.equalsIgnoreCase("Iron and Steel") || c.equalsIgnoreCase("IRON_AND_STEEL")) {
      return "IS_";
    }
    if (c.equalsIgnoreCase("Cement")) {
      return "CE_";
    }
    if (c.equalsIgnoreCase("Aluminium II") || c.equalsIgnoreCase("ALUMINIUM_II")) {
      return "AL2_";
    }
    return null;
  }

  public PrefillResult prefill(SourceData data) {
    Collector col = new Collector();
    Site site = data.site();
    List<Long> used = new ArrayList<>();
    List<SkippedCalculation> skipped = new ArrayList<>();

    if (site.installationCompanyId() == null
        || !site.installationCompanyId().equals(site.companyId())) {
      throw new IllegalArgumentException("Installation does not belong to the company");
    }
    siteFields(col, site);

    for (CalcSource calc : data.calculations()) {
      if (!Objects.equals(calc.companyId(), site.companyId())) {
        skipped.add(new SkippedCalculation(calc.calculationId(), "OTHER_COMPANY"));
        continue;
      }
      boolean sameSite = calc.installationRef() != null
          && calc.installationRef().equals(site.installationId());
      if (!sameSite && !calc.explicitlyLinked()) {
        skipped.add(new SkippedCalculation(calc.calculationId(),
            calc.installationRef() == null ? "NO_INSTALLATION_LINK" : "OTHER_INSTALLATION"));
        continue;
      }
      MpOrigin origin = sameSite ? MpOrigin.APP : MpOrigin.SUGGESTION;
      used.add(calc.calculationId());
      calculationFields(col, calc, origin);
    }

    Map<String, Field> fields = col.build();
    derivedSuggestions(fields, data);
    previousPlan(fields, data);
    return new PrefillResult(fields, List.of(), used, skipped);
  }

  // ---------------------------------------------------------------- company / installation

  private void siteFields(Collector col, Site s) {
    col.scalar(MpFieldKey.OPERATOR_NAME, s.companyName(), ref("COMPANY", s.companyId(), "name"));
    col.scalar(MpFieldKey.OPERATOR_REGISTRATION_NUMBER, s.registrationNumber(),
        ref("COMPANY", s.companyId(), "registration_number"));
    col.scalar(MpFieldKey.OPERATOR_CONTACT_PERSON, s.contactPerson(),
        ref("COMPANY", s.companyId(), "contact_person"));
    col.scalar(MpFieldKey.OPERATOR_COUNTRY, s.companyCountry(),
        ref("COMPANY", s.companyId(), "country"));
    col.scalar(MpFieldKey.INSTALLATION_NAME, s.installationName(),
        ref("INSTALLATION", s.installationId(), "installation_name"));
    col.scalar(MpFieldKey.INSTALLATION_ADDRESS, s.address(),
        ref("INSTALLATION", s.installationId(), "address"));
    col.scalar(MpFieldKey.INSTALLATION_COUNTRY, s.country(),
        ref("INSTALLATION", s.installationId(), "country"));
    col.scalar(MpFieldKey.INSTALLATION_UNLOCODE, s.unLocode(),
        ref("INSTALLATION", s.installationId(), "un_locode"));
    if (notBlank(s.latitude()) && notBlank(s.longitude())) {
      ObjectNode c = F.objectNode().put("latitude", s.latitude()).put("longitude", s.longitude());
      col.value(MpFieldKey.INSTALLATION_COORDINATES, c, MpOrigin.APP,
          ref("INSTALLATION", s.installationId(), "latitude,longitude"));
    }
    col.scalar(MpFieldKey.INSTALLATION_REGISTRY_ID, s.registryId(),
        ref("INSTALLATION", s.installationId(), "cbam_registry_installation_id"));
  }

  // ---------------------------------------------------------------- calculator answers

  private void calculationFields(Collector col, CalcSource calc, MpOrigin origin) {
    String p = prefixOf(calc.productCategory());
    Map<String, String> processNames = new HashMap<>();

    for (Row r : rows(calc, "CBAM_PRODUCT_ENTRY")) {
      String cn = r.text("cn_code");
      if (!notBlank(cn)) {
        continue;
      }
      ObjectNode g = goodsRow(cn, r.text("product_name"), r.text("klinker_udio_posto"));
      col.row(MpFieldKey.GOODS, MpCnClassifier.digits(cn), g, origin, r.ref());
    }
    if (p == null) {
      // Old category (e.g. "Aluminium", ALU_*): only the product list is read, the rest of the
      // answers has no documented mapping to the plan.
      return;
    }

    for (Row r : rows(calc, p + "PROCESS_ENTRY")) {
      String pid = r.text("process_id");
      String name = r.text("naziv");
      String key = processKey(calc, pid, name);
      processNames.put(pid, key);
      ObjectNode proc = F.objectNode();
      proc.put("key", key);
      proc.put("name", name);
      proc.put("type", r.text("tip"));
      proc.put("category", r.text("kategorija"));
      ArrayNode routes = proc.putArray("routes");
      for (String route : r.list("ruta", "rute")) {
        routes.add(route);
      }
      ArrayNode covered = proc.putArray("coveredCategories");
      for (String c : r.list("obuhvacene_kategorije")) {
        covered.add(c);
      }
      if (notBlank(r.text("metoda"))) {
        proc.put("method", r.text("metoda"));
      }
      ArrayNode outs = proc.putArray("outputs");
      JsonNode prods = r.node.path("proizvodi");
      for (JsonNode o : prods) {
        String cn = o.path("cn_code").asText("");
        outs.add(F.objectNode().put("cn", cn).put("quantity", o.path("kolicina").asText("")));
        if (notBlank(cn)) {
          col.row(MpFieldKey.GOODS, MpCnClassifier.digits(cn),
              goodsRow(cn, "", o.path("klinker_udio_posto").asText("")), origin, r.ref());
        }
      }
      col.row(MpFieldKey.PROCESSES, key, proc, origin, r.ref());
    }

    stream(col, calc, p + "FUEL_ENTRY", "FUEL", processNames, origin, "gorivo");
    stream(col, calc, p + "PROCESS_MATERIAL_ENTRY", "PROCESS_MATERIAL", processNames, origin,
        "materijal");
    stream(col, calc, p + "MASS_BALANCE_ENTRY", "MASS_BALANCE", processNames, origin, "materijal");
    stream(col, calc, p + "ANODE_ENTRY", "ANODE", processNames, origin, "vrsta");
    stream(col, calc, p + "FLUE_GAS_ENTRY", "FLUE_GAS", processNames, origin, "materijal");
    stream(col, calc, p + "CLINKER_OUTPUT_ENTRY", "CLINKER_OUTPUT", processNames, origin, null);
    stream(col, calc, p + "CKD_ENTRY", "CKD", processNames, origin, null);

    for (Row r : rows(calc, p + "PFC_ENTRY")) {
      String pk = processNames.getOrDefault(r.text("process_id"), r.text("process_id"));
      ObjectNode pfc = F.objectNode().put("processKey", pk).put("method", r.text("metoda"))
          .put("technology", r.text("tehnologija")).put("factorSource", r.text("izvor_faktora"));
      col.row(MpFieldKey.PFC_METHOD, pk + "|" + r.text("metoda"), pfc, origin, r.ref());
    }

    presenceRows(col, calc, p + "HEAT_ENTRY", MpFieldKey.HEAT_FLOWS, processNames, origin,
        r -> F.objectNode().put("direction", r.text("smjer"))
            .put("quantityTj", r.text("kolicina_tj")).put("method", r.text("metoda_ef")));
    if ("IS_".equals(p)) {
      // Waste gas question exists only in the steel wizard (post/content/022).
      presenceRows(col, calc, p + "WASTE_GAS_ENTRY", MpFieldKey.WASTE_GASES, processNames, origin,
          r -> F.objectNode().put("direction", r.text("smjer")).put("gas", r.text("plin")));
    }
    presenceRows(col, calc, p + "EL_PRODUCED_ENTRY", MpFieldKey.ELECTRICITY_OWN_PRODUCTION,
        processNames, origin, r -> positive(r.text("mwh"))
            ? F.objectNode().put("mwh", r.text("mwh")) : null);

    for (Row r : rows(calc, p + "ELECTRICITY_ENTRY")) {
      String pk = processNames.getOrDefault(r.text("process_id"), r.text("process_id"));
      ObjectNode e = F.objectNode().put("processKey", pk).put("mwh", r.text("mwh"))
          .put("source", r.text("izvor")).put("country", r.text("drzava"));
      col.row(MpFieldKey.ELECTRICITY_CONSUMPTION, pk + "|" + r.text("izvor"), e, origin, r.ref());
    }

    for (Row r : rows(calc, p + "PRECURSOR_ENTRY")) {
      String pk = processNames.getOrDefault(r.text("process_id"), r.text("process_id"));
      String cn = r.text("cn_code");
      ObjectNode pr = F.objectNode();
      pr.put("processKey", pk);
      pr.put("cn", cn);
      String cat = notBlank(r.text("kategorija")) ? r.text("kategorija")
          : MpCnClassifier.category(cn).map(Enum::name).orElse("");
      pr.put("category", cat);
      String src = r.text("izvor");
      pr.put("source", src);
      if ("INTERNAL_PROCESS".equals(src)) {
        pr.put("sourceProcessKey",
            processNames.getOrDefault(r.text("izvorni_process_id"), r.text("izvorni_process_id")));
      } else {
        pr.put("supplierInstallation", r.text("postrojenje"));
        pr.put("country", r.text("drzava"));
        pr.put("data", r.text("podaci"));
      }
      String rowKey = pk + "|" + MpCnClassifier.digits(cn) + "|" + src + "|"
          + pr.path("sourceProcessKey").asText(r.text("postrojenje") + "|" + r.text("drzava"));
      col.row(MpFieldKey.PRECURSORS, rowKey, pr, origin, r.ref());
    }
  }

  private void stream(Collector col, CalcSource calc, String code, String kind,
      Map<String, String> processNames, MpOrigin origin, String nameKey) {
    for (Row r : rows(calc, code)) {
      String pk = processNames.getOrDefault(r.text("process_id"), r.text("process_id"));
      String name = nameKey == null ? kind
          : (notBlank(r.text("naziv_ostalo")) ? r.text("naziv_ostalo") : r.text(nameKey));
      if (!notBlank(name) && notBlank(r.text("naziv"))) {
        name = r.text("naziv");
      }
      ObjectNode s = F.objectNode().put("processKey", pk).put("kind", kind).put("name", name);
      if (notBlank(r.text("izvor_faktora"))) {
        s.put("factorSource", r.text("izvor_faktora"));
      }
      if (notBlank(r.text("bf_posto"))) {
        s.put("biomassPct", r.text("bf_posto"));
      }
      if (notBlank(r.text("metoda_karbonata"))) {
        s.put("carbonateMethod", r.text("metoda_karbonata"));
      }
      col.row(MpFieldKey.SOURCE_STREAMS, pk + "|" + kind + "|" + name, s, origin, r.ref());
    }
  }

  private interface RowMapper {
    ObjectNode map(Row r);
  }

  /** {present, rows}: rows from the answers; "none" only from a completed wizard (suggestion). */
  private void presenceRows(Collector col, CalcSource calc, String code, MpFieldKey key,
      Map<String, String> processNames, MpOrigin origin, RowMapper mapperFn) {
    List<Row> rs = rows(calc, code);
    boolean any = false;
    for (Row r : rs) {
      ObjectNode n = mapperFn.map(r);
      if (n == null) {
        continue;
      }
      any = true;
      String pk = processNames.getOrDefault(r.text("process_id"), r.text("process_id"));
      n.put("processKey", pk);
      col.row(key, pk + "|" + n.toString(), n, origin, r.ref());
    }
    if (!any && calc.completed()) {
      col.none(key, ref("CALCULATION", calc.calculationId(), code,
          "No rows entered in the completed calculator"));
    }
  }

  // ---------------------------------------------------------------- derived suggestions

  /** Suggestions derived from the prefilled rows (always SUGGESTION, always to confirm). */
  private void derivedSuggestions(Map<String, Field> fields, SourceData data) {
    Field goods = fields.get(MpFieldKey.GOODS.key());
    Field processes = fields.get(MpFieldKey.PROCESSES.key());
    Field precursors = fields.get(MpFieldKey.PRECURSORS.key());
    Field streams = fields.get(MpFieldKey.SOURCE_STREAMS.key());
    Field consumption = fields.get(MpFieldKey.ELECTRICITY_CONSUMPTION.key());

    if (goods != null && goods.hasValue()) {
      // Clinker content per cement good: A.5 el. 3; Art. 4(5) 2025/2547 (p. 7).
      ArrayNode clinker = F.arrayNode();
      boolean electricityGood = false;
      for (JsonNode g : goods.value()) {
        if ("t clinker".equals(g.path("functionalUnit").asText())) {
          ObjectNode c = F.objectNode().put("cn", g.path("cn").asText());
          if (notBlank(g.path("clinkerContentPct").asText(""))) {
            c.put("clinkerContentPct", g.path("clinkerContentPct").asText());
            clinker.add(c);
          }
        }
        electricityGood |= MpCnClassifier.digits(g.path("cn").asText()).startsWith("27160000");
      }
      if (!clinker.isEmpty()) {
        put(fields, MpFieldKey.GOODS_CLINKER_CONTENT, clinker, MpOrigin.APP, goods.sources());
      }
      // Electricity as a good = CN 2716 00 00 among the goods (2025/2547 Annex I Table 1, p. 15).
      put(fields, MpFieldKey.ELECTRICITY_AS_GOOD, F.booleanNode(electricityGood),
          MpOrigin.SUGGESTION, List.of(rule("Derived from the goods list: CN 2716 00 00 "
              + (electricityGood ? "present" : "not present"))));
    }

    if (streams != null && streams.hasValue()) {
      // Element 10: standard method or mass balance per source stream (Annex II B.3.1 / B.3.2).
      ArrayNode methods = F.arrayNode();
      boolean anyBiomass = false;
      ArrayNode biomassFuels = F.arrayNode();
      boolean anyFactorSource = false;
      ArrayNode factorSources = F.arrayNode();
      for (JsonNode s : streams.value()) {
        String kind = s.path("kind").asText();
        methods.add(F.objectNode().put("processKey", s.path("processKey").asText())
            .put("name", s.path("name").asText())
            .put("method", "MASS_BALANCE".equals(kind) ? "MASS_BALANCE" : "STANDARD"));
        if ("FUEL".equals(kind) && positive(s.path("biomassPct").asText(""))) {
          anyBiomass = true;
          biomassFuels.add(s.path("name").asText());
        }
        if (notBlank(s.path("factorSource").asText(""))) {
          anyFactorSource = true;
          factorSources.add(F.objectNode().put("name", s.path("name").asText())
              .put("factorSource", s.path("factorSource").asText()));
        }
      }
      put(fields, MpFieldKey.SOURCE_STREAM_METHODS, methods, MpOrigin.SUGGESTION, streams.sources());
      if (anyFactorSource) {
        put(fields, MpFieldKey.CALC_FACTORS_SAMPLING,
            F.objectNode().set("factorSources", factorSources), MpOrigin.SUGGESTION,
            streams.sources());
      }
      // Element 15: zero-rated fuels. Only a hint from the biomass fraction (Annex II B.3.3);
      // the demonstration of zero-rating must be entered by the operator.
      ObjectNode z = F.objectNode().put("used", anyBiomass);
      if (anyBiomass) {
        z.set("fuels", biomassFuels);
      }
      put(fields, MpFieldKey.ZERO_RATED_FUELS, z, MpOrigin.SUGGESTION, streams.sources());
    }

    if (processes != null && processes.hasValue()) {
      // Element 7(a): calculation-based method per process (calculator "metoda").
      ArrayNode m = F.arrayNode();
      boolean ownClinker = false;
      for (JsonNode pr : processes.value()) {
        m.add(F.objectNode().put("processKey", pr.path("key").asText())
            .put("method", pr.path("method").asText("STANDARD")));
        ownClinker |= "CEMENT_CLINKER".equals(pr.path("category").asText());
      }
      put(fields, MpFieldKey.METHODS_CALCULATION, m, MpOrigin.SUGGESTION, processes.sources());

      // Clinker source (Annex I 3.3 / 3.4): own kiln process and / or purchased clinker.
      boolean purchasedClinker = false;
      if (precursors != null && precursors.hasValue()) {
        for (JsonNode pr : precursors.value()) {
          if ("CEMENT_CLINKER".equals(pr.path("category").asText())
              && !"INTERNAL_PROCESS".equals(pr.path("source").asText())) {
            purchasedClinker = true;
          }
        }
      }
      boolean cementGoods = goods != null && goods.hasValue() && hasCategory(goods,
          MpGoodsCategory.CEMENT, MpGoodsCategory.CEMENT_CLINKER);
      if (cementGoods) {
        String v = ownClinker && purchasedClinker ? "BOTH" : ownClinker ? "OWN" : purchasedClinker
            ? "PURCHASED" : null;
        if (v != null) {
          List<SourceRef> srcs = new ArrayList<>(processes.sources());
          if (precursors != null) {
            srcs.addAll(precursors.sources());
          }
          put(fields, MpFieldKey.CEMENT_CLINKER_SOURCE, F.textNode(v), MpOrigin.SUGGESTION, srcs);
        }
      }
    }

    if (consumption != null && consumption.hasValue()) {
      // Annex II D.4: grid default factor vs actual emissions (PPA, direct link, own production).
      boolean actual = false;
      for (JsonNode e : consumption.value()) {
        String s = e.path("source").asText();
        if (notBlank(s) && !"GRID".equals(s)) {
          actual = true;
        }
      }
      put(fields, MpFieldKey.INDIRECT_METHOD, F.textNode(actual ? "ACTUAL" : "DEFAULT_GRID"),
          MpOrigin.SUGGESTION, consumption.sources());
    }

    // Internal H2 -> NH3 flow (Annex I 3.6.1; Art. 4(9)): suggest "own ammonia" use.
    if (precursors != null && precursors.hasValue() && processes != null) {
      for (JsonNode pr : precursors.value()) {
        if ("HYDROGEN".equals(pr.path("category").asText())
            && "INTERNAL_PROCESS".equals(pr.path("source").asText())
            && processCategory(processes, pr.path("processKey").asText()) == MpGoodsCategory.AMMONIA) {
          put(fields, MpFieldKey.HYDROGEN_USE, F.textNode("OWN_AMMONIA"), MpOrigin.SUGGESTION,
              precursors.sources());
        }
      }
    }
  }

  /** Values of an earlier internally confirmed plan of the same installation (SUGGESTION). */
  private void previousPlan(Map<String, Field> fields, SourceData data) {
    if (data.previousConfirmedFields() == null) {
      return;
    }
    for (Field prev : data.previousConfirmedFields().values()) {
      MpFieldKey k = MpFieldKey.ofKey(prev.key());
      if (k == null || k == MpFieldKey.PLAN_DATE || k == MpFieldKey.PLAN_VERSION
          || !prev.hasValue()) {
        continue;
      }
      Field cur = fields.get(prev.key());
      if (cur == null || !cur.hasValue()) {
        fields.put(prev.key(), new Field(prev.key(), k.element(), prev.value(), MpOrigin.SUGGESTION,
            List.of(new SourceRef("PLAN_VERSION", data.previousPlanId(),
                "v" + data.previousVersionNo(), "Earlier internally confirmed plan")),
            false, false, List.of()));
      }
    }
  }

  // ---------------------------------------------------------------- helpers

  private static ObjectNode goodsRow(String cn, String name, String clinkerPct) {
    ObjectNode g = F.objectNode();
    g.put("cn", cn.trim());
    g.put("name", name == null ? "" : name);
    g.put("category", MpCnClassifier.category(cn).map(Enum::name).orElse(""));
    g.put("functionalUnit", MpCnClassifier.functionalUnit(cn));
    if (notBlank(clinkerPct)) {
      g.put("clinkerContentPct", clinkerPct);
    }
    return g;
  }

  static boolean hasCategory(Field goods, MpGoodsCategory... cats) {
    Set<String> names = new LinkedHashSet<>();
    for (MpGoodsCategory c : cats) {
      names.add(c.name());
    }
    for (JsonNode g : goods.value()) {
      if (names.contains(g.path("category").asText())) {
        return true;
      }
    }
    return false;
  }

  private static MpGoodsCategory processCategory(Field processes, String key) {
    for (JsonNode p : processes.value()) {
      if (key.equals(p.path("key").asText())) {
        MpGoodsCategory c = MpGoodsCategory.parse(p.path("category").asText());
        if (c != null) {
          return c;
        }
        for (JsonNode o : p.path("outputs")) {
          c = MpCnClassifier.category(o.path("cn").asText()).orElse(null);
          if (c != null) {
            return c;
          }
        }
      }
    }
    return null;
  }

  private static void put(Map<String, Field> fields, MpFieldKey k, JsonNode v, MpOrigin o,
      List<SourceRef> sources) {
    fields.put(k.key(), new Field(k.key(), k.element(), v, o, List.copyOf(sources), false, false,
        List.of()));
  }

  /** Plan-wide process key: name-based so the same process from two calculations merges. */
  static String processKey(CalcSource calc, String processId, String name) {
    if (notBlank(name)) {
      return "P:" + name.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }
    return "P:calc" + calc.calculationId() + ":" + processId;
  }

  static boolean notBlank(String s) {
    return s != null && !s.isBlank();
  }

  private static boolean positive(String s) {
    if (!notBlank(s)) {
      return false;
    }
    try {
      return new BigDecimal(s.trim().replace(',', '.')).signum() > 0;
    } catch (NumberFormatException e) {
      return false;
    }
  }

  static SourceRef ref(String type, Long id, String code) {
    return new SourceRef(type, id, code, null);
  }

  static SourceRef ref(String type, Long id, String code, String label) {
    return new SourceRef(type, id, code, label);
  }

  static SourceRef rule(String label) {
    return new SourceRef("RULE", null, "derived", label);
  }

  private List<Row> rows(CalcSource calc, String code) {
    List<Row> out = new ArrayList<>();
    List<AnswerText> answers = calc.answers().get(code);
    if (answers == null) {
      return out;
    }
    for (AnswerText a : answers) {
      if (!notBlank(a.text())) {
        continue;
      }
      try {
        JsonNode n = mapper.readTree(a.text());
        if (n != null && n.isObject()) {
          out.add(new Row(n, new SourceRef("CALCULATION_ANSWER", a.answerId(), code,
              "Calculation #" + calc.calculationId())));
        }
      } catch (Exception e) {
        // Not JSON: not a repeatable row; ignored (no guessing).
      }
    }
    return out;
  }

  private record Row(JsonNode node, SourceRef ref) {
    String text(String k) {
      JsonNode v = node.get(k);
      return v == null || v.isNull() ? "" : v.asText("");
    }

    List<String> list(String... keys) {
      List<String> out = new ArrayList<>();
      for (String k : keys) {
        JsonNode v = node.get(k);
        if (v == null || v.isNull()) {
          continue;
        }
        if (v.isArray()) {
          v.forEach(x -> out.add(x.asText()));
        } else if (notBlank(v.asText())) {
          out.add(v.asText());
        }
      }
      return out;
    }
  }

  /** Merges contributions of several sources per field and detects conflicts. */
  private static final class Collector {
    private final Map<MpFieldKey, Map<String, List<Contribution>>> rows = new LinkedHashMap<>();
    private final Map<MpFieldKey, List<Contribution>> values = new LinkedHashMap<>();
    private final Map<MpFieldKey, List<SourceRef>> nones = new LinkedHashMap<>();

    void scalar(MpFieldKey k, String v, SourceRef src) {
      if (notBlank(v)) {
        value(k, F.textNode(v.trim()), MpOrigin.APP, src);
      }
    }

    void value(MpFieldKey k, JsonNode v, MpOrigin o, SourceRef src) {
      values.computeIfAbsent(k, x -> new ArrayList<>()).add(new Contribution(v, o, src));
    }

    void row(MpFieldKey k, String rowKey, ObjectNode row, MpOrigin o, SourceRef src) {
      rows.computeIfAbsent(k, x -> new LinkedHashMap<>())
          .computeIfAbsent(rowKey, x -> new ArrayList<>()).add(new Contribution(row, o, src));
    }

    void none(MpFieldKey k, SourceRef src) {
      nones.computeIfAbsent(k, x -> new ArrayList<>()).add(src);
    }

    Map<String, Field> build() {
      Map<String, Field> out = new LinkedHashMap<>();
      for (Map.Entry<MpFieldKey, List<Contribution>> e : values.entrySet()) {
        out.put(e.getKey().key(), merge(e.getKey(), e.getValue()));
      }
      Set<MpFieldKey> presence = Set.of(MpFieldKey.HEAT_FLOWS, MpFieldKey.WASTE_GASES,
          MpFieldKey.ELECTRICITY_OWN_PRODUCTION);
      for (Map.Entry<MpFieldKey, Map<String, List<Contribution>>> e : rows.entrySet()) {
        MpFieldKey k = e.getKey();
        ArrayNode arr = F.arrayNode();
        List<SourceRef> srcs = new ArrayList<>();
        List<ConflictValue> conflicts = new ArrayList<>();
        boolean allApp = true;
        for (List<Contribution> cs : e.getValue().values()) {
          Field m = merge(k, cs);
          arr.add(m.value());
          srcs.addAll(m.sources());
          conflicts.addAll(m.conflicts());
          allApp &= m.origin() == MpOrigin.APP;
        }
        JsonNode value = arr;
        if (presence.contains(k)) {
          ObjectNode p = F.objectNode().put("present", true);
          p.set("rows", arr);
          value = p;
        }
        out.put(k.key(), new Field(k.key(), k.element(), value,
            allApp ? MpOrigin.APP : MpOrigin.SUGGESTION, srcs, false, !conflicts.isEmpty(),
            conflicts));
      }
      for (Map.Entry<MpFieldKey, List<SourceRef>> e : nones.entrySet()) {
        if (!out.containsKey(e.getKey().key())) {
          ObjectNode p = F.objectNode().put("present", false);
          p.putArray("rows");
          out.put(e.getKey().key(), new Field(e.getKey().key(), e.getKey().element(), p,
              MpOrigin.SUGGESTION, e.getValue(), false, false, List.of()));
        }
      }
      return out;
    }

    private static Field merge(MpFieldKey k, List<Contribution> cs) {
      if (cs.stream().allMatch(c -> c.value.isObject())) {
        return mergeObjects(k, cs);
      }
      Map<JsonNode, List<SourceRef>> distinct = new LinkedHashMap<>();
      boolean allApp = true;
      for (Contribution c : cs) {
        distinct.computeIfAbsent(c.value, x -> new ArrayList<>()).add(c.src);
        allApp &= c.origin == MpOrigin.APP;
      }
      List<SourceRef> all = new ArrayList<>();
      distinct.values().forEach(all::addAll);
      JsonNode first = distinct.keySet().iterator().next();
      if (distinct.size() == 1) {
        return new Field(k.key(), k.element(), first, allApp ? MpOrigin.APP : MpOrigin.SUGGESTION,
            all, false, false, List.of());
      }
      List<ConflictValue> conflicts = new ArrayList<>();
      distinct.forEach((v, s) -> conflicts.add(new ConflictValue(v, List.copyOf(s))));
      return new Field(k.key(), k.element(), first, MpOrigin.SUGGESTION, all, false, true,
          conflicts);
    }

    /**
     * Attribute-level merge of rows with the same key: a blank attribute is filled from another
     * source; two different non-blank values of one attribute are a conflict.
     */
    private static Field mergeObjects(MpFieldKey k, List<Contribution> cs) {
      ObjectNode merged = F.objectNode();
      boolean allApp = true;
      boolean conflict = false;
      List<SourceRef> all = new ArrayList<>();
      for (Contribution c : cs) {
        all.add(c.src);
        allApp &= c.origin == MpOrigin.APP;
        var it = c.value.fields();
        while (it.hasNext()) {
          var f = it.next();
          JsonNode cur = merged.get(f.getKey());
          if (blank(cur)) {
            merged.set(f.getKey(), f.getValue());
          } else if (!blank(f.getValue()) && !cur.equals(f.getValue())) {
            conflict = true;
          }
        }
      }
      List<ConflictValue> conflicts = new ArrayList<>();
      if (conflict) {
        for (Contribution c : cs) {
          conflicts.add(new ConflictValue(c.value, List.of(c.src)));
        }
      }
      return new Field(k.key(), k.element(), merged,
          allApp && !conflict ? MpOrigin.APP : MpOrigin.SUGGESTION, all, false, conflict,
          conflicts);
    }

    private static boolean blank(JsonNode n) {
      return n == null || n.isNull() || (n.isTextual() && n.asText().isBlank())
          || (n.isContainerNode() && n.isEmpty());
    }

    private record Contribution(JsonNode value, MpOrigin origin, SourceRef src) {
    }
  }
}
