package com.cbam.backend.ironsteel.service;

import com.cbam.backend.calculation_answer.persistence.entity.CalculationAnswer;
import com.cbam.backend.calculation_result.persistence.entity.CalculationResultItem;
import com.cbam.backend.defaultvalue.service.CbamDefaultValueService;
import com.cbam.backend.defaultvalue.service.DefaultValueResult;
import com.cbam.backend.ironsteel.SteelSector;
import com.cbam.backend.ironsteel.model.FuelStream;
import com.cbam.backend.ironsteel.model.MassBalanceStream;
import com.cbam.backend.ironsteel.model.PrecursorContribution;
import com.cbam.backend.ironsteel.model.SeeResult;
import com.cbam.backend.ironsteel.model.SteelCategory;
import com.cbam.backend.ironsteel.service.SteelCnService.CnValidation;
import com.cbam.backend.ironsteel.service.SteelCnService.MappingRow;
import com.cbam.backend.ironsteel.service.SteelCountryService.OriginStatus;
import com.cbam.backend.standardfactor.persistence.entity.CbamStandardFactor;
import com.cbam.backend.standardfactor.repository.CbamStandardFactorRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Service;

/**
 * Computes the iron and steel result of one calculation from its wizard answers
 * (docs/steel-implementation-spec.md §6, row shapes §5.4). Equation numbers refer to
 * Implementing Regulation (EU) 2025/2547; default values to 2025/2621.
 */
@Service
public class SteelResultCalculator {

  /** Result of a steel computation. */
  public record Outcome(List<CalculationResultItem> items, List<Map<String, Object>> warnings,
      BigDecimal totalEmissions, Integer reportYear, boolean hasErrors) {
  }

  private static final MathContext MC = new MathContext(20, RoundingMode.HALF_UP);
  private static final BigDecimal HUNDRED = new BigDecimal("100");
  private static final BigDecimal THOUSAND = new BigDecimal("1000");

  static final String Q_PRODUCT = "CBAM_PRODUCT_ENTRY";
  static final String Q_FROM = "CBAM_REPORTING_PERIOD_FROM";
  static final String Q_TO = "CBAM_REPORTING_PERIOD_TO";
  static final String Q_IMPORT_YEAR = "IS_IMPORT_YEAR";
  static final String Q_DATA_SOURCE = "IS_DATA_SOURCE";
  /** Legacy free-text installation country (removed from the wizard in post/023). */
  static final String Q_INST_COUNTRY = "IS_INSTALLATION_COUNTRY";
  /** Id of the selected Settings installation (table {@code installation}). */
  public static final String Q_INST_REF = "IS_INSTALLATION_REF";
  static final String Q_PROCESS = "IS_PROCESS_ENTRY";
  static final String Q_FUEL = "IS_FUEL_ENTRY";
  static final String Q_MATERIAL = "IS_PROCESS_MATERIAL_ENTRY";
  static final String Q_MB = "IS_MASS_BALANCE_ENTRY";
  static final String Q_HEAT = "IS_HEAT_ENTRY";
  static final String Q_WG = "IS_WASTE_GAS_ENTRY";
  static final String Q_EL_PROD = "IS_EL_PRODUCED_ENTRY";
  static final String Q_ELECTRICITY = "IS_ELECTRICITY_ENTRY";
  static final String Q_PRECURSOR = "IS_PRECURSOR_ENTRY";
  static final String Q_PARAMS = "IS_REPORTING_PARAM_ENTRY";

  private static final Set<String> WASTE_GAS_FUELS =
      Set.of("BLAST_FURNACE_GAS", "OXYGEN_STEEL_FURNACE_GAS", "COKE_OVEN_GAS");

  /** Expected precursor categories per consuming category (G05d Table 2-2, p. 13-14). */
  private static final Map<SteelCategory, Set<SteelCategory>> EXPECTED_PRECURSORS = Map.of(
      SteelCategory.SINTERED_ORE, EnumSet.noneOf(SteelCategory.class),
      SteelCategory.FEMN, EnumSet.of(SteelCategory.SINTERED_ORE),
      SteelCategory.FECR, EnumSet.of(SteelCategory.SINTERED_ORE),
      SteelCategory.FENI, EnumSet.of(SteelCategory.SINTERED_ORE),
      SteelCategory.PIG_IRON, EnumSet.of(SteelCategory.HYDROGEN, SteelCategory.SINTERED_ORE,
          SteelCategory.FEMN, SteelCategory.FECR, SteelCategory.FENI, SteelCategory.PIG_IRON,
          SteelCategory.DRI),
      SteelCategory.DRI, EnumSet.of(SteelCategory.HYDROGEN, SteelCategory.SINTERED_ORE,
          SteelCategory.FEMN, SteelCategory.FECR, SteelCategory.FENI, SteelCategory.PIG_IRON,
          SteelCategory.DRI),
      SteelCategory.CRUDE_STEEL, EnumSet.of(SteelCategory.FEMN, SteelCategory.FECR,
          SteelCategory.FENI, SteelCategory.PIG_IRON, SteelCategory.DRI,
          SteelCategory.CRUDE_STEEL),
      SteelCategory.IRON_STEEL_PRODUCTS, EnumSet.of(SteelCategory.FEMN, SteelCategory.FECR,
          SteelCategory.FENI, SteelCategory.PIG_IRON, SteelCategory.DRI,
          SteelCategory.CRUDE_STEEL, SteelCategory.IRON_STEEL_PRODUCTS));

  /** Allowed routes per category (spec §3.1). */
  private static final Map<SteelCategory, Set<String>> ROUTES = Map.of(
      SteelCategory.SINTERED_ORE, Set.of("SINTERING", "PELLETISATION"),
      SteelCategory.FEMN, Set.of("EAF_SMELTING"),
      SteelCategory.FECR, Set.of("EAF_SMELTING"),
      SteelCategory.FENI, Set.of("EAF_SMELTING"),
      SteelCategory.PIG_IRON, Set.of("BLAST_FURNACE", "SMELTING_REDUCTION"),
      SteelCategory.DRI, Set.of("DIRECT_REDUCTION"),
      SteelCategory.CRUDE_STEEL, Set.of("BOF", "EAF"),
      SteelCategory.IRON_STEEL_PRODUCTS, Set.of("FORMING"));

  private static final Map<String, String> MESSAGES = Map.ofEntries(
      Map.entry("IS_W_INSTALLATION_MISSING",
          "Nije odabrano postrojenje iz postavki firme; država postrojenja nije poznata "
              + "(potrebna za zadani faktor mreže i provjeru porijekla)."),
      Map.entry("IS_E_PERIOD",
          "Izvještajni period mora biti unutar jedne kalendarske godine od 2026. nadalje; "
              + "godina uvoza mora biti ≥ 2026."),
      Map.entry("IS_E_CN_FORMAT", "CN kod mora imati 4 do 8 cifara."),
      Map.entry("IS_E_CN_TOO_SHORT",
          "CN kod nije dovoljno precizan: zadane vrijednosti (Prilog I Uredbe 2025/2621) se "
              + "razlikuju po podbrojevima. Unesite tačniji kod."),
      Map.entry("IS_E_CN_EXCLUDED", "CN kod je izuzet iz CBAM-a (Prilog I Uredbe 2023/956)."),
      Map.entry("IS_E_CN_NOT_CBAM_STEEL", "CN kod nije CBAM roba sektora željezo i čelik."),
      Map.entry("IS_E_QTY", "Količina mora biti veća od 0."),
      Map.entry("IS_E_CC_RANGE", "Udio (%) mora biti između 0 i 100."),
      Map.entry("IS_E_FACTOR_RANGE",
          "Faktor (OF, CF, η, EF, NCV) izvan dozvoljenog raspona ili nedostaje."),
      Map.entry("IS_E_METHOD",
          "Metoda nije dozvoljena za ovu kategoriju ili su uneseni redovi druge metode."),
      Map.entry("IS_E_CN_MULTI_PROCESS", "Isti CN kod izlazi iz više procesa."),
      Map.entry("IS_E_OUTPUT_CATEGORY", "Kategorija izlaznog CN koda nije obuhvaćena procesom."),
      Map.entry("IS_E_JOINT_NOT_ELIGIBLE",
          "Zajednički proces zahtijeva ≥ 2 kategorije i potvrdu da se prekursori ne prodaju."),
      Map.entry("IS_E_PRECURSOR_CYCLE", "Kružna referenca između procesa (prekursori)."),
      Map.entry("IS_E_PRECURSOR_SELF",
          "Prekursor upućuje na isti, nepoznat ili zajednički proces."),
      Map.entry("IS_E_PRECURSOR_ACTUAL_MISSING", "Stvarne vrijednosti prekursora nisu unesene."),
      Map.entry("IS_E_DV_NOT_FOUND", "Zadana vrijednost nije pronađena."),
      Map.entry("IS_E_SINTER_EL_MISSING",
          "Proces aglomerirane rude nema unesenu potrošnju električne energije."),
      Map.entry("IS_E_PROCESS_INVALID", "Rezultat nije izračunat jer proces sadrži grešku."),
      Map.entry("IS_E_NO_PRODUCTS", "Nema unesenih proizvoda."),
      Map.entry("IS_W_ATTR_NEGATIVE",
          "Pripisane emisije su negativne i postavljene na 0 (jednačina 55)."),
      Map.entry("IS_W_MB_NO_OUTPUT",
          "Maseni bilans nema izlaznih redova (ugljik u proizvodu/šljaci)."),
      Map.entry("IS_W_MB_NEGATIVE", "Zbir masenog bilansa je negativan."),
      Map.entry("IS_W_CC_DEVIATION",
          "Uneseni faktor odstupa više od 50 % od standardne vrijednosti."),
      Map.entry("IS_W_BIOMASS_UNVERIFIED", "Udio biomase nije provjeren (kriteriji održivosti)."),
      Map.entry("IS_W_DV_FALLBACK_OTHER",
          "Korištena je zadana vrijednost tabele 'Other countries and territories'."),
      Map.entry("IS_W_PRECURSOR_UNVERIFIED",
          "Stvarni podaci dobavljača nisu verifikovani – korištena je zadana vrijednost."),
      Map.entry("IS_W_PRECURSOR_UNUSUAL", "Neuobičajena kategorija prekursora za ovaj proces."),
      Map.entry("IS_W_MI_BELOW_ONE",
          "Specifična potrošnja prekursora < 1 – vjerovatno nije uključen otpad od rezanja."),
      Map.entry("IS_W_WG_EXPORT_NO_EVIDENCE", "Izvoz otpadnog plina bez dokaza – bez odbitka."),
      Map.entry("IS_W_WG_IN_FUEL",
          "Otpadni plin je unesen kao gorivo – provjerite dvostruko računanje."),
      Map.entry("IS_W_WG_EF_CAP",
          "EF mješavine goriva s otpadnim plinom ograničen na 56,1 t CO2/TJ."),
      Map.entry("IS_W_EL_NO_EVIDENCE",
          "EF električne energije bez dokaza – korišten zadani EF mreže."),
      Map.entry("IS_W_EL_IGNORED",
          "Električna energija se ne uračunava za ovaj proces (samo direktne emisije)."),
      Map.entry("IS_W_ORIGIN_EU", "Roba porijeklom iz EU – nije predmet CBAM-a."),
      Map.entry("IS_W_ORIGIN_EXEMPT", "Roba porijeklom iz zemlje izuzete iz CBAM-a (Prilog III)."),
      Map.entry("IS_W_ORIGIN_MISMATCH",
          "Država porijekla proizvoda razlikuje se od države postrojenja."),
      Map.entry("IS_W_PRODUCT_NO_PROCESS_DEFAULT_USED",
          "Proizvod nije izlaz nijednog procesa – korištena je zadana vrijednost."),
      Map.entry("IS_W_ORPHAN_ROW", "Red upućuje na nepostojeći proces i zanemaren je."),
      Map.entry("IS_W_REPORTING_PARAM_MISSING", "Nedostaje obavezni parametar za izvještaj."));

  private final SteelCalculationService calc;
  private final CbamDefaultValueService defaultValues;
  private final SteelCountryService countries;
  private final SteelCnService cnService;
  private final CbamStandardFactorRepository factors;
  private final ObjectMapper mapper;

  /** Creates the calculator. */
  public SteelResultCalculator(SteelCalculationService calc,
      CbamDefaultValueService defaultValues, SteelCountryService countries,
      SteelCnService cnService, CbamStandardFactorRepository factors, ObjectMapper mapper) {
    this.calc = calc;
    this.defaultValues = defaultValues;
    this.countries = countries;
    this.cnService = cnService;
    this.factors = factors;
    this.mapper = mapper;
  }

  /** Computes the steel result for the given answers. */
  public Outcome compute(List<CalculationAnswer> answers) {
    return compute(answers, null);
  }

  /**
   * Computes the steel result; {@code settingsInstallationCountry} is the country of the
   * installation selected from company Settings (IS_INSTALLATION_REF), or null if none.
   */
  public Outcome compute(List<CalculationAnswer> answers, String settingsInstallationCountry) {
    return new Run(answers, settingsInstallationCountry).execute();
  }

  /** Returns the selected Settings installation id (IS_INSTALLATION_REF answer), if any. */
  public static Optional<Long> installationRef(List<CalculationAnswer> answers) {
    String v = null;
    for (CalculationAnswer a : answers) {
      if (a.getQuestion() != null && Q_INST_REF.equals(a.getQuestion().getCode())) {
        v = a.getValueText();
      }
    }
    if (v == null || v.isBlank()) {
      return Optional.empty();
    }
    try {
      return Optional.of(Long.valueOf(v.trim()));
    } catch (NumberFormatException e) {
      return Optional.empty();
    }
  }

  // ===================================================================== run state

  private final class Run {
    private final List<CalculationAnswer> answers;
    private final List<Map<String, Object>> warnings = new ArrayList<>();
    private final List<CalculationResultItem> items = new ArrayList<>();
    private final List<MappingRow> mapping;
    private BigDecimal total = BigDecimal.ZERO;
    private boolean errors;
    private int yearRep;
    private int yearImp;
    private String installationCountry;
    private final Map<String, Proc> processes = new LinkedHashMap<>();
    private final Map<String, SeeResult> seeCache = new HashMap<>();
    private final Set<String> onPath = new LinkedHashSet<>();

    private final String settingsInstallationCountry;

    Run(List<CalculationAnswer> answers, String settingsInstallationCountry) {
      this.answers = answers;
      this.settingsInstallationCountry = settingsInstallationCountry;
      this.mapping = cnService.mappingRows();
    }

    Outcome execute() {
      Optional<Integer> from = SteelSector.parseYearValue(latest(Q_FROM));
      Optional<Integer> to = SteelSector.parseYearValue(latest(Q_TO));
      Optional<Integer> imp = SteelSector.parseYearValue(latest(Q_IMPORT_YEAR));
      boolean periodOk = from.isPresent() && from.get() >= SteelSector.FIRST_DEFINITIVE_YEAR
          && (to.isEmpty() || to.get().equals(from.get()));
      boolean importOk = imp.isPresent() && imp.get() >= SteelSector.FIRST_DEFINITIVE_YEAR;
      String source = latest(Q_DATA_SOURCE);
      boolean actual = "ACTUAL_VALUES".equalsIgnoreCase(source);
      Integer reportYear = actual ? from.orElse(null) : imp.orElse(null);
      if (!periodOk || !importOk) {
        error("IS_E_PERIOD", ctx("from", latest(Q_FROM), "to", latest(Q_TO), "import_year",
            latest(Q_IMPORT_YEAR)));
        return new Outcome(items, warnings, BigDecimal.ZERO, reportYear, true);
      }
      yearRep = from.get();
      yearImp = imp.get();
      List<Product> products = parseProducts();
      if (products.isEmpty()) {
        error("IS_E_NO_PRODUCTS", ctx());
      }
      if (actual) {
        installationCountry = settingsInstallationCountry != null
            && !settingsInstallationCountry.isBlank()
            ? settingsInstallationCountry.trim() : latest(Q_INST_COUNTRY);
        if (installationCountry == null || installationCountry.isBlank()) {
          installationCountry = null;
          warn("IS_W_INSTALLATION_MISSING", ctx("installation_ref", latest(Q_INST_REF)));
        }
        parseProcesses();
        computeAllProcesses();
      }
      for (Product p : products) {
        productResult(p, actual);
      }
      return new Outcome(items, warnings, total, reportYear, errors);
    }

    // ------------------------------------------------------------------ products

    List<Product> parseProducts() {
      List<Product> list = new ArrayList<>();
      int idx = 0;
      for (JsonNode n : rows(Q_PRODUCT)) {
        Product p = new Product();
        p.index = idx++;
        p.name = text(n, "product_name");
        p.cnRaw = text(n, "cn_code");
        p.quantity = dec(n, "quantity");
        p.origin = text(n, "country_of_origin");
        p.aggregatedCategory = text(n, "aggregated_category");
        list.add(p);
      }
      return list;
    }

    void productResult(Product p, boolean actual) {
      Map<String, Object> c = ctx("product_index", p.index, "cn", p.cnRaw);
      CnValidation v = SteelCnService.validate(p.cnRaw, true, mapping);
      if (!v.ok()) {
        error(v.errorCode(), c);
        return;
      }
      if (v.row().precursorOnly()) {
        error("IS_E_CN_NOT_CBAM_STEEL", c);
        return;
      }
      if (p.quantity == null || p.quantity.signum() <= 0) {
        error("IS_E_QTY", c);
        return;
      }
      SteelCategory category = productCategory(v, p.aggregatedCategory);
      Map<String, Object> snap = new LinkedHashMap<>();
      snap.put("unit", "t CO2e/t");
      snap.put("product_name", p.name);
      snap.put("cn_code", v.cnDigits());
      snap.put("category", category.name());
      snap.put("country_of_origin", p.origin);
      snap.put("quantity_t", p.quantity);

      OriginStatus origin = countries.originStatus(p.origin);
      if (origin != OriginStatus.THIRD_COUNTRY) {
        warn(origin == OriginStatus.EU ? "IS_W_ORIGIN_EU" : "IS_W_ORIGIN_EXEMPT",
            ctx("product_index", p.index, "country", p.origin));
        snap.put("data_source", "OUT_OF_SCOPE");
        writeProduct(p, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, snap);
        return;
      }
      if (actual) {
        Proc proc = processForOutput(v.cnDigits());
        if (proc != null) {
          if (installationCountry != null && p.origin != null
              && !installationCountry.equalsIgnoreCase(p.origin.trim())) {
            warn("IS_W_ORIGIN_MISMATCH", ctx("product_index", p.index, "country", p.origin,
                "installation_country", installationCountry));
          }
          if (proc.cnMulti.contains(v.cnDigits())) {
            error("IS_E_CN_MULTI_PROCESS", c);
            return;
          }
          SeeResult see = proc.valid ? see(proc.id) : null;
          if (see == null) {
            error("IS_E_PROCESS_INVALID", ctx("product_index", p.index, "process_id", proc.id));
            return;
          }
          snap.put("data_source", proc.defaultShare.signum() == 0 ? "ACTUAL" : "MIXED");
          snap.put("process_id", proc.id);
          snap.put("process_name", proc.name);
          snap.put("precursors", proc.precursorSnapshot);
          writeProduct(p, see.seeDirect(), see.seeIndirect(), proc.defaultShare, snap);
          return;
        }
        warn("IS_W_PRODUCT_NO_PROCESS_DEFAULT_USED", c);
      }
      DefaultResolution dr = lookupDefault(p.origin, v.cnDigits(), yearImp, false,
          ctx("product_index", p.index), category);
      if (dr == null) {
        return;
      }
      snap.put("data_source", "DEFAULT");
      snap.put("default_value", dr.snapshot());
      writeProduct(p, dr.seeDirect, dr.seeIndirect, HUNDRED, snap);
    }

    SteelCategory productCategory(CnValidation v, String aggregated) {
      if (v.row().ambiguous()) {
        Optional<SteelCategory> chosen = SteelCategory.fromCode(aggregated);
        if (chosen.isPresent() && (chosen.get() == SteelCategory.PIG_IRON
            || chosen.get() == SteelCategory.IRON_STEEL_PRODUCTS)) {
          return chosen.get();
        }
      }
      return v.row().category();
    }

    void writeProduct(Product p, BigDecimal seeDir, BigDecimal seeIndir, BigDecimal share,
        Map<String, Object> snap) {
      final BigDecimal seeTotal = seeDir.add(seeIndir, MC);
      final BigDecimal eeDir = p.quantity.multiply(seeDir, MC);
      final BigDecimal eeIndir = p.quantity.multiply(seeIndir, MC);
      final BigDecimal eeTotal = p.quantity.multiply(seeTotal, MC);
      String json = json(snap);
      productItem("IS_RESULT_SEE_DIR", p, seeDir, json, "SEE_dir (Eq. 59/62)");
      productItem("IS_RESULT_SEE_INDIR", p, seeIndir, json, "SEE_indir (Eq. 59/62)");
      productItem("IS_RESULT_SEE_TOTAL", p, seeTotal, json, "SEE_dir + SEE_indir");
      Map<String, Object> eeSnap = new LinkedHashMap<>(snap);
      eeSnap.put("unit", "t CO2e");
      String eeJson = json(eeSnap);
      productItem("IS_RESULT_EMBEDDED_DIR", p, eeDir, eeJson, "quantity x SEE_dir");
      productItem("IS_RESULT_EMBEDDED_INDIR", p, eeIndir, eeJson, "quantity x SEE_indir");
      productItem("IS_RESULT_EMBEDDED_TOTAL", p, eeTotal, eeJson, "quantity x SEE_total");
      Map<String, Object> shareSnap = new LinkedHashMap<>(snap);
      shareSnap.put("unit", "%");
      productItem("IS_RESULT_DEFAULT_SHARE", p, share, json(shareSnap),
          "sum(default M_i x SEE_i) / (AL x SEE) x 100 (2547 Annex IV 1.1 item 15(d))");
      total = total.add(eeTotal, MC);
    }

    void productItem(String code, Product p, BigDecimal value, String snapshot, String expr) {
      items.add(item(code, "PRODUCT", p.index, value, snapshot, expr));
    }

    // ----------------------------------------------------------------- processes

    void parseProcesses() {
      int ord = 0;
      Map<String, List<String>> cnToProcess = new HashMap<>();
      for (JsonNode n : rows(Q_PROCESS)) {
        Proc pr = new Proc();
        pr.id = text(n, "process_id");
        pr.ordinal = ord++;
        pr.name = text(n, "naziv");
        pr.joint = "JOINT".equalsIgnoreCase(text(n, "tip"));
        pr.category = SteelCategory.fromCode(text(n, "kategorija")).orElse(null);
        pr.massBalance = "MASS_BALANCE".equalsIgnoreCase(text(n, "metoda"));
        if (pr.id == null || processes.containsKey(pr.id)) {
          error("IS_E_PRECURSOR_SELF", ctx("process_id", pr.id, "reason", "duplicate id"));
          continue;
        }
        processes.put(pr.id, pr);
        if (pr.joint) {
          for (JsonNode c : iter(n.get("obuhvacene_kategorije"))) {
            SteelCategory.fromCode(c.asText()).ifPresent(pr.covered::add);
          }
          if (pr.covered.size() < 2 || !bool(n, "potvrda_bez_prodaje")) {
            procError(pr, "IS_E_JOINT_NOT_ELIGIBLE", ctx("process_id", pr.id));
          }
          if (pr.category == null) {
            pr.category = pr.covered.stream()
                .max((a, b) -> Integer.compare(a.rank(), b.rank())).orElse(null);
          }
        } else if (pr.category != null) {
          pr.covered.add(pr.category);
        }
        if (pr.category == null || pr.category == SteelCategory.HYDROGEN) {
          procError(pr, "IS_E_OUTPUT_CATEGORY", ctx("process_id", pr.id, "reason", "category"));
        }
        boolean mbRequired = pr.covered.stream().anyMatch(SteelCategory::massBalanceMandatory);
        if (mbRequired && !pr.massBalance) {
          procError(pr, "IS_E_METHOD",
              ctx("process_id", pr.id, "reason", "mass balance mandatory"));
        }
        for (JsonNode r : iter(n.get("ruta"))) {
          String route = r.asText();
          boolean allowed = pr.covered.stream()
              .anyMatch(cat -> ROUTES.getOrDefault(cat, Set.of()).contains(route));
          if (!allowed) {
            procError(pr, "IS_E_METHOD", ctx("process_id", pr.id, "route", route));
          }
        }
        BigDecimal al = BigDecimal.ZERO;
        for (JsonNode o : iter(n.get("proizvodi"))) {
          String cn = text(o, "cn_code");
          BigDecimal q = dec(o, "kolicina");
          CnValidation v = SteelCnService.validate(cn, true, mapping);
          if (!v.ok()) {
            procError(pr, v.errorCode(), ctx("process_id", pr.id, "cn", cn));
            continue;
          }
          SteelCategory oc = v.row().category();
          boolean covered = pr.covered.contains(oc) || (v.row().ambiguous()
              && pr.covered.contains(SteelCategory.PIG_IRON));
          if (!covered) {
            procError(pr, "IS_E_OUTPUT_CATEGORY", ctx("process_id", pr.id, "cn", cn));
          }
          if (q == null || q.signum() <= 0) {
            procError(pr, "IS_E_QTY", ctx("process_id", pr.id, "cn", cn));
            continue;
          }
          pr.outputs.add(v.cnDigits());
          cnToProcess.computeIfAbsent(v.cnDigits(), k -> new ArrayList<>()).add(pr.id);
          al = al.add(q, MC);
        }
        pr.al = al;
        if (al.signum() <= 0) {
          procError(pr, "IS_E_QTY", ctx("process_id", pr.id, "reason", "AL"));
        }
      }
      for (Map.Entry<String, List<String>> e : cnToProcess.entrySet()) {
        if (e.getValue().size() > 1) {
          for (String pid : e.getValue()) {
            processes.get(pid).cnMulti.add(e.getKey());
          }
          error("IS_E_CN_MULTI_PROCESS", ctx("cn", e.getKey(), "processes", e.getValue()));
        }
      }
      assignRows(Q_FUEL, (pr, n) -> pr.fuels.add(n));
      assignRows(Q_MATERIAL, (pr, n) -> pr.materials.add(n));
      assignRows(Q_MB, (pr, n) -> pr.massBalanceRows.add(n));
      assignRows(Q_HEAT, (pr, n) -> pr.heat.add(n));
      assignRows(Q_WG, (pr, n) -> pr.wasteGas.add(n));
      assignRows(Q_EL_PROD, (pr, n) -> pr.elProduced.add(n));
      assignRows(Q_ELECTRICITY, (pr, n) -> pr.electricity.add(n));
      assignRows(Q_PRECURSOR, (pr, n) -> pr.precursors.add(n));
      assignRows(Q_PARAMS, (pr, n) -> pr.params.add(n));
    }

    void assignRows(String question, java.util.function.BiConsumer<Proc, JsonNode> sink) {
      for (JsonNode n : rows(question)) {
        Proc pr = processes.get(text(n, "process_id"));
        if (pr == null) {
          warn("IS_W_ORPHAN_ROW", ctx("question", question, "row_id", text(n, "row_id"),
              "process_id", text(n, "process_id")));
        } else {
          sink.accept(pr, n);
        }
      }
    }

    void computeAllProcesses() {
      for (Proc pr : processes.values()) {
        try {
          attributed(pr);
        } catch (SteelCalculationException e) {
          procError(pr, e.getCode(), ctx("process_id", pr.id, "detail", e.getMessage()));
        }
        checkReportingParams(pr);
      }
      for (Proc pr : processes.values()) {
        if (pr.valid) {
          see(pr.id);
        }
      }
      for (Proc pr : processes.values()) {
        if (!pr.valid || !pr.seeDone) {
          continue;
        }
        SeeResult s = seeCache.get(pr.id);
        String pass = pr.id;
        String snap = json(pr.snapshot("t CO2"));
        items.add(item("IS_PROC_DIREM_STAR", pass, pr.ordinal, pr.dirEmStar, snap,
            "sum Eq. 5/11 (standard) or Eq. 12 (mass balance)"));
        items.add(item("IS_PROC_EMH_IMP", pass, pr.ordinal, pr.emhImp, snap, "Q_imp x EF_heat"));
        items.add(item("IS_PROC_EMH_EXP", pass, pr.ordinal, pr.emhExp, snap, "Q_exp x EF_heat"));
        items.add(item("IS_PROC_WG_IMP", pass, pr.ordinal, pr.wgImp, snap, "E_WG x 56.1 (Eq. 53)"));
        items.add(item("IS_PROC_WG_EXP", pass, pr.ordinal, pr.wgExp, snap,
            "E_WG x 56.1 x 0.667 (Eq. 54)"));
        items.add(item("IS_PROC_EMEL_PROD", pass, pr.ordinal, pr.elProd, snap, "MWh x EF"));
        items.add(item("IS_PROC_ATTR_DIR", pass, pr.ordinal, s.attributedDirect(), snap,
            "DirEm* + EmH,imp - EmH,exp + WGcorr,imp - WGcorr,exp - Emel,prod (Eq. 55)"));
        items.add(item("IS_PROC_ATTR_INDIR", pass, pr.ordinal, s.attributedIndirect(), snap,
            "MWh x EF_el (Eq. 56)"));
        items.add(item("IS_PROC_AL", pass, pr.ordinal, pr.al, json(pr.snapshot("t")),
            "sum outputs"));
        items.add(item("IS_PROC_PREC_EE_DIR", pass, pr.ordinal, s.precursorEmbeddedDirect(), snap,
            "sum M_i x SEE_i,dir (Eq. 60)"));
        items.add(item("IS_PROC_PREC_EE_INDIR", pass, pr.ordinal, s.precursorEmbeddedIndirect(),
            snap, "sum M_i x SEE_i,indir (Eq. 60)"));
        String seeSnap = json(pr.snapshot("t CO2e/t"));
        items.add(item("IS_PROC_SEE_DIR", pass, pr.ordinal, s.seeDirect(), seeSnap, "Eq. 59"));
        items.add(item("IS_PROC_SEE_INDIR", pass, pr.ordinal, s.seeIndirect(), seeSnap, "Eq. 59"));
        items.add(item("IS_PROC_SEE_TOTAL", pass, pr.ordinal, s.specificEmbeddedEmissions(),
            seeSnap, "SEE_dir + SEE_indir"));
      }
    }

    /** Steps (1)-(6) of spec §6.3 for one process. */
    void attributed(Proc pr) {
      if (!pr.massBalance && !pr.massBalanceRows.isEmpty()) {
        procError(pr, "IS_E_METHOD", ctx("process_id", pr.id, "reason", "mass balance rows"));
      }
      if (pr.massBalance && (!pr.fuels.isEmpty() || !pr.materials.isEmpty())) {
        procError(pr, "IS_E_METHOD", ctx("process_id", pr.id, "reason", "standard rows"));
      }
      BigDecimal dirEm = BigDecimal.ZERO;
      if (pr.massBalance) {
        boolean hasOutput = false;
        for (JsonNode n : pr.massBalanceRows) {
          boolean out = "OUTPUT".equalsIgnoreCase(text(n, "smjer"));
          hasOutput |= out;
          dirEm = dirEm.add(massBalanceRow(pr, n, out), MC);
        }
        if (!hasOutput) {
          warn("IS_W_MB_NO_OUTPUT", ctx("process_id", pr.id));
        }
        if (dirEm.signum() < 0) {
          warn("IS_W_MB_NEGATIVE", ctx("process_id", pr.id, "value", dirEm));
        }
      } else {
        for (JsonNode n : pr.fuels) {
          dirEm = dirEm.add(fuelRow(pr, n), MC);
        }
        for (JsonNode n : pr.materials) {
          dirEm = dirEm.add(materialRow(pr, n), MC);
        }
      }
      pr.dirEmStar = dirEm;
      for (JsonNode n : pr.heat) {
        BigDecimal em = heatRow(pr, n);
        if ("EXPORT".equalsIgnoreCase(text(n, "smjer"))) {
          pr.emhExp = pr.emhExp.add(em, MC);
        } else {
          pr.emhImp = pr.emhImp.add(em, MC);
        }
      }
      for (JsonNode n : pr.wasteGas) {
        wasteGasRow(pr, n);
      }
      for (JsonNode n : pr.elProduced) {
        BigDecimal mwh = nonNegative(pr, dec(n, "mwh"), "mwh");
        BigDecimal ef = nonNegative(pr, dec(n, "ef"), "ef");
        pr.elProd = pr.elProd.add(mwh.multiply(ef, MC), MC);
      }
      BigDecimal raw = pr.dirEmStar.add(pr.emhImp).subtract(pr.emhExp).add(pr.wgImp)
          .subtract(pr.wgExp).subtract(pr.elProd);
      if (raw.signum() < 0) {
        warn("IS_W_ATTR_NEGATIVE", ctx("process_id", pr.id, "value", raw));
      }
      pr.attrDir = calc.attributedDirectEmissions(pr.dirEmStar, pr.emhImp, pr.emhExp, pr.wgImp,
          pr.wgExp, pr.elProd);
      boolean sinter = pr.covered.contains(SteelCategory.SINTERED_ORE);
      if (sinter) {
        if (pr.electricity.isEmpty()) {
          procError(pr, "IS_E_SINTER_EL_MISSING", ctx("process_id", pr.id));
        }
        for (JsonNode n : pr.electricity) {
          pr.attrIndir = pr.attrIndir.add(electricityRow(pr, n), MC);
        }
      } else if (!pr.electricity.isEmpty()) {
        warn("IS_W_EL_IGNORED", ctx("process_id", pr.id));
      }
    }

    BigDecimal fuelRow(Proc pr, JsonNode n) {
      String fuel = text(n, "gorivo");
      String unit = Optional.ofNullable(text(n, "jedinica")).orElse("t");
      BigDecimal qty = positive(pr, dec(n, "kolicina"), "kolicina");
      Optional<CbamStandardFactor> sf = fuel == null ? Optional.empty()
          : factors.findFirstByCategoryAndWizardCode("FUEL", fuel);
      BigDecimal ncv = dec(n, "ncv");
      BigDecimal ef = dec(n, "ef");
      Map<String, Object> rs = rowSnap(n);
      rs.put("factor_source", ef == null && sf.isPresent() ? sf.get().getSource() : "USER");
      if (ef == null) {
        ef = sf.map(CbamStandardFactor::getEmissionFactor).orElse(null);
      }
      BigDecimal tj;
      if ("TJ".equalsIgnoreCase(unit)) {
        tj = qty;
      } else {
        if (ncv == null && "t".equalsIgnoreCase(unit)) {
          ncv = sf.map(CbamStandardFactor::getNcv).orElse(null);
        }
        if (ncv == null || ncv.signum() <= 0) {
          throw new SteelCalculationException("IS_E_FACTOR_RANGE", "ncv");
        }
        tj = qty.multiply(ncv, MC).divide(THOUSAND, MC);
      }
      if (ef == null || ef.signum() < 0) {
        throw new SteelCalculationException("IS_E_FACTOR_RANGE", "ef");
      }
      final BigDecimal of = fraction(dec(n, "of"), BigDecimal.ONE, "of");
      BigDecimal bf = percent(dec(n, "bf_posto"));
      if (bf.signum() > 0) {
        warn("IS_W_BIOMASS_UNVERIFIED", ctx("process_id", pr.id, "row_id", text(n, "row_id")));
      }
      if (fuel != null && WASTE_GAS_FUELS.contains(fuel)) {
        warn("IS_W_WG_IN_FUEL", ctx("process_id", pr.id, "fuel", fuel));
      }
      deviation(pr, sf.map(CbamStandardFactor::getEmissionFactor).orElse(null), ef, fuel);
      BigDecimal em = calc.combustionEmissions(new FuelStream(tj, BigDecimal.ONE, ef, of,
          bf.divide(HUNDRED, MC)));
      rs.put("ad_tj", tj);
      rs.put("ef_used", ef);
      rs.put("em_t_co2", em);
      pr.rowSnapshots.add(rs);
      return em;
    }

    BigDecimal materialRow(Proc pr, JsonNode n) {
      String mat = text(n, "materijal");
      final BigDecimal qty = positive(pr, dec(n, "kolicina"), "kolicina");
      final BigDecimal share = n.hasNonNull("udio_posto") && !text(n, "udio_posto", "").isBlank()
          ? percent(dec(n, "udio_posto")) : HUNDRED;
      BigDecimal ef = dec(n, "ef");
      Optional<CbamStandardFactor> sf = findMaterial(mat, text(n, "metoda_karbonata"));
      Map<String, Object> rs = rowSnap(n);
      rs.put("factor_source", ef == null && sf.isPresent() ? sf.get().getSource() : "USER");
      if (ef == null) {
        ef = sf.map(CbamStandardFactor::getEmissionFactor).orElse(null);
      }
      if (ef == null || ef.signum() < 0) {
        throw new SteelCalculationException("IS_E_FACTOR_RANGE", "ef");
      }
      BigDecimal cf = fraction(dec(n, "cf"), BigDecimal.ONE, "cf");
      BigDecimal em = calc.processEmissions(qty.multiply(share, MC).divide(HUNDRED, MC), ef, cf);
      rs.put("ef_used", ef);
      rs.put("em_t_co2", em);
      pr.rowSnapshots.add(rs);
      return em;
    }

    Optional<CbamStandardFactor> findMaterial(String code, String method) {
      if (code == null) {
        return Optional.empty();
      }
      List<String> cats = "B".equalsIgnoreCase(method)
          ? List.of("OXIDE", "STEEL_MATERIAL", "CARBONATE")
          : List.of("CARBONATE", "STEEL_MATERIAL", "OXIDE");
      for (String cat : cats) {
        Optional<CbamStandardFactor> f = factors.findFirstByCategoryAndWizardCode(cat, code);
        if (f.isPresent()) {
          return f;
        }
      }
      return Optional.empty();
    }

    BigDecimal massBalanceRow(Proc pr, JsonNode n, boolean output) {
      BigDecimal qty = positive(pr, dec(n, "kolicina"), "kolicina");
      String mode = Optional.ofNullable(text(n, "nacin_unosa")).orElse("CC");
      String mat = text(n, "materijal");
      Optional<CbamStandardFactor> sf = mat == null ? Optional.empty()
          : factors.findFirstByCategoryAndWizardCode("STEEL_MATERIAL", mat);
      Map<String, Object> rs = rowSnap(n);
      BigDecimal cc;
      // CHECKSTYLE.OFF: LeftCurly
      switch (mode.toUpperCase()) {
        case "EF_T": {
          BigDecimal ef = dec(n, "ef_t");
          rs.put("factor_source", ef == null && sf.isPresent() ? sf.get().getSource() : "USER");
          if (ef == null) {
            ef = sf.map(CbamStandardFactor::getEmissionFactor).orElse(null);
          }
          if (ef == null || ef.signum() < 0) {
            throw new SteelCalculationException("IS_E_FACTOR_RANGE", "ef_t");
          }
          cc = calc.carbonContentFromEfPerTonne(ef);
          break;
        }
        case "EF_TJ": {
          BigDecimal ef = dec(n, "ef_tj");
          BigDecimal ncv = dec(n, "ncv");
          rs.put("factor_source", "USER");
          if (ef == null || ef.signum() < 0 || ncv == null || ncv.signum() <= 0) {
            throw new SteelCalculationException("IS_E_FACTOR_RANGE", "ef_tj/ncv");
          }
          cc = calc.carbonContentFromEfPerTj(ef, ncv.divide(THOUSAND, MC));
          break;
        }
        default: {
          BigDecimal ccp = dec(n, "cc_posto");
          rs.put("factor_source", ccp == null && sf.isPresent() ? sf.get().getSource() : "USER");
          BigDecimal tableCc = sf.map(CbamStandardFactor::getCarbonContent).orElse(null);
          if (ccp == null) {
            if (tableCc == null) {
              throw new SteelCalculationException("IS_E_CC_RANGE", "cc_posto");
            }
            cc = tableCc;
          } else {
            cc = percent(ccp).divide(HUNDRED, MC);
            deviation(pr, tableCc, cc, mat);
          }
          break;
        }
      }
      // CHECKSTYLE.ON: LeftCurly
      BigDecimal bf = percent(dec(n, "bf_posto"));
      if (bf.signum() > 0) {
        warn("IS_W_BIOMASS_UNVERIFIED", ctx("process_id", pr.id, "row_id", text(n, "row_id")));
      }
      MassBalanceStream s = new MassBalanceStream(qty, cc, output, bf.divide(HUNDRED, MC));
      BigDecimal em = calc.massBalanceEmissions(s);
      rs.put("cc_used", cc);
      rs.put("em_t_co2", em);
      pr.rowSnapshots.add(rs);
      return em;
    }

    BigDecimal heatRow(Proc pr, JsonNode n) {
      final BigDecimal q = nonNegative(pr, dec(n, "kolicina_tj"), "kolicina_tj");
      String method = Optional.ofNullable(text(n, "metoda_ef")).orElse("STANDARD_90")
          .toUpperCase();
      if ("SUPPLIER_VERIFIED".equals(method) && !bool(n, "dokazi")) {
        method = "STANDARD_90";
      }
      BigDecimal ef;
      // CHECKSTYLE.OFF: LeftCurly
      switch (method) {
        case "SUPPLIER_VERIFIED":
          ef = nonNegative(pr, dec(n, "ef_toplote"), "ef_toplote");
          break;
        case "FUEL_MIX": {
          BigDecimal mix = nonNegative(pr, dec(n, "ef_mix"), "ef_mix");
          if (bool(n, "sadrzi_otpadni_plin")
              && mix.compareTo(SteelCalculationService.EF_NATURAL_GAS) > 0) {
            warn("IS_W_WG_EF_CAP", ctx("process_id", pr.id, "ef_mix", mix));
            mix = SteelCalculationService.EF_NATURAL_GAS;
          }
          ef = calc.heatEfFromFuelMix(mix, dec(n, "eta"));
          break;
        }
        case "CHP": {
          JsonNode c = n.path("chp");
          ef = calc.heatEfFromChp(dec(c, "em_chp"), dec(c, "q_net_tj"), dec(c, "e_el_tj"),
              dec(c, "e_in_tj"), dec(c, "eta_ref_heat"), dec(c, "eta_ref_el"));
          break;
        }
        case "ZERO":
          ef = BigDecimal.ZERO;
          break;
        default: {
          String fuel = text(n, "gorivo_standard");
          BigDecimal fuelEf = fuel == null ? null
              : factors.findFirstByCategoryAndWizardCode("FUEL", fuel)
                  .map(CbamStandardFactor::getEmissionFactor).orElse(null);
          if (fuelEf == null) {
            throw new SteelCalculationException("IS_E_FACTOR_RANGE", "gorivo_standard");
          }
          ef = calc.heatEfStandard(fuelEf);
          break;
        }
      }
      // CHECKSTYLE.ON: LeftCurly
      Map<String, Object> rs = rowSnap(n);
      rs.put("ef_heat_used", ef);
      BigDecimal em = calc.heatImportEmissions(q, ef);
      rs.put("em_t_co2", em);
      pr.rowSnapshots.add(rs);
      return em;
    }

    void wasteGasRow(Proc pr, JsonNode n) {
      String unit = Optional.ofNullable(text(n, "jedinica")).orElse("TJ");
      BigDecimal qty = positive(pr, dec(n, "kolicina"), "kolicina");
      BigDecimal tj;
      if ("TJ".equalsIgnoreCase(unit)) {
        tj = qty;
      } else {
        BigDecimal ncv = dec(n, "ncv");
        if (ncv == null && "t".equalsIgnoreCase(unit) && text(n, "plin") != null) {
          ncv = factors.findFirstByCategoryAndWizardCode("FUEL", text(n, "plin"))
              .map(CbamStandardFactor::getNcv).orElse(null);
        }
        if (ncv == null || ncv.signum() <= 0) {
          throw new SteelCalculationException("IS_E_FACTOR_RANGE", "ncv");
        }
        tj = qty.multiply(ncv, MC).divide(THOUSAND, MC);
      }
      Map<String, Object> rs = rowSnap(n);
      rs.put("e_wg_tj", tj);
      if ("EXPORT".equalsIgnoreCase(text(n, "smjer"))) {
        if (!bool(n, "dokazi")) {
          warn("IS_W_WG_EXPORT_NO_EVIDENCE", ctx("process_id", pr.id, "row_id",
              text(n, "row_id")));
          rs.put("em_t_co2", BigDecimal.ZERO);
        } else {
          BigDecimal em = calc.wasteGasExportCorrection(tj, BigDecimal.ONE,
              SteelCalculationService.EF_NATURAL_GAS, null);
          pr.wgExp = pr.wgExp.add(em, MC);
          rs.put("em_t_co2", em);
        }
      } else {
        BigDecimal em = calc.wasteGasImportCorrection(tj, BigDecimal.ONE,
            SteelCalculationService.EF_NATURAL_GAS);
        pr.wgImp = pr.wgImp.add(em, MC);
        rs.put("em_t_co2", em);
      }
      pr.rowSnapshots.add(rs);
    }

    BigDecimal electricityRow(Proc pr, JsonNode n) {
      BigDecimal mwh = nonNegative(pr, dec(n, "mwh"), "mwh");
      String src = Optional.ofNullable(text(n, "izvor")).orElse("GRID").toUpperCase();
      String country = Optional.ofNullable(text(n, "drzava")).orElse(installationCountry);
      Map<String, Object> rs = rowSnap(n);
      BigDecimal ef;
      if (!"GRID".equals(src) && bool(n, "dokazi") && dec(n, "ef") != null) {
        ef = nonNegative(pr, dec(n, "ef"), "ef");
        rs.put("factor_source", "USER");
      } else {
        if (!"GRID".equals(src)) {
          warn("IS_W_EL_NO_EVIDENCE", ctx("process_id", pr.id, "row_id", text(n, "row_id")));
        }
        SteelCountryService.GridEf g = countries.gridEf(country).orElseThrow(
            () -> new SteelCalculationException("IS_E_FACTOR_RANGE", "grid EF"));
        ef = g.efPerMwh();
        rs.put("factor_source", g.source());
        rs.put("grid_country", g.country());
      }
      BigDecimal em = calc.indirectEmissions(mwh, ef);
      rs.put("ef_used", ef);
      rs.put("em_t_co2", em);
      pr.rowSnapshots.add(rs);
      return em;
    }

    // ---------------------------------------------------------------- SEE / precursors

    /** SEE of a process (spec §6.3 steps 8-11), recursive with cycle detection. */
    SeeResult see(String pid) {
      Proc pr = processes.get(pid);
      if (pr == null || !pr.valid) {
        return null;
      }
      if (pr.seeDone) {
        return seeCache.get(pid);
      }
      if (!onPath.add(pid)) {
        procError(pr, "IS_E_PRECURSOR_CYCLE", ctx("process_id", pid, "path",
            new ArrayList<>(onPath)));
        return null;
      }
      try {
        List<PrecursorContribution> list = new ArrayList<>();
        BigDecimal defaultEe = BigDecimal.ZERO;
        for (JsonNode n : pr.precursors) {
          Map<String, Object> ps = new LinkedHashMap<>();
          PrecursorContribution c = precursor(pr, n, ps);
          if (c == null) {
            pr.valid = false;
            return null;
          }
          BigDecimal mi = calc.specificMassConsumption(c.mass(), pr.al);
          ps.put("m_i", mi);
          ps.put("see_dir", c.seeDirect());
          ps.put("see_indir", c.seeIndirect());
          pr.precursorSnapshot.add(ps);
          if (Boolean.TRUE.equals(ps.get("is_default"))) {
            defaultEe = defaultEe.add(c.mass().multiply(c.seeDirect().add(c.seeIndirect()), MC),
                MC);
          }
          if (pr.category == SteelCategory.IRON_STEEL_PRODUCTS && pr.precursors.size() == 1
              && mi.compareTo(BigDecimal.ONE) < 0) {
            warn("IS_W_MI_BELOW_ONE", ctx("process_id", pid, "m_i", mi));
          }
          list.add(c);
        }
        SeeResult s = calc.combine(pr.attrDir, pr.attrIndir, pr.al, list);
        BigDecimal denom = pr.al.multiply(s.specificEmbeddedEmissions(), MC);
        pr.defaultShare = denom.signum() == 0 ? BigDecimal.ZERO
            : defaultEe.divide(denom, MC).multiply(HUNDRED, MC);
        seeCache.put(pid, s);
        pr.seeDone = true;
        return s;
      } catch (SteelCalculationException e) {
        procError(pr, e.getCode(), ctx("process_id", pid, "detail", e.getMessage()));
        return null;
      } finally {
        onPath.remove(pid);
      }
    }

    PrecursorContribution precursor(Proc pr, JsonNode n, Map<String, Object> ps) {
      String cn = text(n, "cn_code");
      ps.put("row_id", text(n, "row_id"));
      ps.put("cn_code", cn);
      BigDecimal mass = dec(n, "kolicina");
      ps.put("mass_t", mass);
      Map<String, Object> c = ctx("process_id", pr.id, "cn", cn, "row_id", text(n, "row_id"));
      if (mass == null || mass.signum() <= 0) {
        procError(pr, "IS_E_QTY", c);
        return null;
      }
      if ("INTERNAL_PROCESS".equalsIgnoreCase(text(n, "izvor"))) {
        String q = text(n, "izvorni_process_id");
        Proc src = q == null ? null : processes.get(q);
        if (src == null || q.equals(pr.id) || src.joint) {
          procError(pr, "IS_E_PRECURSOR_SELF", c);
          return null;
        }
        unusual(pr, src.category, cn);
        if (onPath.contains(q)) {
          procError(pr, "IS_E_PRECURSOR_CYCLE", ctx("process_id", pr.id, "precursor_process", q,
              "path", new ArrayList<>(onPath)));
          return null;
        }
        SeeResult s = see(q);
        if (s == null) {
          if (pr.valid) {
            procError(pr, "IS_E_PROCESS_INVALID", ctx("process_id", pr.id, "precursor_process",
                q));
          }
          return null;
        }
        ps.put("source", "INTERNAL");
        ps.put("process_id", q);
        return new PrecursorContribution(mass, s.seeDirect(), s.seeIndirect());
      }
      CnValidation v = SteelCnService.validate(cn, false, mapping);
      if (!v.ok()) {
        procError(pr, v.errorCode(), c);
        return null;
      }
      SteelCategory cat = SteelCategory.fromCode(text(n, "kategorija"))
          .filter(x -> v.row().ambiguous()).orElse(v.row().category());
      unusual(pr, cat, cn);
      boolean unknown = bool(n, "drzava_nepoznata");
      String country = text(n, "drzava");
      if (!unknown && countries.isZeroRatedOrigin(country)) {
        ps.put("source", "ZERO_EU_EXEMPT");
        ps.put("country", country);
        return new PrecursorContribution(mass, BigDecimal.ZERO, BigDecimal.ZERO);
      }
      boolean actual = "ACTUAL".equalsIgnoreCase(text(n, "podaci"));
      if (actual && bool(n, "verifikovano")) {
        BigDecimal sd = dec(n, "see_direktne");
        if (sd == null || sd.signum() < 0) {
          procError(pr, "IS_E_PRECURSOR_ACTUAL_MISSING", c);
          return null;
        }
        BigDecimal si = Optional.ofNullable(dec(n, "see_indirektne")).orElse(BigDecimal.ZERO);
        ps.put("source", "VERIFIED_SUPPLIER");
        ps.put("country", country);
        return new PrecursorContribution(mass, sd, si);
      }
      if (actual) {
        warn("IS_W_PRECURSOR_UNVERIFIED", c);
      }
      Integer prodYear = SteelSector.parseYearValue(text(n, "godina_proizvodnje"))
          .orElse(yearRep);
      int year = Math.max(SteelSector.FIRST_DEFINITIVE_YEAR, prodYear);
      DefaultResolution dr = lookupDefault(country, v.cnDigits(), year, unknown, c, cat);
      if (dr == null) {
        pr.valid = false;
        return null;
      }
      ps.put("source", unknown ? "DEFAULT_ANNEX_IV" : "DEFAULT_ANNEX_I");
      ps.put("country", unknown ? null : country);
      ps.put("default_value", dr.snapshot());
      ps.put("is_default", true);
      return new PrecursorContribution(mass, dr.seeDirect, dr.seeIndirect);
    }

    void unusual(Proc pr, SteelCategory precursorCategory, String cn) {
      if (precursorCategory == null || pr.category == null) {
        return;
      }
      Set<SteelCategory> expected = new HashSet<>();
      for (SteelCategory c : pr.covered) {
        expected.addAll(EXPECTED_PRECURSORS.getOrDefault(c, Set.of()));
      }
      if (!expected.contains(precursorCategory)) {
        warn("IS_W_PRECURSOR_UNUSUAL", ctx("process_id", pr.id, "cn", cn, "category",
            precursorCategory.name()));
      }
    }

    // --------------------------------------------------------------- default values

    /** Spec §6.4 incl. direct/indirect split of §6.2 step 5. Emits errors/warnings. */
    DefaultResolution lookupDefault(String country, String digits, int year, boolean annexFour,
        Map<String, Object> context, SteelCategory category) {
      String sector = digits.startsWith(SteelCnService.HYDROGEN_DIGITS) ? "HYDROGEN"
          : SteelCnService.SECTOR;
      if (defaultValues.isTooShort(digits, sector)) {
        // 2025/2621 Annex I has different values below this code: a more precise code is needed.
        error("IS_E_CN_TOO_SHORT", context);
        return null;
      }
      Optional<DefaultValueResult> r = annexFour
          ? defaultValues.getUnknownOriginPrecursorDefault(digits, year)
          : defaultValues.getDefault(digits, country, year);
      if (r.isEmpty()) {
        Map<String, Object> c = new LinkedHashMap<>(context);
        c.put("country", country);
        c.put("year", year);
        error("IS_E_DV_NOT_FOUND", c);
        return null;
      }
      DefaultValueResult dv = r.get();
      if (dv.fallbackUsed()) {
        Map<String, Object> c = new LinkedHashMap<>(context);
        c.put("country", country);
        c.put("cn", digits);
        warn("IS_W_DV_FALLBACK_OTHER", c);
      }
      int markup = CbamDefaultValueService.markupPct(year);
      BigDecimal factor = BigDecimal.ONE.add(BigDecimal.valueOf(markup).divide(HUNDRED, MC));
      BigDecimal indir = !annexFour && dv.indirect() != null
          ? dv.indirect().multiply(factor, MC) : BigDecimal.ZERO;
      DefaultResolution res = new DefaultResolution();
      res.result = dv;
      res.markup = markup;
      res.seeIndirect = indir;
      res.seeDirect = dv.valueForYear().subtract(indir, MC);
      return res;
    }

    // ------------------------------------------------------------- reporting params

    void checkReportingParams(Proc pr) {
      for (SteelCategory cat : pr.covered) {
        List<String> required = switch (cat) {
          case PIG_IRON, DRI -> List.of("redukciono_sredstvo", "mn_posto", "cr_posto",
              "ni_posto", "ostali_legirni_posto");
          case FEMN -> List.of("mn_posto", "c_posto");
          case FECR -> List.of("cr_posto", "c_posto");
          case FENI -> List.of("ni_posto", "c_posto");
          case CRUDE_STEEL, IRON_STEEL_PRODUCTS -> List.of("mn_posto", "cr_posto", "ni_posto",
              "ostali_legirni_posto", "otpad_t_po_t", "pre_consumer_otpad_posto");
          default -> List.of();
        };
        if (required.isEmpty()) {
          continue;
        }
        JsonNode row = pr.params.stream()
            .filter(p -> !pr.joint || cat.name().equalsIgnoreCase(text(p, "kategorija", "")))
            .findFirst().orElse(pr.params.isEmpty() ? null : pr.params.get(0));
        List<String> missing = new ArrayList<>();
        for (String f : required) {
          if (row == null || text(row, f, "").isBlank()) {
            missing.add(f);
          }
        }
        if (!missing.isEmpty()) {
          warn("IS_W_REPORTING_PARAM_MISSING", ctx("process_id", pr.id, "category", cat.name(),
              "fields", missing));
        }
      }
    }

    // ------------------------------------------------------------------ helpers

    Proc processForOutput(String digits) {
      return processes.values().stream().filter(p -> p.outputs.contains(digits)).findFirst()
          .orElse(null);
    }

    void deviation(Proc pr, BigDecimal table, BigDecimal user, String code) {
      if (table == null || user == null || table.signum() == 0) {
        return;
      }
      BigDecimal rel = user.subtract(table).abs().divide(table, MC);
      if (rel.compareTo(new BigDecimal("0.5")) > 0) {
        warn("IS_W_CC_DEVIATION", ctx("process_id", pr.id, "material", code, "table", table,
            "user", user));
      }
    }

    BigDecimal positive(Proc pr, BigDecimal v, String field) {
      if (v == null || v.signum() <= 0) {
        throw new SteelCalculationException("IS_E_QTY", field);
      }
      return v;
    }

    BigDecimal nonNegative(Proc pr, BigDecimal v, String field) {
      if (v == null || v.signum() < 0) {
        throw new SteelCalculationException("IS_E_FACTOR_RANGE", field);
      }
      return v;
    }

    BigDecimal fraction(BigDecimal v, BigDecimal dflt, String field) {
      BigDecimal x = v == null ? dflt : v;
      if (x.signum() <= 0 || x.compareTo(BigDecimal.ONE) > 0) {
        throw new SteelCalculationException("IS_E_FACTOR_RANGE", field);
      }
      return x;
    }

    BigDecimal percent(BigDecimal v) {
      BigDecimal x = v == null ? BigDecimal.ZERO : v;
      if (x.signum() < 0 || x.compareTo(HUNDRED) > 0) {
        throw new SteelCalculationException("IS_E_CC_RANGE", "percent");
      }
      return x;
    }

    void procError(Proc pr, String code, Map<String, Object> c) {
      pr.valid = false;
      error(code, c);
    }

    void error(String code, Map<String, Object> c) {
      errors = true;
      add(code, "ERROR", c);
    }

    void warn(String code, Map<String, Object> c) {
      add(code, "WARNING", c);
    }

    void add(String code, String severity, Map<String, Object> c) {
      Map<String, Object> w = new LinkedHashMap<>();
      w.put("code", code);
      w.put("severity", severity);
      w.put("message_bs", MESSAGES.getOrDefault(code, code));
      w.put("context", c);
      warnings.add(w);
    }

    String latest(String questionCode) {
      String v = null;
      for (CalculationAnswer a : answers) {
        if (a.getQuestion() != null && questionCode.equals(a.getQuestion().getCode())) {
          v = a.getValueText();
        }
      }
      return v;
    }

    List<JsonNode> rows(String questionCode) {
      List<JsonNode> list = new ArrayList<>();
      for (CalculationAnswer a : answers) {
        if (a.getQuestion() == null || !questionCode.equals(a.getQuestion().getCode())) {
          continue;
        }
        String t = a.getValueText();
        if (t == null || t.isBlank()) {
          continue;
        }
        try {
          JsonNode n = mapper.readTree(t);
          if (n.isArray()) {
            n.forEach(list::add);
          } else if (n.isObject()) {
            list.add(n);
          }
        } catch (Exception e) {
          warn("IS_W_ORPHAN_ROW", ctx("question", questionCode, "answer_id", a.getId(),
              "reason", "invalid JSON"));
        }
      }
      return list;
    }

    Map<String, Object> rowSnap(JsonNode n) {
      Map<String, Object> m = mapper.convertValue(n, LinkedHashMap.class);
      return m == null ? new LinkedHashMap<>() : m;
    }

    String json(Object o) {
      try {
        return mapper.writeValueAsString(o);
      } catch (Exception e) {
        return "{}";
      }
    }
  }

  // ====================================================================== helpers

  private static CalculationResultItem item(String outputCode, String passCode, int entryIndex,
      BigDecimal value, String snapshot, String expression) {
    CalculationResultItem i = new CalculationResultItem();
    i.setFormulaCode(outputCode);
    i.setOutputCode(outputCode);
    i.setPassCode(passCode);
    i.setEntryIndex(entryIndex);
    i.setExpression(expression);
    i.setResultValue(value == null ? BigDecimal.ZERO : value);
    i.setInputSnapshot(snapshot);
    return i;
  }

  static Map<String, Object> ctx(Object... kv) {
    Map<String, Object> m = new LinkedHashMap<>();
    for (int i = 0; i + 1 < kv.length; i += 2) {
      m.put(String.valueOf(kv[i]), kv[i + 1]);
    }
    return m;
  }

  static String text(JsonNode n, String key) {
    String t = text(n, key, null);
    return t == null || t.isBlank() ? null : t.trim();
  }

  static String text(JsonNode n, String key, String dflt) {
    if (n == null || !n.hasNonNull(key)) {
      return dflt;
    }
    return n.get(key).asText();
  }

  static BigDecimal dec(JsonNode n, String key) {
    String t = text(n, key);
    if (t == null) {
      return null;
    }
    try {
      return new BigDecimal(t.replace(',', '.'));
    } catch (NumberFormatException e) {
      return null;
    }
  }

  static boolean bool(JsonNode n, String key) {
    if (n == null || !n.hasNonNull(key)) {
      return false;
    }
    JsonNode v = n.get(key);
    return v.isBoolean() ? v.asBoolean() : "true".equalsIgnoreCase(v.asText());
  }

  static Iterable<JsonNode> iter(JsonNode n) {
    List<JsonNode> l = new ArrayList<>();
    if (n != null && n.isArray()) {
      n.forEach(l::add);
    }
    return l;
  }

  /** Declared product row (CBAM_PRODUCT_ENTRY). */
  private static final class Product {
    int index;
    String name;
    String cnRaw;
    BigDecimal quantity;
    String origin;
    String aggregatedCategory;
  }

  /** Resolved default value with the direct/indirect split. */
  private static final class DefaultResolution {
    DefaultValueResult result;
    int markup;
    BigDecimal seeDirect;
    BigDecimal seeIndirect;

    Map<String, Object> snapshot() {
      Map<String, Object> m = new LinkedHashMap<>();
      m.put("table_country", result.country());
      m.put("matched_cn", result.matchedCnCode());
      m.put("direct", result.direct());
      m.put("indirect", result.indirect());
      m.put("total", result.total());
      m.put("markup_pct", markup);
      m.put("year", result.year());
      m.put("value", result.valueForYear());
      m.put("route", result.bmRoute());
      m.put("source", result.source());
      m.put("fallback_used", result.fallbackUsed());
      return m;
    }
  }

  /** Parsed production process and its computed terms. */
  private static final class Proc {
    String id;
    int ordinal;
    String name;
    boolean joint;
    SteelCategory category;
    boolean massBalance;
    boolean valid = true;
    boolean seeDone;
    final Set<SteelCategory> covered = EnumSet.noneOf(SteelCategory.class);
    final Set<String> outputs = new LinkedHashSet<>();
    final Set<String> cnMulti = new HashSet<>();
    BigDecimal al = BigDecimal.ZERO;
    BigDecimal dirEmStar = BigDecimal.ZERO;
    BigDecimal emhImp = BigDecimal.ZERO;
    BigDecimal emhExp = BigDecimal.ZERO;
    BigDecimal wgImp = BigDecimal.ZERO;
    BigDecimal wgExp = BigDecimal.ZERO;
    BigDecimal elProd = BigDecimal.ZERO;
    BigDecimal attrDir = BigDecimal.ZERO;
    BigDecimal attrIndir = BigDecimal.ZERO;
    BigDecimal defaultShare = BigDecimal.ZERO;
    final List<JsonNode> fuels = new ArrayList<>();
    final List<JsonNode> materials = new ArrayList<>();
    final List<JsonNode> massBalanceRows = new ArrayList<>();
    final List<JsonNode> heat = new ArrayList<>();
    final List<JsonNode> wasteGas = new ArrayList<>();
    final List<JsonNode> elProduced = new ArrayList<>();
    final List<JsonNode> electricity = new ArrayList<>();
    final List<JsonNode> precursors = new ArrayList<>();
    final List<JsonNode> params = new ArrayList<>();
    final List<Map<String, Object>> rowSnapshots = new ArrayList<>();
    final List<Map<String, Object>> precursorSnapshot = new ArrayList<>();

    Map<String, Object> snapshot(String unit) {
      Map<String, Object> m = new LinkedHashMap<>();
      m.put("unit", unit);
      m.put("process_id", id);
      m.put("naziv", name);
      m.put("kategorija", category == null ? null : category.name());
      m.put("obuhvacene_kategorije", covered.stream().map(Enum::name).toList());
      m.put("metoda", massBalance ? "MASS_BALANCE" : "STANDARD");
      m.put("al_t", al);
      m.put("rows", rowSnapshots);
      m.put("precursors", precursorSnapshot);
      return m;
    }
  }
}
