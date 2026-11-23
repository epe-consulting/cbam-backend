package com.cbam.backend.aluminium2.service;

import com.cbam.backend.aluminium2.model.Al2Category;
import com.cbam.backend.aluminium2.model.Al2DefaultValue;
import com.cbam.backend.aluminium2.model.Al2Route;
import com.cbam.backend.aluminium2.model.PfcTechnology;
import com.cbam.backend.aluminium2.service.Al2CnService.CnValidation;
import com.cbam.backend.calculation_answer.persistence.entity.CalculationAnswer;
import com.cbam.backend.calculation_result.persistence.entity.CalculationResultItem;
import com.cbam.backend.ironsteel.SteelSector;
import com.cbam.backend.ironsteel.model.FuelStream;
import com.cbam.backend.ironsteel.model.PrecursorContribution;
import com.cbam.backend.ironsteel.model.SeeResult;
import com.cbam.backend.ironsteel.service.SteelCalculationException;
import com.cbam.backend.ironsteel.service.SteelCalculationService;
import com.cbam.backend.ironsteel.service.SteelCountryService;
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
import java.util.function.BiConsumer;
import org.springframework.stereotype.Service;

/**
 * Computes the Aluminium II result of one calculation from its wizard answers
 * (docs/aluminium2-implementation-spec.md §3, row shapes §4.3/§4.4). Equation numbers refer to
 * Implementing Regulation (EU) 2025/2547; default values to 2025/2621 as replaced by 2026/1740.
 * Direct emissions only (CBAM-R Art. 7(1), Annex II p. 50-51): no electricity, no indirect items.
 * The old Aluminium category, iron/steel and cement do not use this class.
 */
@Service
public class Al2ResultCalculator {

  /** Result of an Aluminium II computation. */
  public record Outcome(List<CalculationResultItem> items, List<Map<String, Object>> warnings,
      BigDecimal totalEmissions, Integer reportYear, boolean hasErrors) {
  }

  private static final MathContext MC = new MathContext(20, RoundingMode.HALF_UP);
  private static final BigDecimal HUNDRED = new BigDecimal("100");
  private static final BigDecimal THOUSAND = new BigDecimal("1000");

  static final String Q_PRODUCT = "CBAM_PRODUCT_ENTRY";
  static final String Q_FROM = "CBAM_REPORTING_PERIOD_FROM";
  static final String Q_TO = "CBAM_REPORTING_PERIOD_TO";
  public static final String Q_IMPORT_YEAR = "AL2_IMPORT_YEAR";
  public static final String Q_DATA_SOURCE = "AL2_DATA_SOURCE";
  /** Id of the selected Settings installation (table {@code installation}). */
  public static final String Q_INST_REF = "AL2_INSTALLATION_REF";
  public static final String Q_PROCESS = "AL2_PROCESS_ENTRY";
  public static final String Q_FUEL = "AL2_FUEL_ENTRY";
  public static final String Q_ANODE = "AL2_ANODE_ENTRY";
  public static final String Q_FLUE_GAS = "AL2_FLUE_GAS_ENTRY";
  public static final String Q_PFC = "AL2_PFC_ENTRY";
  public static final String Q_HEAT = "AL2_HEAT_ENTRY";
  public static final String Q_EL_PROD = "AL2_EL_PRODUCED_ENTRY";
  public static final String Q_PRECURSOR = "AL2_PRECURSOR_ENTRY";
  public static final String Q_REPORTING = "AL2_REPORTING_PARAM_ENTRY";

  /** Units of the result items (spec §3.6). */
  static final Map<String, String> UNITS = Map.ofEntries(
      Map.entry("AL2_PROC_EM_COMB", "t CO2"),
      Map.entry("AL2_PROC_EM_ANODE", "t CO2"),
      Map.entry("AL2_PROC_EM_FLUE_GAS", "t CO2"),
      Map.entry("AL2_PROC_PFC_CF4", "t CF4"),
      Map.entry("AL2_PROC_PFC_C2F6", "t C2F6"),
      Map.entry("AL2_PROC_EM_PFC", "t CO2e"),
      Map.entry("AL2_PROC_DIREM_STAR", "t CO2e"),
      Map.entry("AL2_PROC_EMH_IMP", "t CO2"),
      Map.entry("AL2_PROC_EMH_EXP", "t CO2"),
      Map.entry("AL2_PROC_EMEL_PROD", "t CO2"),
      Map.entry("AL2_PROC_ATTR_DIR", "t CO2e"),
      Map.entry("AL2_PROC_AL", "t"),
      Map.entry("AL2_PROC_PREC_EE_DIR", "t CO2e"),
      Map.entry("AL2_PROC_SEE_DIR", "t CO2e/t"),
      Map.entry("AL2_PROC_DEFAULT_SHARE", "%"),
      Map.entry("AL2_PROC_SCRAP_PER_T", "t/t"),
      Map.entry("AL2_RESULT_SEE_DIR", "t CO2e/t"),
      Map.entry("AL2_RESULT_EMBEDDED_DIR", "t CO2e"),
      Map.entry("AL2_RESULT_DEFAULT_SHARE", "%"));

  /** Bosnian messages (warnings_json.message_bs), as steel/cement. */
  static final Map<String, String> MESSAGES = Map.ofEntries(
      Map.entry("AL2_E_PERIOD", "Izvještajni period mora biti unutar jedne kalendarske godine od "
          + "2026. nadalje; godina uvoza mora biti ≥ 2026."),
      Map.entry("AL2_E_CN_FORMAT", "CN kod mora imati tačno 8 cifara."),
      Map.entry("AL2_E_CN_EXCLUDED",
          "CN kod 7602 (otpad i ostaci) i 7615 (predmeti za domaćinstvo) nisu CBAM roba."),
      Map.entry("AL2_E_CN_NOT_CBAM_ALUMINIUM", "CN kod nije CBAM roba sektora aluminij."),
      Map.entry("AL2_E_QTY", "Količina mora biti veća od 0 (odnosno ≥ 0 gdje je dozvoljeno)."),
      Map.entry("AL2_E_PERCENT_RANGE", "Udio (%) izvan dozvoljenog raspona."),
      Map.entry("AL2_E_FACTOR_RANGE",
          "Faktor (OF, CF, η, EF, NCV, SEF, OVC, F) izvan dozvoljenog raspona ili nedostaje."),
      Map.entry("AL2_E_CN_MULTI_PROCESS", "Isti CN kod izlazi iz više procesa."),
      Map.entry("AL2_E_OUTPUT_CATEGORY", "Kategorija izlaza nije dozvoljena za ovaj proces."),
      Map.entry("AL2_E_ROUTE_MISSING", "Proces neobrađenog aluminija (ili zajednički proces) "
          + "zahtijeva rutu; proces aluminijskih proizvoda ne smije imati rutu."),
      Map.entry("AL2_E_JOINT_NOT_ELIGIBLE", "Zajednički proces zahtijeva obje kategorije i "
          + "potvrdu da se neobrađeni aluminij ne prodaje niti prenosi izvan postrojenja."),
      Map.entry("AL2_E_ANODE_ROUTE", "Potrošnja anoda dozvoljena je samo za primarno topljenje."),
      Map.entry("AL2_E_ANODE_NET_NEGATIVE", "Vraćeni ostaci anoda veći su od ulaza anoda."),
      Map.entry("AL2_E_ANODE_EF_MISSING", "Za anode unesite udio ugljika ili emisioni faktor."),
      Map.entry("AL2_E_PFC_ROUTE", "PFC emisije dozvoljene su samo za primarno topljenje."),
      Map.entry("AL2_E_PFC_INCOMPLETE", "Podaci za izabranu PFC metodu su nepotpuni."),
      Map.entry("AL2_E_PFC_FACTOR_MISSING",
          "Nedostaju PFC faktori (tabela nema vrijednosti za ovu tehnologiju/metodu)."),
      Map.entry("AL2_E_PRECURSOR_CATEGORY", "Prekursor nije dozvoljen za kategoriju procesa."),
      Map.entry("AL2_E_PRECURSOR_ROUTE",
          "Prekursor neobrađenog aluminija dozvoljen je samo uz sekundarno pretapanje."),
      Map.entry("AL2_E_PRECURSOR_CYCLE", "Kružna referenca između procesa (prekursori)."),
      Map.entry("AL2_E_PRECURSOR_SOURCE",
          "Izvorni proces prekursora nije pojedinačni proces s tim izlazom."),
      Map.entry("AL2_E_PRECURSOR_ACTUAL_MISSING", "Stvarna vrijednost prekursora nije unesena."),
      Map.entry("AL2_E_DV_NOT_FOUND", "Zadana vrijednost nije pronađena."),
      Map.entry("AL2_E_PROCESS_INVALID", "Rezultat nije izračunat jer proces sadrži grešku."),
      Map.entry("AL2_E_NO_PRODUCTS", "Nema unesenih proizvoda."),
      Map.entry("AL2_W_ATTR_NEGATIVE",
          "Pripisane emisije su negativne i postavljene na 0 (jednačina 55)."),
      Map.entry("AL2_W_BIOMASS_UNVERIFIED", "Udio biomase nije provjeren (kriteriji održivosti)."),
      Map.entry("AL2_W_DV_FALLBACK_OTHER",
          "Korištena je zadana vrijednost tabele 'Other countries and territories'."),
      Map.entry("AL2_W_DV_DVC_CORRECTION",
          "Zadana vrijednost ili ruta preuzeta je iz ispravke Uredbe (EU) 2026/1740."),
      Map.entry("AL2_W_PRECURSOR_UNVERIFIED",
          "Stvarni podaci dobavljača nisu verifikovani – korištena je zadana vrijednost."),
      Map.entry("AL2_W_MI_BELOW_ONE",
          "Masa prekursora manja je od mase proizvoda – provjerite količine."),
      Map.entry("AL2_W_ANODE_MISSING", "Proces primarnog topljenja nema unesenu potrošnju anoda."),
      Map.entry("AL2_W_PFC_MISSING", "Proces primarnog topljenja nema unesene PFC emisije."),
      Map.entry("AL2_W_PFC_NO_COLLECTION_EFF",
          "Efikasnost sakupljanja nije unesena – korišteno je 100 %."),
      Map.entry("AL2_W_PFC_PFPB_MW_CWPB", "Za PFPB MW korištene su vrijednosti za CWPB."),
      Map.entry("AL2_W_PFC_PRAL_GT_AL",
          "Proizvodnja primarnog aluminija veća je od izlaza procesa."),
      Map.entry("AL2_W_FLUE_GAS_A_AND_B", "Proces ima i karbonate (metoda A) i gips (metoda B) – "
          + "potvrdite da se radi o različitim uređajima za prečišćavanje."),
      Map.entry("AL2_W_NO_DIRECT_EMISSIONS", "Proces nema unesenih direktnih emisija."),
      Map.entry("AL2_W_INSTALLATION_MISSING",
          "Nije odabrano postrojenje iz postavki firme; država postrojenja nije poznata."),
      Map.entry("AL2_W_ORIGIN_EU", "Roba porijeklom iz EU – nije predmet CBAM-a."),
      Map.entry("AL2_W_ORIGIN_EXEMPT", "Roba porijeklom iz zemlje izuzete iz CBAM-a (Prilog III)."),
      Map.entry("AL2_W_ORIGIN_MISMATCH",
          "Država porijekla proizvoda razlikuje se od države postrojenja."),
      Map.entry("AL2_W_PRODUCT_NO_PROCESS_DEFAULT_USED",
          "Proizvod nije izlaz nijednog procesa – korištena je zadana vrijednost."),
      Map.entry("AL2_W_ORPHAN_ROW", "Red upućuje na nepostojeći proces i zanemaren je."));

  private final SteelCalculationService calc;
  private final Al2CalculationService al2;
  private final Al2DefaultValueService defaultValues;
  private final SteelCountryService countries;
  private final CbamStandardFactorRepository factors;
  private final ObjectMapper mapper;

  /** Creates the calculator. */
  public Al2ResultCalculator(SteelCalculationService calc, Al2CalculationService al2,
      Al2DefaultValueService defaultValues, SteelCountryService countries,
      CbamStandardFactorRepository factors, ObjectMapper mapper) {
    this.calc = calc;
    this.al2 = al2;
    this.defaultValues = defaultValues;
    this.countries = countries;
    this.factors = factors;
    this.mapper = mapper;
  }

  /**
   * Computes the Aluminium II result; {@code settingsInstallationCountry} is the country of the
   * Settings installation selected on AL2_GENERAL (AL2_INSTALLATION_REF), or null.
   */
  public Outcome compute(List<CalculationAnswer> answers, String settingsInstallationCountry) {
    return new Run(answers, settingsInstallationCountry).execute();
  }

  /** Returns the selected Settings installation id (AL2_INSTALLATION_REF answer), if any. */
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
    private final String settingsInstallationCountry;
    private final List<Map<String, Object>> warnings = new ArrayList<>();
    private final List<CalculationResultItem> items = new ArrayList<>();
    private final Map<String, Proc> processes = new LinkedHashMap<>();
    private final Map<String, SeeResult> seeCache = new HashMap<>();
    private final Set<String> onPath = new LinkedHashSet<>();
    private BigDecimal total = BigDecimal.ZERO;
    private boolean errors;
    private int yearRep;
    private int yearImp;
    private String installationCountry;

    Run(List<CalculationAnswer> answers, String settingsInstallationCountry) {
      this.answers = answers;
      this.settingsInstallationCountry = settingsInstallationCountry;
    }

    Outcome execute() {
      // Reporting period = calendar year (2547 Art. 1(5), p. 6), definitive period from 2026;
      // goods imported in 2026 -> 2026 (2547 Art. 7(1), p. 8). Spec §1.5.
      Optional<Integer> from = SteelSector.parseYearValue(latest(Q_FROM));
      Optional<Integer> to = SteelSector.parseYearValue(latest(Q_TO));
      Optional<Integer> imp = SteelSector.parseYearValue(latest(Q_IMPORT_YEAR));
      boolean periodOk = from.isPresent() && from.get() >= SteelSector.FIRST_DEFINITIVE_YEAR
          && (to.isEmpty() || to.get().equals(from.get()));
      boolean importOk = imp.isPresent() && imp.get() >= SteelSector.FIRST_DEFINITIVE_YEAR;
      boolean actual = "ACTUAL_VALUES".equalsIgnoreCase(latest(Q_DATA_SOURCE));
      Integer reportYear = actual ? from.orElse(null) : imp.orElse(null);
      if (!periodOk || !importOk) {
        error("AL2_E_PERIOD", ctx("from", latest(Q_FROM), "to", latest(Q_TO), "import_year",
            latest(Q_IMPORT_YEAR)));
        return new Outcome(items, warnings, BigDecimal.ZERO, reportYear, true);
      }
      yearRep = from.get();
      yearImp = imp.get();
      List<Product> products = parseProducts();
      if (products.isEmpty()) {
        error("AL2_E_NO_PRODUCTS", ctx());
      }
      if (actual) {
        installationCountry = settingsInstallationCountry == null
            || settingsInstallationCountry.isBlank() ? null : settingsInstallationCountry.trim();
        if (installationCountry == null) {
          warn("AL2_W_INSTALLATION_MISSING", ctx("installation_ref", latest(Q_INST_REF)));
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
        p.cn = text(n, "cn_code");
        p.quantity = dec(n, "quantity");
        p.origin = text(n, "country_of_origin");
        list.add(p);
      }
      return list;
    }

    void productResult(Product p, boolean actual) {
      Map<String, Object> c = ctx("product_index", p.index, "cn", p.cn);
      CnValidation v = Al2CnService.check(p.cn);
      if (!v.ok()) {
        error(v.errorCode(), c);
        return;
      }
      if (p.quantity == null || p.quantity.signum() <= 0) {
        error("AL2_E_QTY", c);
        return;
      }
      Map<String, Object> snap = new LinkedHashMap<>();
      snap.put("unit", "t CO2e/t");
      snap.put("product_name", p.name);
      snap.put("cn_code", Al2CnService.format(v.cnDigits()));
      snap.put("category", v.category().name());
      snap.put("country_of_origin", p.origin);
      snap.put("quantity_t", p.quantity);
      // CBAM-R Annex II: direct emissions only (spec §1.3)
      snap.put("indirect_applicable", false);

      OriginStatus origin = countries.originStatus(p.origin);
      if (origin != OriginStatus.THIRD_COUNTRY) {
        // EU / CBAM-R Annex III pt 1 origin -> 0 (spec §1.6; CBAM-R Annex III, p. 52)
        boolean eu = origin == OriginStatus.EU;
        warn(eu ? "AL2_W_ORIGIN_EU" : "AL2_W_ORIGIN_EXEMPT",
            ctx("product_index", p.index, "country", p.origin));
        snap.put("data_source", eu ? "ZERO_EU" : "ZERO_EXEMPT");
        writeProduct(p, BigDecimal.ZERO, BigDecimal.ZERO, snap, "0 (origin outside CBAM)");
        return;
      }
      if (actual) {
        Proc proc = processForOutput(v.cnDigits());
        if (proc != null) {
          actualProduct(p, v, proc, snap, c);
          return;
        }
        // 2547 Annex II A.1 pt 2, p. 27: default value for goods without actual data (OQ-AL2-18)
        warn("AL2_W_PRODUCT_NO_PROCESS_DEFAULT_USED", c);
      }
      // Default path (spec §3.2): final goods use the year of import (G03 p. 116)
      Al2DefaultValue dv = lookupDefault(p.origin, v.cnDigits(), yearImp, false,
          ctx("product_index", p.index));
      if (dv == null) {
        return;
      }
      snap.put("data_source", "DEFAULT");
      snap.put("default_value", dvSnapshot(dv));
      writeProduct(p, dv.value(), HUNDRED, snap, "DV = " + plain(dv.total()) + " x (1 + "
          + dv.markupPct() + " %)");
    }

    void actualProduct(Product p, CnValidation v, Proc proc, Map<String, Object> snap,
        Map<String, Object> c) {
      if (installationCountry != null && p.origin != null
          && !installationCountry.equalsIgnoreCase(p.origin.trim())) {
        warn("AL2_W_ORIGIN_MISMATCH", ctx("product_index", p.index, "country", p.origin,
            "installation_country", installationCountry));
      }
      if (proc.keyMulti.contains(v.cnDigits())) {
        error("AL2_E_CN_MULTI_PROCESS", c);
        return;
      }
      SeeResult see = proc.valid ? see(proc.id) : null;
      if (see == null) {
        error("AL2_E_PROCESS_INVALID", ctx("product_index", p.index, "process_id", proc.id));
        return;
      }
      // all outputs of one process get the same SEE (2547 Annex III A.2, p. 65; spec §1.8)
      snap.put("data_source", proc.defaultShare.signum() == 0 ? "ACTUAL" : "MIXED");
      snap.put("process_id", proc.id);
      snap.put("process_name", proc.name);
      snap.put("precursors", proc.precursorSnapshot);
      snap.put("reporting_params", proc.reportingSnapshot());
      writeProduct(p, see.specificEmbeddedEmissions(), proc.defaultShare, snap,
          "SEE of process " + proc.id + " (Eq. 59)");
    }

    void writeProduct(Product p, BigDecimal see, BigDecimal share, Map<String, Object> snap,
        String seeExpr) {
      BigDecimal ee = p.quantity.multiply(see, MC);
      productItem("AL2_RESULT_SEE_DIR", p, see, withUnit(snap, "t CO2e/t"), seeExpr);
      productItem("AL2_RESULT_EMBEDDED_DIR", p, ee, withUnit(snap, "t CO2e"),
          plain(p.quantity) + " x " + plain(see));
      productItem("AL2_RESULT_DEFAULT_SHARE", p, share, withUnit(snap, "%"),
          "sum(default M_i x SEE_i) / (AL x SEE) x 100 (2547 Annex IV 1.1 item 15(d))");
      total = total.add(ee, MC);
    }

    String withUnit(Map<String, Object> snap, String unit) {
      Map<String, Object> m = new LinkedHashMap<>(snap);
      m.put("unit", unit);
      return json(m);
    }

    void productItem(String code, Product p, BigDecimal value, String snapshot, String expr) {
      items.add(item(code, "PRODUCT", p.index, value, snapshot, expr));
    }

    // ----------------------------------------------------------------- processes

    void parseProcesses() {
      int ord = 0;
      Map<String, List<String>> keyToProcess = new HashMap<>();
      for (JsonNode n : rows(Q_PROCESS)) {
        Proc pr = new Proc();
        pr.id = text(n, "process_id");
        pr.ordinal = ord++;
        pr.name = text(n, "naziv");
        pr.joint = "JOINT".equalsIgnoreCase(text(n, "tip"));
        if (pr.id == null || processes.containsKey(pr.id)) {
          error("AL2_E_PROCESS_INVALID", ctx("process_id", pr.id, "reason", "duplicate id"));
          continue;
        }
        processes.put(pr.id, pr);
        for (JsonNode r : iter(n.get("rute"))) {
          Optional<Al2Route> route = Al2Route.fromCode(r.asText());
          if (route.isEmpty()) {
            procError(pr, "AL2_E_ROUTE_MISSING", ctx("process_id", pr.id, "route", r.asText()));
          } else {
            pr.routes.add(route.get());
          }
        }
        String cat = text(n, "kategorija");
        if (pr.joint) {
          // JOINT ('bubble'): 2547 Art. 4(9), p. 7; Guidance 05e p. 20 (spec §3.3(12), OQ-AL2-12)
          pr.category = cat == null ? Al2Category.ALUMINIUM_PRODUCTS
              : Al2Category.fromCode(cat).orElse(null);
          if (pr.category != Al2Category.ALUMINIUM_PRODUCTS) {
            procError(pr, "AL2_E_OUTPUT_CATEGORY", ctx("process_id", pr.id, "reason",
                "JOINT kategorija must be ALUMINIUM_PRODUCTS"));
          }
          for (JsonNode c : iter(n.get("obuhvacene_kategorije"))) {
            Al2Category.fromCode(c.asText()).ifPresent(pr.covered::add);
          }
          if (pr.covered.size() < 2 || !bool(n, "potvrda_bez_prodaje")) {
            procError(pr, "AL2_E_JOINT_NOT_ELIGIBLE", ctx("process_id", pr.id));
          }
          if (pr.routes.isEmpty()) {
            procError(pr, "AL2_E_ROUTE_MISSING", ctx("process_id", pr.id));
          }
        } else {
          pr.category = Al2Category.fromCode(cat).orElse(null);
          if (pr.category == null) {
            procError(pr, "AL2_E_OUTPUT_CATEGORY", ctx("process_id", pr.id, "reason",
                "kategorija"));
          } else {
            pr.covered.add(pr.category);
            // routes: 2547 Annex I 3.17.2 (unwrought) vs 3.18 (products, no route), p. 25-26
            boolean unwrought = pr.category == Al2Category.UNWROUGHT_ALUMINIUM;
            if (unwrought == pr.routes.isEmpty()) {
              procError(pr, "AL2_E_ROUTE_MISSING", ctx("process_id", pr.id, "kategorija", cat,
                  "rute", pr.routes.stream().map(Enum::name).toList()));
            }
          }
        }
        parseOutputs(pr, n, keyToProcess);
      }
      for (Map.Entry<String, List<String>> e : keyToProcess.entrySet()) {
        if (e.getValue().size() > 1) {
          // one production process per good (2547 Art. 4(6), p. 7; Annex II A.4, p. 31)
          for (String pid : e.getValue()) {
            processes.get(pid).keyMulti.add(e.getKey());
            processes.get(pid).valid = false;
          }
          error("AL2_E_CN_MULTI_PROCESS", ctx("cn", Al2CnService.format(e.getKey()),
              "processes", e.getValue()));
        }
      }
      assignRows(Q_FUEL, (pr, n) -> pr.fuels.add(n));
      assignRows(Q_ANODE, (pr, n) -> pr.anodes.add(n));
      assignRows(Q_FLUE_GAS, (pr, n) -> pr.flueGas.add(n));
      assignRows(Q_PFC, (pr, n) -> pr.pfc.add(n));
      assignRows(Q_HEAT, (pr, n) -> pr.heat.add(n));
      assignRows(Q_EL_PROD, (pr, n) -> pr.elProduced.add(n));
      assignRows(Q_PRECURSOR, (pr, n) -> pr.precursors.add(n));
      assignRows(Q_REPORTING, (pr, n) -> pr.reporting.add(n));
    }

    /** Activity level (spec §3.3(8); 2547 Annex II F, p. 60-61). */
    void parseOutputs(Proc pr, JsonNode n, Map<String, List<String>> keyToProcess) {
      BigDecimal al = BigDecimal.ZERO;
      for (JsonNode o : iter(n.get("proizvodi"))) {
        String cn = text(o, "cn_code");
        Map<String, Object> c = ctx("process_id", pr.id, "cn", cn);
        CnValidation v = Al2CnService.check(cn);
        if (!v.ok()) {
          procError(pr, v.errorCode(), c);
          continue;
        }
        // output category = process category; JOINT outputs only aluminium products
        // (2547 Annex I Table 1, p. 17-18; Art. 4(9), p. 7)
        boolean allowed = pr.joint ? v.category() == Al2Category.ALUMINIUM_PRODUCTS
            : v.category() == pr.category;
        if (!allowed) {
          procError(pr, "AL2_E_OUTPUT_CATEGORY", c);
        }
        BigDecimal q = dec(o, "kolicina");
        if (q == null || q.signum() <= 0) {
          procError(pr, "AL2_E_QTY", c);
          continue;
        }
        Map<String, Object> os = new LinkedHashMap<>();
        os.put("cn_code", Al2CnService.format(v.cnDigits()));
        os.put("category", v.category().name());
        os.put("kolicina_t", q);
        pr.outputSnapshot.add(os);
        if (pr.outputs.add(v.cnDigits())) {
          keyToProcess.computeIfAbsent(v.cnDigits(), k -> new ArrayList<>()).add(pr.id);
        }
        al = al.add(q, MC);
      }
      pr.al = al;
      if (al.signum() <= 0) {
        procError(pr, "AL2_E_QTY", ctx("process_id", pr.id, "reason", "AL"));
      }
    }

    void assignRows(String question, BiConsumer<Proc, JsonNode> sink) {
      for (JsonNode n : rows(question)) {
        Proc pr = processes.get(text(n, "process_id"));
        if (pr == null) {
          warn("AL2_W_ORPHAN_ROW", ctx("question", question, "row_id", text(n, "row_id"),
              "process_id", text(n, "process_id")));
        } else {
          sink.accept(pr, n);
        }
      }
    }

    void computeAllProcesses() {
      detectCycles();
      for (Proc pr : processes.values()) {
        try {
          attributed(pr);
        } catch (RuntimeException e) {
          procError(pr, mapCode(e), ctx("process_id", pr.id, "detail", e.getMessage()));
        }
      }
      for (Proc pr : processes.values()) {
        if (pr.valid) {
          see(pr.id);
        }
      }
      for (Proc pr : processes.values()) {
        if (pr.valid && pr.seeDone) {
          processItems(pr, seeCache.get(pr.id));
        }
      }
    }

    void processItems(Proc pr, SeeResult s) {
      String pass = pr.id;
      int i = pr.ordinal;
      String snap = json(pr.snapshot("t CO2"));
      items.add(item("AL2_PROC_EM_COMB", pass, i, pr.emComb, snap,
          "sum AD x EF x OF x (1 - BF) (Eq. 5-10)"));
      items.add(item("AL2_PROC_EM_ANODE", pass, i, pr.emAnode, snap,
          "sum (ulaz - ostaci) x EF x CF (Eq. 9, 11)"));
      items.add(item("AL2_PROC_EM_FLUE_GAS", pass, i, pr.emFlue, snap,
          "sum AD x udio x EF x CF (B.9.1.1/B.9.1.2, Eq. 11)"));
      items.add(item("AL2_PROC_PFC_CF4", pass, i, pr.cf4, json(pr.snapshot("t CF4")),
          "sum Eq. 21 / Eq. 24"));
      items.add(item("AL2_PROC_PFC_C2F6", pass, i, pr.c2f6, json(pr.snapshot("t C2F6")),
          "sum Eq. 22 / Eq. 25"));
      String co2e = json(pr.snapshot("t CO2e"));
      items.add(item("AL2_PROC_EM_PFC", pass, i, pr.emPfc, co2e,
          "sum (CF4 x GWP_CF4 + C2F6 x GWP_C2F6) / eta_coll (Eq. 26, 20)"));
      items.add(item("AL2_PROC_DIREM_STAR", pass, i, pr.dirEmStar, co2e,
          plain(pr.emComb) + " + " + plain(pr.emAnode) + " + " + plain(pr.emFlue) + " + "
              + plain(pr.emPfc)));
      items.add(item("AL2_PROC_EMH_IMP", pass, i, pr.emhImp, snap, "Q_imp x EF_heat"));
      items.add(item("AL2_PROC_EMH_EXP", pass, i, pr.emhExp, snap, "Q_exp x EF_heat"));
      items.add(item("AL2_PROC_EMEL_PROD", pass, i, pr.elProd, snap, "MWh x EF (Eq. 38)"));
      items.add(item("AL2_PROC_ATTR_DIR", pass, i, s.attributedDirect(), co2e,
          "max(0, " + plain(pr.dirEmStar) + " + " + plain(pr.emhImp) + " - " + plain(pr.emhExp)
              + " - " + plain(pr.elProd) + ") (Eq. 55)"));
      items.add(item("AL2_PROC_AL", pass, i, pr.al, json(pr.snapshot("t")), "sum kolicina"));
      items.add(item("AL2_PROC_PREC_EE_DIR", pass, i, s.precursorEmbeddedDirect(), co2e,
          "sum M_i x SEE_i (Eq. 60)"));
      items.add(item("AL2_PROC_SEE_DIR", pass, i, s.specificEmbeddedEmissions(),
          json(pr.snapshot("t CO2e/t")), "(" + plain(s.attributedDirect()) + " + "
              + plain(s.precursorEmbeddedDirect()) + ") / " + plain(pr.al) + " (Eq. 59)"));
      items.add(item("AL2_PROC_DEFAULT_SHARE", pass, i, pr.defaultShare,
          json(pr.snapshot("%")), "sum(default M_i x SEE_i) / (AL x SEE) x 100"));
      if (pr.scrapPerT != null) {
        items.add(item("AL2_PROC_SCRAP_PER_T", pass, i, pr.scrapPerT, json(pr.snapshot("t/t")),
            plain(pr.scrapT) + " / " + plain(pr.al) + " (2547 Annex IV pt 2)"));
      }
    }

    /** Processes that reach themselves through INTERNAL_PROCESS precursor rows. */
    void detectCycles() {
      Map<String, Set<String>> edges = new HashMap<>();
      for (Proc pr : processes.values()) {
        for (JsonNode n : pr.precursors) {
          String q = text(n, "izvorni_process_id");
          if ("INTERNAL_PROCESS".equalsIgnoreCase(text(n, "izvor")) && q != null
              && processes.containsKey(q)) {
            edges.computeIfAbsent(pr.id, k -> new HashSet<>()).add(q);
          }
        }
      }
      for (Proc pr : processes.values()) {
        if (reaches(pr.id, pr.id, edges, new HashSet<>())) {
          procError(pr, "AL2_E_PRECURSOR_CYCLE", ctx("process_id", pr.id));
        }
      }
    }

    boolean reaches(String from, String target, Map<String, Set<String>> edges,
        Set<String> seen) {
      for (String next : edges.getOrDefault(from, Set.of())) {
        if (next.equals(target)) {
          return true;
        }
        if (seen.add(next) && reaches(next, target, edges, seen)) {
          return true;
        }
      }
      return false;
    }

    /** Steps (1)-(7) of spec §3.3 for one process. */
    void attributed(Proc pr) {
      if (!pr.valid) {
        return;
      }
      boolean primary = pr.routes.contains(Al2Route.PRIMARY_SMELTING);
      // anodes and PFC only on the primary route (2547 Annex I 3.17.2.1, p. 25; G05e p. 15, 17)
      if (!pr.anodes.isEmpty() && !primary) {
        procError(pr, "AL2_E_ANODE_ROUTE", ctx("process_id", pr.id));
      }
      if (!pr.pfc.isEmpty() && !primary) {
        procError(pr, "AL2_E_PFC_ROUTE", ctx("process_id", pr.id));
      }
      if (!pr.valid) {
        return;
      }
      if (primary && pr.anodes.isEmpty()) {
        warn("AL2_W_ANODE_MISSING", ctx("process_id", pr.id));
      }
      if (primary && pr.pfc.isEmpty()) {
        // PFC are mandatory on the primary route (2547 Annex I 3.17.2.1, p. 25)
        warn("AL2_W_PFC_MISSING", ctx("process_id", pr.id));
      }
      if (pr.fuels.isEmpty() && pr.anodes.isEmpty() && pr.flueGas.isEmpty()
          && pr.pfc.isEmpty()) {
        // e.g. installations that only cut (Guidance 05e p. 19)
        warn("AL2_W_NO_DIRECT_EMISSIONS", ctx("process_id", pr.id));
      }
      for (JsonNode n : pr.fuels) {
        pr.emComb = pr.emComb.add(fuelRow(pr, n), MC);
      }
      for (JsonNode n : pr.anodes) {
        pr.emAnode = pr.emAnode.add(anodeRow(pr, n), MC);
      }
      Set<String> flueTypes = new HashSet<>();
      for (JsonNode n : pr.flueGas) {
        flueTypes.add(Optional.ofNullable(text(n, "vrsta")).orElse("").toUpperCase());
        pr.emFlue = pr.emFlue.add(flueGasRow(pr, n), MC);
      }
      if (flueTypes.contains("CARBONATE_A") && flueTypes.contains("GYPSUM_B")) {
        // OPEN QUESTION OQ-AL2-21: no source rule, warning only (spec §3.3(3))
        warn("AL2_W_FLUE_GAS_A_AND_B", ctx("process_id", pr.id));
      }
      BigDecimal prAlSum = BigDecimal.ZERO;
      for (JsonNode n : pr.pfc) {
        BigDecimal[] r = pfcRow(pr, n);
        pr.cf4 = pr.cf4.add(r[0], MC);
        pr.c2f6 = pr.c2f6.add(r[1], MC);
        pr.emPfc = pr.emPfc.add(r[2], MC);
        prAlSum = prAlSum.add(r[3], MC);
      }
      if (prAlSum.compareTo(pr.al) > 0) {
        warn("AL2_W_PFC_PRAL_GT_AL", ctx("process_id", pr.id, "pr_al", prAlSum, "al", pr.al));
      }
      // (5) DirEm* = sum (1) + (2) + (3) + (4) (2547 Annex III A.3, p. 70; G05e p. 19)
      pr.dirEmStar = pr.emComb.add(pr.emAnode, MC).add(pr.emFlue, MC).add(pr.emPfc, MC);
      for (JsonNode n : pr.heat) {
        BigDecimal em = heatRow(pr, n);
        if ("EXPORT".equalsIgnoreCase(text(n, "smjer"))) {
          pr.emhExp = pr.emhExp.add(em, MC);
        } else {
          pr.emhImp = pr.emhImp.add(em, MC);
        }
      }
      for (JsonNode n : pr.elProduced) {
        pr.elProd = pr.elProd.add(al2.electricityProducedEmissions(dec(n, "mwh"), dec(n, "ef")),
            MC);
      }
      // (7) Equation 55 without waste-gas terms (2547 Annex III A.3, p. 70; spec §1.9 item 5)
      BigDecimal raw = pr.dirEmStar.add(pr.emhImp).subtract(pr.emhExp).subtract(pr.elProd);
      if (raw.signum() < 0) {
        warn("AL2_W_ATTR_NEGATIVE", ctx("process_id", pr.id, "value", raw));
      }
      pr.attrDir = calc.attributedDirectEmissions(pr.dirEmStar, pr.emhImp, pr.emhExp, null, null,
          pr.elProd);
      reportingParams(pr);
    }

    /** (1) Combustion, Equations 5/6/7/10 (2547 Annex II B.3.1.1, p. 34-35). */
    BigDecimal fuelRow(Proc pr, JsonNode n) {
      String fuel = text(n, "gorivo");
      String unit = Optional.ofNullable(text(n, "jedinica")).orElse("t");
      BigDecimal qty = Al2CalculationService.positive(dec(n, "kolicina"), "kolicina");
      Optional<CbamStandardFactor> sf = fuel == null ? Optional.empty()
          : factors.findFirstByCategoryAndWizardCode("FUEL", fuel);
      BigDecimal ncv = dec(n, "ncv");
      BigDecimal ef = dec(n, "ef");
      Map<String, Object> rs = rowSnap(n, Q_FUEL);
      // Spec v1.1 §3.3(1): a prefilled value equal to the Table G value records the Table G source
      final BigDecimal efIn = ef;
      final BigDecimal ncvIn = ncv;
      boolean efFromTable = efIn == null
          || sf.map(f -> f.getEmissionFactor() != null
              && efIn.compareTo(f.getEmissionFactor()) == 0).orElse(false);
      boolean ncvFromTable = ncvIn == null
          || sf.map(f -> f.getNcv() != null && ncvIn.compareTo(f.getNcv()) == 0).orElse(false);
      rs.put("factor_source", sf.isPresent() && efFromTable && ncvFromTable
          ? sf.get().getSource() : "USER");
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
          throw new Al2CalculationException("AL2_E_FACTOR_RANGE", "ncv");
        }
        // NCV in GJ/t (= TJ/Gg, Annex II G Table 1 header p. 61) or GJ/1000 Nm3 -> TJ
        tj = qty.multiply(ncv, MC).divide(THOUSAND, MC);
      }
      if (ef == null || ef.signum() < 0) {
        throw new Al2CalculationException("AL2_E_FACTOR_RANGE", "ef");
      }
      BigDecimal of = fraction(dec(n, "of"), Al2Constants.OF_DEFAULT, "of");
      BigDecimal bf = dec(n, "bf_posto") == null ? BigDecimal.ZERO
          : Al2CalculationService.percent(dec(n, "bf_posto"), "bf_posto");
      if (bf.signum() > 0) {
        // biomass criteria of 2547 Annex II B.3.3 are not checked (spec §1.9 item 8)
        warn("AL2_W_BIOMASS_UNVERIFIED", ctx("process_id", pr.id, "row_id", text(n, "row_id")));
      }
      BigDecimal em = calc.combustionEmissions(new FuelStream(tj, BigDecimal.ONE, ef, of,
          bf.divide(HUNDRED, MC)));
      rs.put("ad_tj", tj);
      rs.put("ef_used", ef);
      rs.put("em_t_co2", em);
      pr.rowSnapshots.add(rs);
      return em;
    }

    /** (2) Electrode / anode consumption, Method A (2547 Annex II B.3.1.2 Eq. 11; Eq. 9). */
    BigDecimal anodeRow(Proc pr, JsonNode n) {
      Map<String, Object> rs = rowSnap(n, Q_ANODE);
      BigDecimal net = al2.netAnodeConsumption(dec(n, "ulaz_t"), dec(n, "ostaci_t"));
      BigDecimal ef = dec(n, "ef");
      BigDecimal cc = dec(n, "cc_posto");
      if (ef != null) {
        rs.put("factor_source", "USER (ef)");
      } else if (cc != null) {
        // OPEN QUESTION OQ-AL2-5: no standard factor for anodes in Annex II G
        ef = al2.efFromCarbonContent(cc);
        rs.put("factor_source", "cc_posto x 3.664 (2025/2547 Annex II B.3.1.1 Eq. 9, p. 35)");
      } else {
        throw new Al2CalculationException("AL2_E_ANODE_EF_MISSING", "cc_posto or ef");
      }
      BigDecimal cf = fraction(dec(n, "cf"), Al2Constants.CF_DEFAULT, "cf");
      BigDecimal em = al2.anodeEmissions(net, ef, cf);
      rs.put("ad_t", net);
      rs.put("ef_used", ef);
      rs.put("em_t_co2", em);
      pr.rowSnapshots.add(rs);
      return em;
    }

    /** (3) Flue gas treatment and other process materials (2547 Annex II B.9.1, p. 49). */
    BigDecimal flueGasRow(Proc pr, JsonNode n) {
      String vrsta = Optional.ofNullable(text(n, "vrsta")).orElse("").toUpperCase();
      Map<String, Object> rs = rowSnap(n, Q_FLUE_GAS);
      BigDecimal qty = Al2CalculationService.positive(dec(n, "kolicina"), "kolicina");
      BigDecimal em;
      switch (vrsta) {
        case "CARBONATE_A" -> {
          // Method A, carbonate consumed; EF of Table 3 (2547 Annex II G, p. 63)
          String mat = text(n, "materijal");
          Optional<CbamStandardFactor> sf = mat == null ? Optional.empty()
              : factors.findFirstByCategoryAndWizardCode("CARBONATE", mat);
          BigDecimal ef = dec(n, "ef");
          if (ef == null) {
            ef = sf.map(CbamStandardFactor::getEmissionFactor).orElseThrow(
                () -> new Al2CalculationException("AL2_E_FACTOR_RANGE", "ef / materijal"));
            rs.put("factor_source", sf.get().getSource());
          } else {
            // Spec v1.1 §3.3(1): prefilled Table 3 value unchanged -> record the table source
            final BigDecimal entered = ef;
            rs.put("factor_source", sf.filter(f -> f.getEmissionFactor() != null
                    && entered.compareTo(f.getEmissionFactor()) == 0)
                .map(CbamStandardFactor::getSource).orElse("USER"));
          }
          BigDecimal cf = fraction(dec(n, "cf"), Al2Constants.CF_DEFAULT, "cf");
          em = al2.carbonateEmissions(qty, dec(n, "udio_posto"), ef, cf);
          rs.put("ef_used", ef);
        }
        case "GYPSUM_B" -> {
          em = al2.gypsumEmissions(qty);
          rs.put("ef_used", Al2Constants.EF_GYPSUM_B);
          rs.put("factor_source", "2025/2547 Annex II B.9.1.1, p. 49");
        }
        case "UREA_DENOX" -> {
          em = al2.ureaEmissions(qty);
          rs.put("ef_used", Al2Constants.EF_UREA_DENOX);
          rs.put("factor_source", "2025/2547 Annex II B.9.1.2, p. 49");
        }
        default -> throw new Al2CalculationException("AL2_E_FACTOR_RANGE", "vrsta " + vrsta);
      }
      rs.put("em_t_co2", em);
      pr.rowSnapshots.add(rs);
      return em;
    }

    /**
     * (4) PFC of one cell technology (2547 Annex II B.7, p. 45-48). Returns {CF4 t, C2F6 t,
     * PFC t CO2e, PrAl t}.
     */
    BigDecimal[] pfcRow(Proc pr, JsonNode n) {
      Map<String, Object> rs = rowSnap(n, Q_PFC);
      String metoda = Optional.ofNullable(text(n, "metoda")).orElse("").toUpperCase();
      PfcTechnology tech = PfcTechnology.fromCode(text(n, "tehnologija")).orElseThrow(
          () -> new Al2CalculationException("AL2_E_PFC_INCOMPLETE", "tehnologija"));
      BigDecimal prAl = Al2CalculationService.positive(dec(n, "proizvodnja_primarnog_t"),
          "proizvodnja_primarnog_t");
      boolean installation = "INSTALLATION_SPECIFIC".equalsIgnoreCase(text(n, "izvor_faktora"));
      BigDecimal cf4;
      BigDecimal f;
      if ("SLOPE".equals(metoda)) {
        // Method A, Equations 21-23 (B.7.1, p. 46)
        BigDecimal aem = dec(n, "aem");
        if (aem == null) {
          BigDecimal freq = dec(n, "frekvencija");
          BigDecimal dur = dec(n, "trajanje");
          if (freq == null || dur == null) {
            throw new Al2CalculationException("AL2_E_PFC_INCOMPLETE", "frekvencija/trajanje");
          }
          aem = al2.anodeEffectMinutes(freq, dur);
        }
        BigDecimal sef;
        if (installation) {
          sef = dec(n, "sef_cf4");
          f = dec(n, "f_c2f6");
          if (sef == null || f == null) {
            throw new Al2CalculationException("AL2_E_PFC_FACTOR_MISSING", "sef_cf4 / f_c2f6");
          }
          rs.put("factor_source", "INSTALLATION_SPECIFIC");
        } else {
          PfcTechnology t = tech;
          if (tech == PfcTechnology.PFPB_MW) {
            // Table 2 footnote (1), p. 47: CWPB values (OPEN QUESTION OQ-AL2-13)
            warn("AL2_W_PFC_PFPB_MW_CWPB", ctx("process_id", pr.id, "row_id",
                text(n, "row_id")));
            t = PfcTechnology.CWPB;
          }
          sef = t.slopeSefCf4();
          f = t.slopeFC2f6();
          rs.put("factor_source", "2025/2547 Annex II B.7.1 Table 2, p. 46-47 (" + t.name() + ")");
        }
        cf4 = al2.cf4Slope(aem, sef, prAl);
        rs.put("aem", aem);
        rs.put("sef_cf4_used", sef);
      } else if ("OVERVOLTAGE".equals(metoda)) {
        // Method B, Equations 24-25 (B.7.2, p. 47)
        BigDecimal aeo = dec(n, "aeo_mv");
        BigDecimal ce = dec(n, "ce_posto");
        if (aeo == null || aeo.signum() <= 0 || ce == null) {
          throw new Al2CalculationException("AL2_E_PFC_INCOMPLETE", "aeo_mv / ce_posto");
        }
        BigDecimal ovc;
        if (installation) {
          ovc = dec(n, "ovc");
          f = dec(n, "f_c2f6");
          if (ovc == null || f == null) {
            throw new Al2CalculationException("AL2_E_PFC_FACTOR_MISSING", "ovc / f_c2f6");
          }
          rs.put("factor_source", "INSTALLATION_SPECIFIC");
        } else {
          // Table 3 lists only CWPB and SWPB (OPEN QUESTION OQ-AL2-14)
          ovc = tech.overvoltageOvc();
          f = tech.overvoltageFC2f6();
          if (ovc == null || f == null) {
            throw new Al2CalculationException("AL2_E_PFC_FACTOR_MISSING",
                "no Table 3 factor for " + tech.name());
          }
          rs.put("factor_source", "2025/2547 Annex II B.7.2 Table 3, p. 47 (" + tech.name() + ")");
        }
        cf4 = al2.cf4Overvoltage(ovc, aeo, ce, prAl);
        rs.put("ovc_used", ovc);
      } else {
        throw new Al2CalculationException("AL2_E_PFC_INCOMPLETE", "metoda");
      }
      BigDecimal c2f6 = al2.c2f6(cf4, f);
      BigDecimal gwpCf4 = gwp(Al2Constants.GWP_CF4_WIZARD_CODE);
      BigDecimal gwpC2f6 = gwp(Al2Constants.GWP_C2F6_WIZARD_CODE);
      BigDecimal duct = al2.pfcCo2e(cf4, c2f6, gwpCf4, gwpC2f6);
      BigDecimal eta = dec(n, "efikasnost_sakupljanja_posto");
      if (eta == null) {
        // OPEN QUESTION OQ-AL2-3: blank -> 100 %, no gross-up
        warn("AL2_W_PFC_NO_COLLECTION_EFF", ctx("process_id", pr.id, "row_id",
            text(n, "row_id")));
      }
      BigDecimal totalPfc = al2.pfcTotal(duct, eta);
      rs.put("f_c2f6_used", f);
      rs.put("cf4_t", cf4);
      rs.put("c2f6_t", c2f6);
      rs.put("gwp_cf4", gwpCf4);
      rs.put("gwp_c2f6", gwpC2f6);
      rs.put("gwp_source", "2025/2547 Annex II G Table 6, p. 64 (cbam_standard_factor)");
      rs.put("pfc_duct_t_co2e", duct);
      rs.put("pfc_total_t_co2e", totalPfc);
      pr.rowSnapshots.add(rs);
      return new BigDecimal[] {cf4, c2f6, totalPfc, prAl};
    }

    BigDecimal gwp(String gas) {
      return factors.findFirstByCategoryAndWizardCode("GWP", gas)
          .map(CbamStandardFactor::getEmissionFactor)
          .orElseThrow(() -> new Al2CalculationException("AL2_E_FACTOR_RANGE", "GWP " + gas));
    }

    /** (6) Measurable heat, EF methods as steel/cement (2547 Annex III A.2.2, p. 66-69). */
    BigDecimal heatRow(Proc pr, JsonNode n) {
      BigDecimal q = Al2CalculationService.nonNegative(dec(n, "kolicina_tj"), "kolicina_tj");
      String method = Optional.ofNullable(text(n, "metoda_ef")).orElse("STANDARD_90")
          .toUpperCase();
      if ("SUPPLIER_VERIFIED".equals(method) && !bool(n, "dokazi")) {
        method = "STANDARD_90";
      }
      BigDecimal ef;
      switch (method) {
        case "SUPPLIER_VERIFIED" -> ef = Al2CalculationService.nonNegative(dec(n, "ef_toplote"),
            "ef_toplote");
        case "FUEL_MIX" -> ef = calc.heatEfFromFuelMix(
            Al2CalculationService.nonNegative(dec(n, "ef_mix"), "ef_mix"), dec(n, "eta"));
        case "CHP" -> {
          JsonNode c = n.path("chp");
          ef = calc.heatEfFromChp(dec(c, "em_chp"), dec(c, "q_net_tj"), dec(c, "e_el_tj"),
              dec(c, "e_in_tj"), dec(c, "eta_ref_heat"), dec(c, "eta_ref_el"));
        }
        // heat recovered from electricity-driven processes is not accounted (2547 p. 71)
        case "ZERO" -> ef = BigDecimal.ZERO;
        default -> {
          // standard EF of the most common fuel / 0,90 (2547 Annex III A.2.2 p. 69, A.3 p. 71)
          String fuel = text(n, "gorivo_standard");
          BigDecimal fuelEf = fuel == null ? null
              : factors.findFirstByCategoryAndWizardCode("FUEL", fuel)
                  .map(CbamStandardFactor::getEmissionFactor).orElse(null);
          if (fuelEf == null) {
            throw new Al2CalculationException("AL2_E_FACTOR_RANGE", "gorivo_standard");
          }
          ef = calc.heatEfStandard(fuelEf);
        }
      }
      Map<String, Object> rs = rowSnap(n, Q_HEAT);
      BigDecimal em = calc.heatImportEmissions(q, ef);
      rs.put("ef_heat_used", ef);
      rs.put("em_t_co2", em);
      pr.rowSnapshots.add(rs);
      return em;
    }

    /** Reporting parameters (2547 Annex IV pt 2, p. 85; spec §3.5). Do not change SEE. */
    void reportingParams(Proc pr) {
      if (pr.reporting.isEmpty()) {
        return;
      }
      JsonNode n = pr.reporting.get(pr.reporting.size() - 1);
      BigDecimal scrap = dec(n, "otpad_t");
      if (scrap != null) {
        pr.scrapT = Al2CalculationService.nonNegative(scrap, "otpad_t");
        // OPEN QUESTION OQ-AL2-19: scrap consumed / AL of the process
        pr.scrapPerT = al2.scrapPerTonne(pr.scrapT, pr.al);
      }
      BigDecimal pre = dec(n, "pre_consumer_otpad_posto");
      if (pre != null) {
        pr.preConsumerPct = Al2CalculationService.percent(pre, "pre_consumer_otpad_posto");
      }
      BigDecimal other = dec(n, "ostali_elementi_posto");
      if (other != null) {
        pr.otherElementsPct = Al2CalculationService.percent(other, "ostali_elementi_posto");
      }
    }

    // ---------------------------------------------------------------- SEE / precursors

    /** SEE of a process (spec §3.3(9)-(11)), recursive. */
    SeeResult see(String pid) {
      Proc pr = processes.get(pid);
      if (pr == null || !pr.valid) {
        return null;
      }
      if (pr.seeDone) {
        return seeCache.get(pid);
      }
      if (!onPath.add(pid)) {
        procError(pr, "AL2_E_PRECURSOR_CYCLE", ctx("process_id", pid, "path",
            new ArrayList<>(onPath)));
        return null;
      }
      try {
        List<PrecursorContribution> list = new ArrayList<>();
        BigDecimal defaultEe = BigDecimal.ZERO;
        BigDecimal miSum = BigDecimal.ZERO;
        for (JsonNode n : pr.precursors) {
          Map<String, Object> ps = new LinkedHashMap<>();
          PrecursorContribution c = precursor(pr, n, ps);
          if (c == null) {
            pr.valid = false;
            return null;
          }
          // m_i = M_i / AL (Equation 61, 2547 Annex III B, p. 72; display only)
          BigDecimal mi = calc.specificMassConsumption(c.mass(), pr.al);
          ps.put("m_i", mi);
          ps.put("see_dir", c.seeDirect());
          pr.precursorSnapshot.add(ps);
          if (Boolean.TRUE.equals(ps.get("is_default"))) {
            defaultEe = defaultEe.add(c.mass().multiply(c.seeDirect(), MC), MC);
          }
          miSum = miSum.add(mi, MC);
          list.add(c);
        }
        if (!pr.joint && pr.category == Al2Category.ALUMINIUM_PRODUCTS && !list.isEmpty()
            && miSum.compareTo(BigDecimal.ONE) < 0) {
          // app plausibility heuristic, not regulatory (spec §3.3(9))
          warn("AL2_W_MI_BELOW_ONE", ctx("process_id", pid, "m_i", miSum));
        }
        // Equations 59-60 (2547 Annex III B, p. 71-72); indirect not applicable
        SeeResult s = calc.combine(pr.attrDir, BigDecimal.ZERO, pr.al, list);
        pr.defaultShare = al2.defaultShare(defaultEe, pr.al, s.specificEmbeddedEmissions());
        seeCache.put(pid, s);
        pr.seeDone = true;
        return s;
      } catch (RuntimeException e) {
        procError(pr, mapCode(e), ctx("process_id", pid, "detail", e.getMessage()));
        return null;
      } finally {
        onPath.remove(pid);
      }
    }

    /** One precursor row (spec §3.3(9)); null after an error. */
    PrecursorContribution precursor(Proc pr, JsonNode n, Map<String, Object> ps) {
      String cn = text(n, "cn_code");
      BigDecimal mass = dec(n, "kolicina");
      ps.put("row_id", text(n, "row_id"));
      ps.put("cn_code", cn);
      ps.put("mass_t", mass);
      ps.put("ruta_prekursora", text(n, "ruta_prekursora"));
      Map<String, Object> c = ctx("process_id", pr.id, "cn", cn, "row_id", text(n, "row_id"));
      CnValidation v = Al2CnService.check(cn);
      if (!v.ok()) {
        procError(pr, v.errorCode(), c);
        return null;
      }
      ps.put("cn_code", Al2CnService.format(v.cnDigits()));
      ps.put("category", v.category().name());
      // allowed precursors: Guidance 05e Table 2-2, p. 11; 2547 Annex I 3.17.2.2, p. 26
      if (!pr.joint && pr.category == Al2Category.UNWROUGHT_ALUMINIUM) {
        if (v.category() != Al2Category.UNWROUGHT_ALUMINIUM) {
          procError(pr, "AL2_E_PRECURSOR_CATEGORY", c);
          return null;
        }
        if (!pr.routes.contains(Al2Route.SECONDARY_MELTING)) {
          // OPEN QUESTION OQ-AL2-20
          procError(pr, "AL2_E_PRECURSOR_ROUTE", c);
          return null;
        }
      }
      if (mass == null || mass.signum() <= 0) {
        procError(pr, "AL2_E_QTY", c);
        return null;
      }
      String izvor = Optional.ofNullable(text(n, "izvor")).orElse("").toUpperCase();
      if ("INTERNAL_PROCESS".equals(izvor)) {
        String q = text(n, "izvorni_process_id");
        Proc src = q == null ? null : processes.get(q);
        if (src != null && onPath.contains(q)) {
          procError(pr, "AL2_E_PRECURSOR_CYCLE", ctx("process_id", pr.id, "precursor_process",
              q));
          return null;
        }
        boolean srcOk = src != null && !src.joint && src.outputs.contains(v.cnDigits());
        if (!srcOk) {
          procError(pr, "AL2_E_PRECURSOR_SOURCE", ctx("process_id", pr.id, "precursor_process",
              q, "cn", Al2CnService.format(v.cnDigits())));
          return null;
        }
        SeeResult s = see(q);
        if (s == null) {
          if (pr.valid) {
            procError(pr, "AL2_E_PROCESS_INVALID", ctx("process_id", pr.id,
                "precursor_process", q));
          }
          return null;
        }
        ps.put("source", "INTERNAL");
        ps.put("process_id", q);
        return new PrecursorContribution(mass, s.specificEmbeddedEmissions(), BigDecimal.ZERO);
      }
      if (!"PURCHASED".equals(izvor)) {
        procError(pr, "AL2_E_PRECURSOR_SOURCE", ctx("process_id", pr.id, "izvor", izvor));
        return null;
      }
      boolean unknown = bool(n, "drzava_nepoznata");
      String country = text(n, "drzava");
      if (!unknown && countries.isZeroRatedOrigin(country)) {
        // EU / CBAM-R Annex III pt 1 origin -> SEE 0 (CBAM-R Annex IV pt 3, p. 54)
        ps.put("source", "ZERO_EU_EXEMPT");
        ps.put("country", country);
        return new PrecursorContribution(mass, BigDecimal.ZERO, BigDecimal.ZERO);
      }
      boolean actual = "ACTUAL".equalsIgnoreCase(text(n, "podaci"));
      if (actual && bool(n, "verifikovano")) {
        // actual data only with a verification report (2547 Annex II A.1 pt 4-5, p. 27-28)
        BigDecimal sd = dec(n, "see_direktne");
        if (sd == null || sd.signum() < 0) {
          procError(pr, "AL2_E_PRECURSOR_ACTUAL_MISSING", c);
          return null;
        }
        ps.put("source", "VERIFIED_SUPPLIER");
        ps.put("country", country);
        return new PrecursorContribution(mass, sd, BigDecimal.ZERO);
      }
      if (actual) {
        warn("AL2_W_PRECURSOR_UNVERIFIED", c);
      }
      // year of production of the complex good, never before 2026 (2547 Art. 13, p. 10;
      // G03 p. 111-112, p. 116)
      int prodYear = SteelSector.parseYearValue(text(n, "godina_proizvodnje")).orElse(yearRep);
      int year = Math.max(SteelSector.FIRST_DEFINITIVE_YEAR, prodYear);
      Al2DefaultValue dv = lookupDefault(country, v.cnDigits(), year, unknown, c);
      if (dv == null) {
        pr.valid = false;
        return null;
      }
      ps.put("source", unknown ? "DEFAULT_ANNEX_IV" : "DEFAULT_ANNEX_I");
      ps.put("country", unknown ? null : country);
      ps.put("default_value", dvSnapshot(dv));
      ps.put("is_default", true);
      return new PrecursorContribution(mass, dv.value(), BigDecimal.ZERO);
    }

    // --------------------------------------------------------------- default values

    Al2DefaultValue lookupDefault(String country, String digits, int year, boolean annexFour,
        Map<String, Object> context) {
      try {
        Al2DefaultValue dv = defaultValues.lookup(country, digits, year, annexFour);
        for (String w : dv.warningCodes()) {
          Map<String, Object> c = new LinkedHashMap<>(context);
          c.put("country", country);
          c.put("code", Al2CnService.format(digits));
          c.put("table_country", dv.tableCountry());
          warn(w, c);
        }
        return dv;
      } catch (Al2CalculationException e) {
        Map<String, Object> c = new LinkedHashMap<>(context);
        c.put("country", country);
        c.put("year", year);
        c.put("annex", annexFour ? "IV" : "I");
        error(e.getCode(), c);
        return null;
      }
    }

    Map<String, Object> dvSnapshot(Al2DefaultValue dv) {
      Map<String, Object> m = new LinkedHashMap<>();
      m.put("annex", dv.annex());
      m.put("table_country", dv.tableCountry());
      m.put("matched_code", dv.matchedCode());
      m.put("total", dv.total());
      m.put("markup_pct", dv.markupPct());
      m.put("year", dv.year());
      m.put("value", dv.value());
      m.put("route", dv.route());
      m.put("source", dv.source());
      m.put("fallback", dv.fallbackUsed());
      m.put("dvc_correction", dv.dvcCorrection());
      return m;
    }

    // ------------------------------------------------------------------ helpers

    Proc processForOutput(String digits) {
      return processes.values().stream().filter(p -> p.outputs.contains(digits)).findFirst()
          .orElse(null);
    }

    BigDecimal fraction(BigDecimal v, BigDecimal dflt, String field) {
      BigDecimal x = v == null ? dflt : v;
      if (x.signum() <= 0 || x.compareTo(BigDecimal.ONE) > 0) {
        throw new Al2CalculationException("AL2_E_FACTOR_RANGE", field + " must be in (0, 1]");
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
          warn("AL2_W_ORPHAN_ROW", ctx("question", questionCode, "answer_id", a.getId(),
              "reason", "invalid JSON"));
        }
      }
      return list;
    }

    @SuppressWarnings("unchecked")
    Map<String, Object> rowSnap(JsonNode n, String question) {
      Map<String, Object> m = mapper.convertValue(n, LinkedHashMap.class);
      Map<String, Object> out = m == null ? new LinkedHashMap<>() : m;
      out.put("question", question);
      return out;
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

  /** Maps exceptions of the shared steel formulas to AL2_ codes. */
  static String mapCode(RuntimeException e) {
    if (e instanceof Al2CalculationException ae) {
      return ae.getCode();
    }
    if (e instanceof SteelCalculationException se) {
      String code = se.getCode();
      return code.startsWith("IS_E_") ? "AL2_E_" + code.substring(5) : code;
    }
    return "AL2_E_FACTOR_RANGE";
  }

  private static String plain(BigDecimal v) {
    return v == null ? "0" : v.stripTrailingZeros().toPlainString();
  }

  private static CalculationResultItem item(String outputCode, String passCode, int entryIndex,
      BigDecimal value, String snapshot, String expression) {
    CalculationResultItem i = new CalculationResultItem();
    i.setFormulaCode(outputCode);
    i.setOutputCode(outputCode);
    i.setPassCode(passCode);
    i.setEntryIndex(entryIndex);
    i.setExpression(expression);
    i.setUnit(UNITS.get(outputCode));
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
    if (n == null || !n.hasNonNull(key)) {
      return null;
    }
    String t = n.get(key).asText();
    return t == null || t.isBlank() ? null : t.trim();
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
    String cn;
    BigDecimal quantity;
    String origin;
  }

  /** Parsed production process and its computed terms. */
  private static final class Proc {
    String id;
    int ordinal;
    String name;
    boolean joint;
    Al2Category category;
    boolean valid = true;
    boolean seeDone;
    final Set<Al2Route> routes = EnumSet.noneOf(Al2Route.class);
    final Set<Al2Category> covered = EnumSet.noneOf(Al2Category.class);
    final Set<String> outputs = new LinkedHashSet<>();
    final Set<String> keyMulti = new HashSet<>();
    BigDecimal al = BigDecimal.ZERO;
    BigDecimal emComb = BigDecimal.ZERO;
    BigDecimal emAnode = BigDecimal.ZERO;
    BigDecimal emFlue = BigDecimal.ZERO;
    BigDecimal cf4 = BigDecimal.ZERO;
    BigDecimal c2f6 = BigDecimal.ZERO;
    BigDecimal emPfc = BigDecimal.ZERO;
    BigDecimal dirEmStar = BigDecimal.ZERO;
    BigDecimal emhImp = BigDecimal.ZERO;
    BigDecimal emhExp = BigDecimal.ZERO;
    BigDecimal elProd = BigDecimal.ZERO;
    BigDecimal attrDir = BigDecimal.ZERO;
    BigDecimal defaultShare = BigDecimal.ZERO;
    BigDecimal scrapT;
    BigDecimal scrapPerT;
    BigDecimal preConsumerPct;
    BigDecimal otherElementsPct;
    final List<JsonNode> fuels = new ArrayList<>();
    final List<JsonNode> anodes = new ArrayList<>();
    final List<JsonNode> flueGas = new ArrayList<>();
    final List<JsonNode> pfc = new ArrayList<>();
    final List<JsonNode> heat = new ArrayList<>();
    final List<JsonNode> elProduced = new ArrayList<>();
    final List<JsonNode> precursors = new ArrayList<>();
    final List<JsonNode> reporting = new ArrayList<>();
    final List<Map<String, Object>> outputSnapshot = new ArrayList<>();
    final List<Map<String, Object>> rowSnapshots = new ArrayList<>();
    final List<Map<String, Object>> precursorSnapshot = new ArrayList<>();

    Map<String, Object> reportingSnapshot() {
      Map<String, Object> m = new LinkedHashMap<>();
      m.put("scrap_t_per_t", scrapPerT);
      m.put("pre_consumer_pct", preConsumerPct);
      m.put("other_elements_pct", otherElementsPct);
      // reported "If the total content of elements other than aluminium exceeds 1 %"
      // (2547 Annex IV pt 2, p. 85)
      m.put("other_elements_reported", otherElementsPct != null
          && otherElementsPct.compareTo(BigDecimal.ONE) > 0);
      return m;
    }

    Map<String, Object> snapshot(String unit) {
      Map<String, Object> m = new LinkedHashMap<>();
      m.put("unit", unit);
      m.put("process_id", id);
      m.put("naziv", name);
      m.put("tip", joint ? "JOINT" : "SINGLE");
      m.put("kategorija", category == null ? null : category.name());
      m.put("rute", routes.stream().map(Enum::name).toList());
      m.put("obuhvacene_kategorije", covered.stream().map(Enum::name).toList());
      m.put("al_t", al);
      m.put("outputs", outputSnapshot);
      m.put("rows", rowSnapshots);
      m.put("precursors", precursorSnapshot);
      m.put("reporting_params", reportingSnapshot());
      return m;
    }
  }
}
