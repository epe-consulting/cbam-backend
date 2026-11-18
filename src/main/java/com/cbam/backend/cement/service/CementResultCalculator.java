package com.cbam.backend.cement.service;

import com.cbam.backend.calculation_answer.persistence.entity.CalculationAnswer;
import com.cbam.backend.calculation_result.persistence.entity.CalculationResultItem;
import com.cbam.backend.cement.model.CementCategory;
import com.cbam.backend.cement.model.CementDelivery;
import com.cbam.backend.cement.service.CementCnService.CnValidation;
import com.cbam.backend.cement.service.CementCnService.MappingRow;
import com.cbam.backend.defaultvalue.service.CbamDefaultValueService;
import com.cbam.backend.defaultvalue.service.DefaultValueResult;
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
 * Computes the cement result of one calculation from its wizard answers
 * (docs/cement-implementation-spec.md §3, row shapes §4.3/§4.4). Equation numbers refer to
 * Implementing Regulation (EU) 2025/2547; default values to 2025/2621 as replaced by 2026/1740.
 * Aluminium and iron/steel calculations do not use this class.
 */
@Service
public class CementResultCalculator {

  /** Result of a cement computation. */
  public record Outcome(List<CalculationResultItem> items, List<Map<String, Object>> warnings,
      BigDecimal totalEmissions, Integer reportYear, boolean hasErrors) {
  }

  private static final MathContext MC = new MathContext(20, RoundingMode.HALF_UP);
  private static final BigDecimal HUNDRED = new BigDecimal("100");
  private static final BigDecimal THOUSAND = new BigDecimal("1000");
  /** App heuristic as steel (IS_W_CC_DEVIATION): user factor deviates more than 50 %. */
  private static final BigDecimal DEVIATION_LIMIT = new BigDecimal("0.5");

  static final String Q_PRODUCT = "CBAM_PRODUCT_ENTRY";
  static final String Q_FROM = "CBAM_REPORTING_PERIOD_FROM";
  static final String Q_TO = "CBAM_REPORTING_PERIOD_TO";
  public static final String Q_IMPORT_YEAR = "CE_IMPORT_YEAR";
  public static final String Q_DATA_SOURCE = "CE_DATA_SOURCE";
  /** Id of the selected Settings installation (table {@code installation}). */
  public static final String Q_INST_REF = "CE_INSTALLATION_REF";
  public static final String Q_PROCESS = "CE_PROCESS_ENTRY";
  public static final String Q_FUEL = "CE_FUEL_ENTRY";
  public static final String Q_MATERIAL = "CE_PROCESS_MATERIAL_ENTRY";
  public static final String Q_CLINKER = "CE_CLINKER_OUTPUT_ENTRY";
  public static final String Q_CKD = "CE_CKD_ENTRY";
  public static final String Q_HEAT = "CE_HEAT_ENTRY";
  public static final String Q_EL_PROD = "CE_EL_PRODUCED_ENTRY";
  public static final String Q_ELECTRICITY = "CE_ELECTRICITY_ENTRY";
  public static final String Q_PRECURSOR = "CE_PRECURSOR_ENTRY";

  /** Material types of CE_PROCESS_MATERIAL_ENTRY (spec §4.4). */
  private static final Set<String> MATERIAL_TYPES = Set.of("KILN_CARBONATE", "RAW_MEAL",
      "NON_CARBONATE_CARBON", "FLUE_GAS_CARBONATE", "UREA_DENOX", "OXIDE_OUTPUT", "OTHER");

  /** Method A kiln-carbonate rows that exclude a Method B row (spec §3.3(5)). */
  private static final Set<String> KILN_METHOD_A = Set.of("KILN_CARBONATE", "RAW_MEAL");

  /** Units of the result items (spec §3.5). */
  static final Map<String, String> UNITS = Map.ofEntries(
      Map.entry("CE_PROC_EM_COMB", "t CO2"),
      Map.entry("CE_PROC_EM_PROCESS_A", "t CO2"),
      Map.entry("CE_PROC_CLI_PROD", "t"),
      Map.entry("CE_PROC_EM_PROCESS_B", "t CO2"),
      Map.entry("CE_PROC_EM_CKD", "t CO2"),
      Map.entry("CE_PROC_DIREM_STAR", "t CO2"),
      Map.entry("CE_PROC_EMH_IMP", "t CO2"),
      Map.entry("CE_PROC_EMH_EXP", "t CO2"),
      Map.entry("CE_PROC_EMEL_PROD", "t CO2"),
      Map.entry("CE_PROC_ATTR_DIR", "t CO2"),
      Map.entry("CE_PROC_EL_MWH", "MWh"),
      Map.entry("CE_PROC_ATTR_INDIR", "t CO2"),
      Map.entry("CE_PROC_AL", "t (FU)"),
      Map.entry("CE_PROC_AL_MASS", "t"),
      Map.entry("CE_PROC_PREC_EE_DIR", "t CO2"),
      Map.entry("CE_PROC_PREC_EE_INDIR", "t CO2"),
      Map.entry("CE_PROC_SEE_DIR", "t CO2e/t FU"),
      Map.entry("CE_PROC_SEE_INDIR", "t CO2e/t FU"),
      Map.entry("CE_PROC_SEE_TOTAL", "t CO2e/t FU"),
      Map.entry("CE_RESULT_CK", "fraction"),
      Map.entry("CE_RESULT_SEE_FU_DIR", "t CO2e/t FU"),
      Map.entry("CE_RESULT_SEE_FU_INDIR", "t CO2e/t FU"),
      Map.entry("CE_RESULT_SEE_FU_TOTAL", "t CO2e/t FU"),
      Map.entry("CE_RESULT_SEE_DIR", "t CO2e/t"),
      Map.entry("CE_RESULT_SEE_INDIR", "t CO2e/t"),
      Map.entry("CE_RESULT_SEE_TOTAL", "t CO2e/t"),
      Map.entry("CE_RESULT_EMBEDDED_DIR", "t CO2e"),
      Map.entry("CE_RESULT_EMBEDDED_INDIR", "t CO2e"),
      Map.entry("CE_RESULT_EMBEDDED_TOTAL", "t CO2e"),
      Map.entry("CE_RESULT_DEFAULT_SHARE", "%"));

  /** Bosnian messages (warnings_json.message_bs), as steel. */
  static final Map<String, String> MESSAGES = Map.ofEntries(
      Map.entry("CE_E_PERIOD", "Izvještajni period mora biti unutar jedne kalendarske godine od "
          + "2026. nadalje; godina uvoza mora biti ≥ 2026."),
      Map.entry("CE_E_CN_FORMAT", "CN kod mora imati 8 cifara, TARIC kod 10 cifara."),
      Map.entry("CE_E_CN_NOT_CBAM_CEMENT", "CN kod nije CBAM roba sektora cement."),
      Map.entry("CE_E_CN_NOT_CALCINED",
          "Pod 2507 00 80 CBAM obuhvata samo kalciniranu glinu (TARIC 2507 00 80 80)."),
      Map.entry("CE_E_TARIC_REQUIRED", "Za ovaj CN kod potreban je TARIC kod."),
      Map.entry("CE_E_TARIC_INVALID", "TARIC kod nije dozvoljen za ovaj CN kod."),
      Map.entry("CE_E_QTY", "Količina mora biti veća od 0."),
      Map.entry("CE_E_CK_RANGE", "Udio klinkera mora biti veći od 0 i najviše 100 %."),
      Map.entry("CE_E_CK_MISSING", "Nedostaje udio klinkera za cement."),
      Map.entry("CE_E_PERCENT_RANGE", "Udio (%) mora biti između 0 i 100."),
      Map.entry("CE_E_FACTOR_RANGE",
          "Faktor (OF, CF, η, EF, NCV) izvan dozvoljenog raspona ili nedostaje."),
      Map.entry("CE_E_METHOD_MIX",
          "Proces klinkera ne smije imati i karbonate peći (metoda A) i red metode B."),
      Map.entry("CE_E_METHOD",
          "Metoda ili red nije dozvoljen za kategoriju ovog procesa."),
      Map.entry("CE_E_BALANCE_INCOMPLETE",
          "Bilans isporuka cementa (jednačina 27) je nepotpun ili daje klinker ≤ 0."),
      Map.entry("CE_E_CN_MULTI_PROCESS", "Isti CN/TARIC kod izlazi iz više procesa."),
      Map.entry("CE_E_OUTPUT_CATEGORY", "Kategorija izlaza nije dozvoljena za ovaj proces."),
      Map.entry("CE_E_JOINT_NOT_ELIGIBLE", "Zajednički proces zahtijeva cement, barem jednu "
          + "kategoriju prekursora i potvrdu da se prekursori ne prodaju."),
      Map.entry("CE_E_PRECURSOR_CATEGORY",
          "Prekursor je dozvoljen samo za cement i samo klinker ili kalcinirana glina."),
      Map.entry("CE_E_PRECURSOR_CYCLE", "Kružna referenca između procesa (prekursori)."),
      Map.entry("CE_E_PRECURSOR_SOURCE",
          "Izvorni proces prekursora nije pojedinačni proces klinkera/gline s tim izlazom."),
      Map.entry("CE_E_PRECURSOR_ACTUAL_MISSING",
          "Stvarne vrijednosti prekursora (direktne i indirektne) nisu unesene."),
      Map.entry("CE_E_EL_MISSING", "Proces nema unesenu potrošnju električne energije."),
      Map.entry("CE_E_DV_NOT_FOUND", "Zadana vrijednost nije pronađena."),
      Map.entry("CE_E_PROCESS_INVALID", "Rezultat nije izračunat jer proces sadrži grešku."),
      Map.entry("CE_E_NO_PRODUCTS", "Nema unesenih proizvoda."),
      Map.entry("CE_W_ATTR_NEGATIVE",
          "Pripisane emisije su negativne i postavljene na 0 (jednačina 55)."),
      Map.entry("CE_W_NO_CALCINATION",
          "Proces klinkera nema emisije kalcinacije (ni metoda A ni metoda B)."),
      Map.entry("CE_W_BIOMASS_UNVERIFIED", "Udio biomase nije provjeren (kriteriji održivosti)."),
      Map.entry("CE_W_DV_FALLBACK_OTHER",
          "Korištena je zadana vrijednost tabele 'Other countries and territories'."),
      Map.entry("CE_W_PRECURSOR_UNVERIFIED",
          "Stvarni podaci dobavljača nisu verifikovani – korištena je zadana vrijednost."),
      Map.entry("CE_W_MI_BELOW_ONE",
          "Potrošnja klinkera manja je od klinkera sadržanog u cementu – provjerite udio "
              + "klinkera ili količine."),
      Map.entry("CE_W_WHITE_GREY_MIXED", "Proces proizvodi i bijeli i sivi klinker/cement."),
      Map.entry("CE_W_CK_FROM_PROCESS",
          "Udio klinkera proizvoda nije unesen – korišten je udio iz izlaza procesa."),
      Map.entry("CE_W_EL_NO_EVIDENCE",
          "EF električne energije bez dokaza – korišten zadani EF mreže."),
      Map.entry("CE_W_INSTALLATION_MISSING",
          "Nije odabrano postrojenje iz postavki firme; država postrojenja nije poznata."),
      Map.entry("CE_W_ORIGIN_EU", "Roba porijeklom iz EU – nije predmet CBAM-a."),
      Map.entry("CE_W_ORIGIN_EXEMPT",
          "Roba porijeklom iz zemlje izuzete iz CBAM-a (Prilog III)."),
      Map.entry("CE_W_ORIGIN_MISMATCH",
          "Država porijekla proizvoda razlikuje se od države postrojenja."),
      Map.entry("CE_W_PRODUCT_NO_PROCESS_DEFAULT_USED",
          "Proizvod nije izlaz nijednog procesa – korištena je zadana vrijednost."),
      Map.entry("CE_W_ORPHAN_ROW", "Red upućuje na nepostojeći proces i zanemaren je."),
      Map.entry("CE_W_CC_DEVIATION",
          "Uneseni faktor odstupa više od 50 % od standardne vrijednosti."));

  private final SteelCalculationService calc;
  private final CementCalculationService cement;
  private final CbamDefaultValueService defaultValues;
  private final SteelCountryService countries;
  private final CementCnService cnService;
  private final CbamStandardFactorRepository factors;
  private final ObjectMapper mapper;

  /** Creates the calculator. */
  public CementResultCalculator(SteelCalculationService calc, CementCalculationService cement,
      CbamDefaultValueService defaultValues, SteelCountryService countries,
      CementCnService cnService, CbamStandardFactorRepository factors, ObjectMapper mapper) {
    this.calc = calc;
    this.cement = cement;
    this.defaultValues = defaultValues;
    this.countries = countries;
    this.cnService = cnService;
    this.factors = factors;
    this.mapper = mapper;
  }

  /**
   * Computes the cement result; {@code settingsInstallationCountry} is the country of the
   * Settings installation selected on CE_GENERAL (CE_INSTALLATION_REF), or null.
   */
  public Outcome compute(List<CalculationAnswer> answers, String settingsInstallationCountry) {
    return new Run(answers, settingsInstallationCountry).execute();
  }

  /** Returns the selected Settings installation id (CE_INSTALLATION_REF answer), if any. */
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
    private final List<MappingRow> mapping;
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
      this.mapping = cnService.mappingRows();
    }

    Outcome execute() {
      // Reporting period = calendar year (2547 Art. 1(5), p. 6), definitive period from 2026
      // (CBAM-R Art. 36); goods imported in 2026 -> 2026 (2547 Art. 7(1), p. 8). Spec §1.5.
      Optional<Integer> from = SteelSector.parseYearValue(latest(Q_FROM));
      Optional<Integer> to = SteelSector.parseYearValue(latest(Q_TO));
      Optional<Integer> imp = SteelSector.parseYearValue(latest(Q_IMPORT_YEAR));
      boolean periodOk = from.isPresent() && from.get() >= SteelSector.FIRST_DEFINITIVE_YEAR
          && (to.isEmpty() || to.get().equals(from.get()));
      boolean importOk = imp.isPresent() && imp.get() >= SteelSector.FIRST_DEFINITIVE_YEAR;
      boolean actual = "ACTUAL_VALUES".equalsIgnoreCase(latest(Q_DATA_SOURCE));
      Integer reportYear = actual ? from.orElse(null) : imp.orElse(null);
      if (!periodOk || !importOk) {
        error("CE_E_PERIOD", ctx("from", latest(Q_FROM), "to", latest(Q_TO), "import_year",
            latest(Q_IMPORT_YEAR)));
        return new Outcome(items, warnings, BigDecimal.ZERO, reportYear, true);
      }
      yearRep = from.get();
      yearImp = imp.get();
      List<Product> products = parseProducts();
      if (products.isEmpty()) {
        error("CE_E_NO_PRODUCTS", ctx());
      }
      if (actual) {
        installationCountry = settingsInstallationCountry == null
            || settingsInstallationCountry.isBlank() ? null : settingsInstallationCountry.trim();
        if (installationCountry == null) {
          warn("CE_W_INSTALLATION_MISSING", ctx("installation_ref", latest(Q_INST_REF)));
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
        p.taric = text(n, "taric_code");
        p.quantity = dec(n, "quantity");
        p.origin = text(n, "country_of_origin");
        p.ckPercent = dec(n, "klinker_udio_posto");
        list.add(p);
      }
      return list;
    }

    void productResult(Product p, boolean actual) {
      Map<String, Object> c = ctx("product_index", p.index, "cn", p.cn, "taric", p.taric);
      CnValidation v = CementCnService.validate(p.cn, p.taric, mapping);
      if (!v.ok()) {
        error(v.errorCode(), c);
        return;
      }
      if (p.quantity == null || p.quantity.signum() <= 0) {
        error("CE_E_QTY", c);
        return;
      }
      BigDecimal declaredCk = null;
      if (v.rule().usesClinkerContent() && p.ckPercent != null) {
        // 0 < CK <= 100 % (2547 Art. 4(5), Eq. 64; spec §7 CE_E_CK_RANGE)
        if (!ckInRange(p.ckPercent)) {
          error("CE_E_CK_RANGE", c);
          return;
        }
        declaredCk = CementCalculationService.fraction(p.ckPercent);
      }
      Map<String, Object> snap = new LinkedHashMap<>();
      snap.put("unit", "t CO2e/t");
      snap.put("product_name", p.name);
      snap.put("cn_code", v.row().cnCode());
      snap.put("taric_code", v.taric() == null ? null : v.taric().taric());
      snap.put("category", v.rule().category().name());
      snap.put("white", v.white());
      snap.put("country_of_origin", p.origin);
      snap.put("quantity_t", p.quantity);

      OriginStatus origin = countries.originStatus(p.origin);
      if (origin != OriginStatus.THIRD_COUNTRY) {
        // EU / CBAM-R Annex III pt 1 origin -> 0 (spec §1.6; CBAM-R Annex III, p. 52)
        warn(origin == OriginStatus.EU ? "CE_W_ORIGIN_EU" : "CE_W_ORIGIN_EXEMPT",
            ctx("product_index", p.index, "country", p.origin));
        snap.put("data_source", "OUT_OF_SCOPE");
        Ck ck = defaultPathCk(v, declaredCk);
        writeProduct(p, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
            BigDecimal.ZERO, ck, snap);
        return;
      }
      if (actual) {
        Proc proc = processForOutput(v.key());
        if (proc != null) {
          actualProduct(p, v, declaredCk, proc, snap, c);
          return;
        }
        // 2547 Annex II A.1 pt 2, p. 27: default value for goods without actual data
        warn("CE_W_PRODUCT_NO_PROCESS_DEFAULT_USED", c);
      }
      DefaultResolution dr = lookupDefault(p.origin, v.key(), yearImp, false,
          ctx("product_index", p.index));
      if (dr == null) {
        return;
      }
      snap.put("data_source", "DEFAULT");
      // DVC values are per tonne of good: no clinker-content adjustment on the default path.
      // OPEN QUESTION OQ-CE-5 (interim decision of the spec, §3.2 step 4).
      snap.put("fu_not_applicable", true);
      snap.put("default_value", dr.snapshot());
      writeProduct(p, dr.seeDirect, dr.seeIndirect, dr.seeDirect, dr.seeIndirect, HUNDRED,
          defaultPathCk(v, declaredCk), snap);
    }

    void actualProduct(Product p, CnValidation v, BigDecimal declaredCk, Proc proc,
        Map<String, Object> snap, Map<String, Object> c) {
      if (installationCountry != null && p.origin != null
          && !installationCountry.equalsIgnoreCase(p.origin.trim())) {
        warn("CE_W_ORIGIN_MISMATCH", ctx("product_index", p.index, "country", p.origin,
            "installation_country", installationCountry));
      }
      if (proc.keyMulti.contains(v.key())) {
        error("CE_E_CN_MULTI_PROCESS", c);
        return;
      }
      SeeResult see = proc.valid ? see(proc.id) : null;
      if (see == null) {
        error("CE_E_PROCESS_INVALID", ctx("product_index", p.index, "process_id", proc.id));
        return;
      }
      Ck ck;
      if (v.rule().ckFixed()) {
        ck = new Ck(BigDecimal.ONE, "FIXED");
      } else if (v.rule().usesClinkerContent()) {
        if (declaredCk != null) {
          // CK of the consignment / composition range (2547 Annex III B, p. 73)
          ck = new Ck(declaredCk, "PRODUCT");
        } else if (proc.outputCk.get(v.key()) != null) {
          warn("CE_W_CK_FROM_PROCESS", ctx("product_index", p.index, "process_id", proc.id));
          ck = new Ck(proc.outputCk.get(v.key()), "PROCESS");
        } else {
          error("CE_E_CK_MISSING", c);
          return;
        }
      } else {
        ck = new Ck(BigDecimal.ONE, "NOT_APPLICABLE");
      }
      // Equation 64 (2547 Annex III B, p. 73) for clinker-content goods; SEE_FU otherwise
      BigDecimal factor = v.rule().usesClinkerContent() || v.rule().ckFixed() ? ck.value : null;
      final BigDecimal goodDir = cement.perTonneOfGood(see.seeDirect(), factor);
      final BigDecimal goodIndir = cement.perTonneOfGood(see.seeIndirect(), factor);
      snap.put("data_source", proc.defaultShare.signum() == 0 ? "ACTUAL" : "MIXED");
      snap.put("process_id", proc.id);
      snap.put("process_name", proc.name);
      snap.put("precursors", proc.precursorSnapshot);
      writeProduct(p, see.seeDirect(), see.seeIndirect(), goodDir, goodIndir, proc.defaultShare,
          ck, snap);
    }

    /** CK shown on the default path (informational only, spec §4.3). */
    Ck defaultPathCk(CnValidation v, BigDecimal declaredCk) {
      if (v.rule().ckFixed()) {
        return new Ck(BigDecimal.ONE, "FIXED");
      }
      if (v.rule().usesClinkerContent()) {
        return declaredCk == null ? null : new Ck(declaredCk, "PRODUCT");
      }
      return new Ck(BigDecimal.ONE, "NOT_APPLICABLE");
    }

    void writeProduct(Product p, BigDecimal fuDir, BigDecimal fuIndir, BigDecimal goodDir,
        BigDecimal goodIndir, BigDecimal share, Ck ck, Map<String, Object> snap) {
      snap.put("ck", ck == null ? null : ck.value);
      snap.put("ck_source", ck == null ? "UNKNOWN" : ck.source);
      final BigDecimal fuTotal = fuDir.add(fuIndir, MC);
      final BigDecimal goodTotal = goodDir.add(goodIndir, MC);
      final BigDecimal eeDir = p.quantity.multiply(goodDir, MC);
      final BigDecimal eeIndir = p.quantity.multiply(goodIndir, MC);
      final BigDecimal eeTotal = p.quantity.multiply(goodTotal, MC);
      if (ck != null) {
        productItem("CE_RESULT_CK", p, ck.value, withUnit(snap, "fraction"), "CK_g");
      }
      String fuJson = withUnit(snap, "t CO2e/t FU");
      productItem("CE_RESULT_SEE_FU_DIR", p, fuDir, fuJson, "SEE_dir per FU (Eq. 59/62)");
      productItem("CE_RESULT_SEE_FU_INDIR", p, fuIndir, fuJson, "SEE_indir per FU (Eq. 59/62)");
      productItem("CE_RESULT_SEE_FU_TOTAL", p, fuTotal, fuJson, "SEE_dir + SEE_indir per FU");
      String json = withUnit(snap, "t CO2e/t");
      productItem("CE_RESULT_SEE_DIR", p, goodDir, json, "SEE_FU,dir x CK (Eq. 64) / DV");
      productItem("CE_RESULT_SEE_INDIR", p, goodIndir, json, "SEE_FU,indir x CK (Eq. 64) / DV");
      productItem("CE_RESULT_SEE_TOTAL", p, goodTotal, json, "SEE_dir + SEE_indir");
      String eeJson = withUnit(snap, "t CO2e");
      productItem("CE_RESULT_EMBEDDED_DIR", p, eeDir, eeJson, "quantity x SEE_dir");
      productItem("CE_RESULT_EMBEDDED_INDIR", p, eeIndir, eeJson, "quantity x SEE_indir");
      productItem("CE_RESULT_EMBEDDED_TOTAL", p, eeTotal, eeJson, "quantity x SEE_total");
      productItem("CE_RESULT_DEFAULT_SHARE", p, share, withUnit(snap, "%"),
          "sum(default M_i x SEE_i) / (AL x SEE) x 100 (2547 Annex IV 1.1 item 15(d))");
      total = total.add(eeTotal, MC);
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
          error("CE_E_PROCESS_INVALID", ctx("process_id", pr.id, "reason", "duplicate id"));
          continue;
        }
        processes.put(pr.id, pr);
        String cat = text(n, "kategorija");
        if (pr.joint) {
          // JOINT ('bubble'): 2547 Art. 4(9), p. 7; G05a §4 p. 24-28 (spec §3.3(15))
          pr.category = cat == null ? CementCategory.CEMENT
              : CementCategory.fromCode(cat).orElse(null);
          if (pr.category != CementCategory.CEMENT) {
            procError(pr, "CE_E_OUTPUT_CATEGORY", ctx("process_id", pr.id, "reason",
                "JOINT kategorija must be CEMENT"));
          }
          for (JsonNode c : iter(n.get("obuhvacene_kategorije"))) {
            Optional<CementCategory> cc = CementCategory.fromCode(c.asText());
            if (cc.isEmpty() || cc.get() == CementCategory.ALUMINOUS_CEMENT) {
              procError(pr, "CE_E_OUTPUT_CATEGORY", ctx("process_id", pr.id, "category",
                  c.asText()));
            } else {
              pr.covered.add(cc.get());
            }
          }
          if (!pr.covered.contains(CementCategory.CEMENT) || pr.covered.size() < 2
              || !bool(n, "potvrda_bez_prodaje")) {
            procError(pr, "CE_E_JOINT_NOT_ELIGIBLE", ctx("process_id", pr.id));
          }
        } else {
          pr.category = CementCategory.fromCode(cat).orElse(null);
          if (pr.category == null) {
            procError(pr, "CE_E_OUTPUT_CATEGORY", ctx("process_id", pr.id, "reason",
                "kategorija"));
          } else {
            pr.covered.add(pr.category);
          }
        }
        parseOutputs(pr, n, keyToProcess);
      }
      for (Map.Entry<String, List<String>> e : keyToProcess.entrySet()) {
        if (e.getValue().size() > 1) {
          // one production process per good (2547 Art. 4(6), p. 7)
          for (String pid : e.getValue()) {
            processes.get(pid).keyMulti.add(e.getKey());
          }
          error("CE_E_CN_MULTI_PROCESS", ctx("key", e.getKey(), "processes", e.getValue()));
        }
      }
      assignRows(Q_FUEL, (pr, n) -> pr.fuels.add(n));
      assignRows(Q_MATERIAL, (pr, n) -> pr.materials.add(n));
      assignRows(Q_CLINKER, (pr, n) -> pr.clinkerRows.add(n));
      assignRows(Q_CKD, (pr, n) -> pr.ckdRows.add(n));
      assignRows(Q_HEAT, (pr, n) -> pr.heat.add(n));
      assignRows(Q_EL_PROD, (pr, n) -> pr.elProduced.add(n));
      assignRows(Q_ELECTRICITY, (pr, n) -> pr.electricity.add(n));
      assignRows(Q_PRECURSOR, (pr, n) -> pr.precursors.add(n));
    }

    /** Activity level in functional units (spec §3.3(10)). */
    void parseOutputs(Proc pr, JsonNode n, Map<String, List<String>> keyToProcess) {
      BigDecimal al = BigDecimal.ZERO;
      BigDecimal alMass = BigDecimal.ZERO;
      Set<Boolean> colours = new HashSet<>();
      for (JsonNode o : iter(n.get("proizvodi"))) {
        String cn = text(o, "cn_code");
        Map<String, Object> c = ctx("process_id", pr.id, "cn", cn, "taric", text(o, "taric_code"));
        CnValidation v = CementCnService.validate(cn, text(o, "taric_code"), mapping);
        if (!v.ok()) {
          procError(pr, v.errorCode(), c);
          continue;
        }
        CementCategory oc = v.rule().category();
        boolean allowed = pr.joint ? oc == CementCategory.CEMENT : oc == pr.category;
        if (!allowed) {
          procError(pr, "CE_E_OUTPUT_CATEGORY", c);
        }
        BigDecimal q = dec(o, "kolicina");
        if (q == null || q.signum() <= 0) {
          procError(pr, "CE_E_QTY", c);
          continue;
        }
        BigDecimal ck = null;
        if (v.rule().usesClinkerContent()) {
          BigDecimal ckp = dec(o, "klinker_udio_posto");
          if (ckp == null) {
            procError(pr, "CE_E_CK_MISSING", c);
            continue;
          }
          if (!ckInRange(ckp)) {
            procError(pr, "CE_E_CK_RANGE", c);
            continue;
          }
          ck = CementCalculationService.fraction(ckp);
        } else if (v.rule().ckFixed()) {
          ck = BigDecimal.ONE;
        }
        if (v.white() != null) {
          colours.add(v.white());
        }
        BigDecimal fu = cement.functionalUnits(q, ck);
        Map<String, Object> os = new LinkedHashMap<>();
        os.put("cn_code", v.row().cnCode());
        os.put("taric_code", v.taric() == null ? null : v.taric().taric());
        os.put("kolicina_t", q);
        os.put("ck", ck);
        os.put("fu_t", fu);
        pr.outputSnapshot.add(os);
        pr.outputs.add(v.key());
        pr.outputCk.put(v.key(), ck);
        keyToProcess.computeIfAbsent(v.key(), k -> new ArrayList<>()).add(pr.id);
        al = al.add(fu, MC);
        alMass = alMass.add(q, MC);
      }
      pr.al = al;
      pr.alMass = alMass;
      if (al.signum() <= 0) {
        procError(pr, "CE_E_QTY", ctx("process_id", pr.id, "reason", "AL"));
      }
      if (colours.size() > 1) {
        // OPEN QUESTION OQ-CE-1: allowed (2547 Annex I 3.3.1, p. 19), info warning only
        warn("CE_W_WHITE_GREY_MIXED", ctx("process_id", pr.id));
      }
    }

    void assignRows(String question, BiConsumer<Proc, JsonNode> sink) {
      for (JsonNode n : rows(question)) {
        Proc pr = processes.get(text(n, "process_id"));
        if (pr == null) {
          warn("CE_W_ORPHAN_ROW", ctx("question", question, "row_id", text(n, "row_id"),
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
      items.add(item("CE_PROC_EM_COMB", pass, i, pr.emComb, snap, "sum Eq. 5-10"));
      items.add(item("CE_PROC_EM_PROCESS_A", pass, i, pr.emA, snap, "sum Eq. 11 (Method A rows)"));
      items.add(item("CE_PROC_CLI_PROD", pass, i, pr.cliProd, json(pr.snapshot("t")),
          "Weighing or Eq. 27"));
      items.add(item("CE_PROC_EM_PROCESS_B", pass, i, pr.emB, snap, "Cli_prod x EF x CF"));
      items.add(item("CE_PROC_EM_CKD", pass, i, pr.emCkd, snap,
          "sum dust x EF_CKD (0.525 or Eq. 28)"));
      items.add(item("CE_PROC_DIREM_STAR", pass, i, pr.dirEmStar, snap, "sum (1)-(4)"));
      items.add(item("CE_PROC_EMH_IMP", pass, i, pr.emhImp, snap, "Q_imp x EF_heat"));
      items.add(item("CE_PROC_EMH_EXP", pass, i, pr.emhExp, snap, "Q_exp x EF_heat"));
      items.add(item("CE_PROC_EMEL_PROD", pass, i, pr.elProd, snap, "MWh x EF"));
      items.add(item("CE_PROC_ATTR_DIR", pass, i, s.attributedDirect(), snap,
          "DirEm* + EmH,imp - EmH,exp - Emel,prod (Eq. 55)"));
      items.add(item("CE_PROC_EL_MWH", pass, i, pr.elMwh, json(pr.snapshot("MWh")),
          "sum electricity"));
      items.add(item("CE_PROC_ATTR_INDIR", pass, i, s.attributedIndirect(), snap,
          "MWh x EF_el (Eq. 56)"));
      items.add(item("CE_PROC_AL", pass, i, pr.al, json(pr.snapshot("t (FU)")), "sum FU(o)"));
      items.add(item("CE_PROC_AL_MASS", pass, i, pr.alMass, json(pr.snapshot("t")),
          "sum kolicina"));
      items.add(item("CE_PROC_PREC_EE_DIR", pass, i, s.precursorEmbeddedDirect(), snap,
          "sum M_i x SEE_i,dir (Eq. 60)"));
      items.add(item("CE_PROC_PREC_EE_INDIR", pass, i, s.precursorEmbeddedIndirect(), snap,
          "sum M_i x SEE_i,indir (Eq. 60)"));
      String seeSnap = json(pr.snapshot("t CO2e/t FU"));
      items.add(item("CE_PROC_SEE_DIR", pass, i, s.seeDirect(), seeSnap, "Eq. 59"));
      items.add(item("CE_PROC_SEE_INDIR", pass, i, s.seeIndirect(), seeSnap, "Eq. 59"));
      items.add(item("CE_PROC_SEE_TOTAL", pass, i, s.specificEmbeddedEmissions(), seeSnap,
          "SEE_dir + SEE_indir"));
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
          procError(pr, "CE_E_PRECURSOR_CYCLE", ctx("process_id", pr.id));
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

    /** Steps (1)-(9) of spec §3.3 for one process. */
    void attributed(Proc pr) {
      if (!pr.valid) {
        return;
      }
      boolean coversClinker = pr.covered.contains(CementCategory.CEMENT_CLINKER);
      // Method consistency, spec §3.3(5) (2547 Annex II B.9.2.1 / B.9.2.2, p. 50)
      if (!pr.clinkerRows.isEmpty() && !coversClinker) {
        procError(pr, "CE_E_METHOD", ctx("process_id", pr.id, "reason",
            "Method B row on a process not covering CEMENT_CLINKER"));
      }
      if (pr.clinkerRows.size() > 1) {
        procError(pr, "CE_E_METHOD", ctx("process_id", pr.id, "reason", "more than 1 Method B"));
      }
      if (!pr.ckdRows.isEmpty() && !coversClinker) {
        procError(pr, "CE_E_METHOD", ctx("process_id", pr.id, "reason",
            "CKD row on a process not covering CEMENT_CLINKER"));
      }
      boolean kilnA = false;
      for (JsonNode n : pr.materials) {
        String vrsta = Optional.ofNullable(text(n, "vrsta")).orElse("").toUpperCase();
        if (!MATERIAL_TYPES.contains(vrsta)) {
          procError(pr, "CE_E_METHOD", ctx("process_id", pr.id, "row_id", text(n, "row_id"),
              "vrsta", vrsta));
        }
        kilnA |= KILN_METHOD_A.contains(vrsta);
        boolean oxideAllowed = !pr.joint && (pr.category == CementCategory.CALCINED_CLAY
            || pr.category == CementCategory.ALUMINOUS_CEMENT);
        if ("OXIDE_OUTPUT".equals(vrsta) && !oxideAllowed) {
          procError(pr, "CE_E_METHOD", ctx("process_id", pr.id, "reason",
              "OXIDE_OUTPUT only for CALCINED_CLAY / ALUMINOUS_CEMENT"));
        }
      }
      if (coversClinker && kilnA && !pr.clinkerRows.isEmpty()) {
        procError(pr, "CE_E_METHOD_MIX", ctx("process_id", pr.id));
      }
      if (coversClinker && !kilnA && pr.clinkerRows.isEmpty()) {
        warn("CE_W_NO_CALCINATION", ctx("process_id", pr.id));
      }
      if (!pr.valid) {
        return;
      }
      for (JsonNode n : pr.fuels) {
        pr.emComb = pr.emComb.add(fuelRow(pr, n), MC);
      }
      for (JsonNode n : pr.materials) {
        pr.emA = pr.emA.add(materialRow(pr, n), MC);
      }
      for (JsonNode n : pr.clinkerRows) {
        pr.emB = pr.emB.add(clinkerRow(pr, n), MC);
      }
      for (JsonNode n : pr.ckdRows) {
        pr.emCkd = pr.emCkd.add(ckdRow(pr, n), MC);
      }
      // (6) DirEm* = sum (1) + (2) + (3) + (4)
      pr.dirEmStar = pr.emComb.add(pr.emA, MC).add(pr.emB, MC).add(pr.emCkd, MC);
      for (JsonNode n : pr.heat) {
        BigDecimal em = heatRow(pr, n);
        if ("EXPORT".equalsIgnoreCase(text(n, "smjer"))) {
          pr.emhExp = pr.emhExp.add(em, MC);
        } else {
          pr.emhImp = pr.emhImp.add(em, MC);
        }
      }
      for (JsonNode n : pr.elProduced) {
        BigDecimal mwh = nonNegative(dec(n, "mwh"), "mwh");
        BigDecimal ef = nonNegative(dec(n, "ef"), "ef");
        pr.elProd = pr.elProd.add(mwh.multiply(ef, MC), MC);
      }
      // (8) Equation 55 without waste-gas terms (spec §1.9 item 7)
      BigDecimal raw = pr.dirEmStar.add(pr.emhImp).subtract(pr.emhExp).subtract(pr.elProd);
      if (raw.signum() < 0) {
        warn("CE_W_ATTR_NEGATIVE", ctx("process_id", pr.id, "value", raw));
      }
      pr.attrDir = calc.attributedDirectEmissions(pr.dirEmStar, pr.emhImp, pr.emhExp, null, null,
          pr.elProd);
      // (9) indirect emissions for every cement process (CBAM-R Art. 7(1), Annex II p. 49-51)
      // OPEN QUESTION OQ-CE-13: >= 1 electricity row per process is an app rule.
      if (pr.electricity.isEmpty()) {
        procError(pr, "CE_E_EL_MISSING", ctx("process_id", pr.id));
        return;
      }
      for (JsonNode n : pr.electricity) {
        pr.attrIndir = pr.attrIndir.add(electricityRow(pr, n), MC);
      }
    }

    /** (1) Combustion, Equations 5/6/7/10 (2547 Annex II B.3.1.1, p. 34-35). */
    BigDecimal fuelRow(Proc pr, JsonNode n) {
      String fuel = text(n, "gorivo");
      String unit = Optional.ofNullable(text(n, "jedinica")).orElse("t");
      BigDecimal qty = positive(dec(n, "kolicina"), "kolicina");
      Optional<CbamStandardFactor> sf = fuel == null ? Optional.empty()
          : factors.findFirstByCategoryAndWizardCode("FUEL", fuel);
      BigDecimal ncv = dec(n, "ncv");
      BigDecimal ef = dec(n, "ef");
      Map<String, Object> rs = rowSnap(n, Q_FUEL);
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
          throw new CementCalculationException("CE_E_FACTOR_RANGE", "ncv");
        }
        // NCV in GJ/t (= TJ/Gg) or GJ/1000 Nm3 -> TJ
        tj = qty.multiply(ncv, MC).divide(THOUSAND, MC);
      }
      if (ef == null || ef.signum() < 0) {
        throw new CementCalculationException("CE_E_FACTOR_RANGE", "ef");
      }
      BigDecimal of = fraction(dec(n, "of"), BigDecimal.ONE, "of");
      BigDecimal bf = percent(dec(n, "bf_posto"));
      if (bf.signum() > 0) {
        // OPEN QUESTION OQ-CE-11: biomass criteria of 2547 Annex II B.3.3 are not checked
        warn("CE_W_BIOMASS_UNVERIFIED", ctx("process_id", pr.id, "row_id", text(n, "row_id")));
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

    /** (2) Method A and other process materials, Equation 11 (spec §3.3(2)). */
    BigDecimal materialRow(Proc pr, JsonNode n) {
      String vrsta = text(n, "vrsta").toUpperCase();
      String mat = text(n, "materijal");
      Map<String, Object> rs = rowSnap(n, Q_MATERIAL);
      BigDecimal qty = dec(n, "kolicina");
      if (qty == null && "RAW_MEAL".equals(vrsta)) {
        // site-specific raw meal/clinker ratio (2547 Annex II B.9.2.1, p. 50)
        BigDecimal cli = dec(n, "klinker_t");
        BigDecimal ratio = dec(n, "raw_meal_ratio");
        if (cli != null && ratio != null) {
          qty = cli.multiply(ratio, MC);
          rs.put("kolicina_from_ratio", qty);
        }
      }
      qty = positive(qty, "kolicina");
      final BigDecimal share = dec(n, "udio_posto") == null ? HUNDRED
          : percent(dec(n, "udio_posto"));
      BigDecimal ef = dec(n, "ef");
      String source = "USER";
      Optional<CbamStandardFactor> sf = Optional.empty();
      switch (vrsta) {
        case "KILN_CARBONATE", "FLUE_GAS_CARBONATE" -> {
          // Table 3 carbonates, Method A (2547 Annex II G Table 3, p. 63; B.9.1.1, p. 49)
          sf = mat == null ? Optional.empty()
              : factors.findFirstByCategoryAndWizardCode("CARBONATE", mat);
        }
        case "OXIDE_OUTPUT" -> {
          // Table 4 oxides, Method B (2547 Annex II G Table 4, p. 64)
          sf = mat == null ? Optional.empty()
              : factors.findFirstByCategoryAndWizardCode("OXIDE", mat);
        }
        case "NON_CARBONATE_CARBON" -> {
          // always Method A (2547 Annex II B.3.1.2 last sentence, p. 36)
          BigDecimal cc = dec(n, "cc_posto");
          if (ef == null && cc != null) {
            ef = cement.nonCarbonateCarbonEf(CementCalculationService.fraction(percent(cc)));
            source = "cc_posto x 3.664 (2025/2547 Annex II B.3.1.1 Eq. 9 / Eq. 14)";
          }
        }
        case "UREA_DENOX" -> {
          if (ef == null) {
            ef = CementCalculationService.EF_UREA_DENOX;
            source = "2025/2547 Annex II B.9.1.2, p. 49";
          }
        }
        default -> {
          // RAW_MEAL, OTHER: user EF required
        }
      }
      if (ef == null && sf.isPresent()) {
        ef = sf.get().getEmissionFactor();
        source = sf.get().getSource();
      } else if (sf.isPresent()) {
        deviation(pr, sf.get().getEmissionFactor(), ef, mat);
      }
      if (ef == null || ef.signum() < 0) {
        throw new CementCalculationException("CE_E_FACTOR_RANGE", "ef");
      }
      BigDecimal cf = fraction(dec(n, "cf"), CementCalculationService.CF_DEFAULT, "cf");
      BigDecimal em = calc.processEmissions(qty.multiply(share, MC).divide(HUNDRED, MC), ef, cf);
      rs.put("factor_source", source);
      rs.put("ef_used", ef);
      rs.put("em_t_co2", em);
      pr.rowSnapshots.add(rs);
      return em;
    }

    /** (3) Method B, clinker output (2547 Annex II B.9.2.2, p. 50). */
    BigDecimal clinkerRow(Proc pr, JsonNode n) {
      Map<String, Object> rs = rowSnap(n, Q_CLINKER);
      String ad = Optional.ofNullable(text(n, "ad_nacin")).orElse("WEIGHING").toUpperCase();
      BigDecimal cli;
      if ("CEMENT_BALANCE".equals(ad)) {
        JsonNode b = n.path("bilans");
        List<CementDelivery> rows = new ArrayList<>();
        for (JsonNode c : iter(b.get("cement"))) {
          BigDecimal ccr = balanceValue(c, "ccr_posto");
          rows.add(new CementDelivery(balanceValue(c, "isporuke_t"),
              balanceValue(c, "promjena_zaliha_t"),
              CementCalculationService.fraction(percent(ccr))));
        }
        cli = cement.clinkerFromCementBalance(rows, balanceValue(b, "klinker_nabavljen_t"),
            balanceValue(b, "klinker_otpremljen_t"), balanceValue(b, "promjena_zaliha_klinkera_t"));
        if (cli.signum() <= 0) {
          throw new CementCalculationException("CE_E_BALANCE_INCOMPLETE", "Cli_prod <= 0");
        }
      } else if ("WEIGHING".equals(ad)) {
        cli = positive(dec(n, "klinker_t"), "klinker_t");
      } else {
        throw new CementCalculationException("CE_E_METHOD", "ad_nacin " + ad);
      }
      String efMode = Optional.ofNullable(text(n, "ef_nacin")).orElse("STANDARD").toUpperCase();
      BigDecimal ef;
      if ("ANALYSIS".equals(efMode)) {
        // OPEN QUESTION OQ-CE-3: user-entered EF from clinker analyses, no oxide calculator
        ef = dec(n, "ef");
        if (ef == null || ef.signum() <= 0) {
          throw new CementCalculationException("CE_E_FACTOR_RANGE", "ef");
        }
        rs.put("factor_source", "USER (clinker analysis)");
      } else if ("STANDARD".equals(efMode)) {
        ef = CementCalculationService.EF_CLINKER_STD;
        rs.put("factor_source", "2025/2547 Annex II B.9.2.2, p. 50 (minimum requirement)");
      } else {
        throw new CementCalculationException("CE_E_METHOD", "ef_nacin " + efMode);
      }
      BigDecimal cf = fraction(dec(n, "cf"), CementCalculationService.CF_DEFAULT, "cf");
      final BigDecimal em = cement.clinkerOutputEmissions(cli, ef, cf);
      pr.cliProd = pr.cliProd.add(cli, MC);
      rs.put("cli_prod_t", cli);
      rs.put("ef_used", ef);
      rs.put("em_t_co2", em);
      pr.rowSnapshots.add(rs);
      return em;
    }

    /** (4) Discarded CKD / bypass dust (2547 Annex II B.9.2.3, p. 50-51). */
    BigDecimal ckdRow(Proc pr, JsonNode n) {
      Map<String, Object> rs = rowSnap(n, Q_CKD);
      BigDecimal qty = positive(dec(n, "kolicina_t"), "kolicina_t");
      String mode = Optional.ofNullable(text(n, "ef_nacin")).orElse("STANDARD").toUpperCase();
      BigDecimal ef;
      if ("EQ28".equals(mode)) {
        BigDecimal efCli = dec(n, "ef_cli");
        BigDecimal d = dec(n, "d_posto");
        if (efCli == null || efCli.signum() <= 0 || d == null) {
          throw new CementCalculationException("CE_E_FACTOR_RANGE", "ef_cli / d_posto");
        }
        // OPEN QUESTION OQ-CE-15: d entered in % and used as d/100
        ef = cement.ckdEmissionFactorEq28(efCli, CementCalculationService.fraction(percent(d)));
        rs.put("factor_source", "Equation 28 (2025/2547 Annex II B.9.2.3, p. 51)");
      } else if ("STANDARD".equals(mode)) {
        ef = CementCalculationService.EF_CKD_STD;
        rs.put("factor_source", "2025/2547 Annex II B.9.2.3, p. 50 (minimum requirement)");
      } else {
        throw new CementCalculationException("CE_E_METHOD", "ef_nacin " + mode);
      }
      BigDecimal em = cement.ckdEmissions(qty, ef);
      rs.put("ef_used", ef);
      rs.put("em_t_co2", em);
      pr.rowSnapshots.add(rs);
      return em;
    }

    /** (7) Measurable heat, EF methods as steel (2547 Annex III A.2.2, p. 66-69). */
    BigDecimal heatRow(Proc pr, JsonNode n) {
      BigDecimal q = nonNegative(dec(n, "kolicina_tj"), "kolicina_tj");
      String method = Optional.ofNullable(text(n, "metoda_ef")).orElse("STANDARD_90")
          .toUpperCase();
      if ("SUPPLIER_VERIFIED".equals(method) && !bool(n, "dokazi")) {
        method = "STANDARD_90";
      }
      BigDecimal ef;
      switch (method) {
        case "SUPPLIER_VERIFIED" -> ef = nonNegative(dec(n, "ef_toplote"), "ef_toplote");
        case "FUEL_MIX" -> ef = calc.heatEfFromFuelMix(nonNegative(dec(n, "ef_mix"), "ef_mix"),
            dec(n, "eta"));
        case "CHP" -> {
          JsonNode c = n.path("chp");
          ef = calc.heatEfFromChp(dec(c, "em_chp"), dec(c, "q_net_tj"), dec(c, "e_el_tj"),
              dec(c, "e_in_tj"), dec(c, "eta_ref_heat"), dec(c, "eta_ref_el"));
        }
        case "ZERO" -> ef = BigDecimal.ZERO;
        default -> {
          String fuel = text(n, "gorivo_standard");
          BigDecimal fuelEf = fuel == null ? null
              : factors.findFirstByCategoryAndWizardCode("FUEL", fuel)
                  .map(CbamStandardFactor::getEmissionFactor).orElse(null);
          if (fuelEf == null) {
            throw new CementCalculationException("CE_E_FACTOR_RANGE", "gorivo_standard");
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

    /** (9) Electricity, Equations 35/56 (2547 Annex II D.1 p. 54; Annex III A.3 p. 70). */
    BigDecimal electricityRow(Proc pr, JsonNode n) {
      BigDecimal mwh = nonNegative(dec(n, "mwh"), "mwh");
      String src = Optional.ofNullable(text(n, "izvor")).orElse("GRID").toUpperCase();
      String country = Optional.ofNullable(text(n, "drzava")).orElse(installationCountry);
      Map<String, Object> rs = rowSnap(n, Q_ELECTRICITY);
      BigDecimal ef;
      // actual EF only with direct technical link / PPA and evidence (CBAM-R Art. 7(4), p. 13;
      // Annex IV pt 6, p. 57; 2547 Art. 8(2),(5), p. 8-9)
      if (!"GRID".equals(src) && bool(n, "dokazi") && dec(n, "ef") != null) {
        ef = nonNegative(dec(n, "ef"), "ef");
        rs.put("factor_source", "USER");
      } else {
        if (!"GRID".equals(src)) {
          warn("CE_W_EL_NO_EVIDENCE", ctx("process_id", pr.id, "row_id", text(n, "row_id")));
        }
        // default grid EF of 2025/2621 Annex II (p. 2350-2353), fallback 'Other countries'
        SteelCountryService.GridEf g = countries.gridEf(country).orElseThrow(
            () -> new CementCalculationException("CE_E_FACTOR_RANGE", "grid EF"));
        ef = g.efPerMwh();
        rs.put("factor_source", g.source());
        rs.put("grid_country", g.country());
      }
      BigDecimal em = calc.indirectEmissions(mwh, ef);
      pr.elMwh = pr.elMwh.add(mwh, MC);
      rs.put("ef_used", ef);
      rs.put("em_t_co2", em);
      pr.rowSnapshots.add(rs);
      return em;
    }

    // ---------------------------------------------------------------- SEE / precursors

    /** SEE per functional unit of a process (spec §3.3(11)-(14)), recursive. */
    SeeResult see(String pid) {
      Proc pr = processes.get(pid);
      if (pr == null || !pr.valid) {
        return null;
      }
      if (pr.seeDone) {
        return seeCache.get(pid);
      }
      if (!onPath.add(pid)) {
        procError(pr, "CE_E_PRECURSOR_CYCLE", ctx("process_id", pid, "path",
            new ArrayList<>(onPath)));
        return null;
      }
      try {
        if (!pr.precursors.isEmpty() && !pr.covered.contains(CementCategory.CEMENT)) {
          // only CEMENT processes have precursors (G05a Table 2-2, p. 10)
          procError(pr, "CE_E_PRECURSOR_CATEGORY", ctx("process_id", pid, "reason",
              "precursor rows on a non-CEMENT process"));
          return null;
        }
        List<PrecursorContribution> list = new ArrayList<>();
        BigDecimal defaultEe = BigDecimal.ZERO;
        BigDecimal clinkerMi = BigDecimal.ZERO;
        boolean hasClinker = false;
        for (JsonNode n : pr.precursors) {
          Map<String, Object> ps = new LinkedHashMap<>();
          PrecursorContribution c = precursor(pr, n, ps);
          if (c == null) {
            pr.valid = false;
            return null;
          }
          // Equation 61: m_i = M_i / AL (2547 Annex III B, p. 72)
          BigDecimal mi = calc.specificMassConsumption(c.mass(), pr.al);
          ps.put("m_i", mi);
          ps.put("see_dir", c.seeDirect());
          ps.put("see_indir", c.seeIndirect());
          pr.precursorSnapshot.add(ps);
          if (Boolean.TRUE.equals(ps.get("is_default"))) {
            defaultEe = defaultEe.add(c.mass().multiply(c.seeDirect().add(c.seeIndirect()), MC),
                MC);
          }
          if (CementCategory.CEMENT_CLINKER.name().equals(ps.get("category"))) {
            hasClinker = true;
            clinkerMi = clinkerMi.add(mi, MC);
          }
          list.add(c);
        }
        if (!pr.joint && hasClinker && clinkerMi.compareTo(BigDecimal.ONE) < 0) {
          // app plausibility heuristic, not regulatory (spec §3.3(12))
          warn("CE_W_MI_BELOW_ONE", ctx("process_id", pid, "m_i", clinkerMi));
        }
        SeeResult s = calc.combine(pr.attrDir, pr.attrIndir, pr.al, list);
        BigDecimal denom = pr.al.multiply(s.specificEmbeddedEmissions(), MC);
        pr.defaultShare = denom.signum() == 0 ? BigDecimal.ZERO
            : defaultEe.divide(denom, MC).multiply(HUNDRED, MC);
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

    /** One precursor row (spec §3.3(12)); null after an error. */
    PrecursorContribution precursor(Proc pr, JsonNode n, Map<String, Object> ps) {
      String cn = text(n, "cn_code");
      String taric = text(n, "taric_code");
      BigDecimal mass = dec(n, "kolicina");
      ps.put("row_id", text(n, "row_id"));
      ps.put("cn_code", cn);
      ps.put("taric_code", taric);
      ps.put("mass_t", mass);
      Map<String, Object> c = ctx("process_id", pr.id, "cn", cn, "taric", taric, "row_id",
          text(n, "row_id"));
      CnValidation v = CementCnService.validate(cn, taric, mapping);
      if (!v.ok()) {
        procError(pr, v.errorCode(), c);
        return null;
      }
      CementCategory cat = v.rule().category();
      Optional<CementCategory> declared = CementCategory.fromCode(text(n, "kategorija"));
      boolean precursorCategory = cat == CementCategory.CEMENT_CLINKER
          || cat == CementCategory.CALCINED_CLAY;
      if (!precursorCategory || (declared.isPresent() && declared.get() != cat)) {
        procError(pr, "CE_E_PRECURSOR_CATEGORY", c);
        return null;
      }
      ps.put("category", cat.name());
      if (mass == null || mass.signum() <= 0) {
        procError(pr, "CE_E_QTY", c);
        return null;
      }
      String izvor = Optional.ofNullable(text(n, "izvor")).orElse("").toUpperCase();
      if ("INTERNAL_PROCESS".equals(izvor)) {
        String q = text(n, "izvorni_process_id");
        Proc src = q == null ? null : processes.get(q);
        if (src != null && onPath.contains(q)) {
          procError(pr, "CE_E_PRECURSOR_CYCLE", ctx("process_id", pr.id, "precursor_process", q));
          return null;
        }
        boolean srcOk = src != null && !src.joint && (src.category == CementCategory.CEMENT_CLINKER
            || src.category == CementCategory.CALCINED_CLAY) && src.outputs.contains(v.key());
        if (!srcOk) {
          procError(pr, "CE_E_PRECURSOR_SOURCE", ctx("process_id", pr.id, "precursor_process", q,
              "key", v.key()));
          return null;
        }
        SeeResult s = see(q);
        if (s == null) {
          if (pr.valid) {
            procError(pr, "CE_E_PROCESS_INVALID", ctx("process_id", pr.id, "precursor_process",
                q));
          }
          return null;
        }
        ps.put("source", "INTERNAL");
        ps.put("process_id", q);
        return new PrecursorContribution(mass, s.seeDirect(), s.seeIndirect());
      }
      if (!"PURCHASED".equals(izvor)) {
        procError(pr, "CE_E_PRECURSOR_SOURCE", ctx("process_id", pr.id, "izvor", izvor));
        return null;
      }
      boolean unknown = bool(n, "drzava_nepoznata");
      String country = text(n, "drzava");
      if (!unknown && countries.isZeroRatedOrigin(country)) {
        // EU / CBAM-R Annex III pt 1 origin -> SEE 0 (2547 Annex III B, p. 72)
        ps.put("source", "ZERO_EU_EXEMPT");
        ps.put("country", country);
        return new PrecursorContribution(mass, BigDecimal.ZERO, BigDecimal.ZERO);
      }
      boolean actual = "ACTUAL".equalsIgnoreCase(text(n, "podaci"));
      if (actual && bool(n, "verifikovano")) {
        // actual data only with a verification report (2547 Annex II A.1 pt 4-5, p. 27-28)
        BigDecimal sd = dec(n, "see_direktne");
        BigDecimal si = dec(n, "see_indirektne");
        if (sd == null || sd.signum() < 0 || si == null || si.signum() < 0) {
          procError(pr, "CE_E_PRECURSOR_ACTUAL_MISSING", c);
          return null;
        }
        ps.put("source", "VERIFIED_SUPPLIER");
        ps.put("country", country);
        return new PrecursorContribution(mass, sd, si);
      }
      if (actual) {
        warn("CE_W_PRECURSOR_UNVERIFIED", c);
      }
      // year of production of the complex good, never before 2026 (2547 Art. 13, p. 10;
      // G03 p. 116)
      int prodYear = SteelSector.parseYearValue(text(n, "godina_proizvodnje")).orElse(yearRep);
      int year = Math.max(SteelSector.FIRST_DEFINITIVE_YEAR, prodYear);
      DefaultResolution dr = lookupDefault(country, v.key(), year, unknown, c);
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

    // --------------------------------------------------------------- default values

    /**
     * Default value incl. mark-up (2026/1740 Annex I / Annex II) and the display split of spec
     * §3.2 step 5. OPEN QUESTION OQ-CE-7: Annex I indirect x (1 + m), rest direct; Annex IV has
     * no split -> the whole value is direct. Emits errors/warnings.
     */
    DefaultResolution lookupDefault(String country, String key, int year, boolean annexFour,
        Map<String, Object> context) {
      Optional<DefaultValueResult> r = annexFour
          ? defaultValues.getUnknownOriginPrecursorDefault(key, year)
          : defaultValues.getDefault(key, country, year);
      if (r.isEmpty()) {
        Map<String, Object> c = new LinkedHashMap<>(context);
        c.put("country", country);
        c.put("year", year);
        error("CE_E_DV_NOT_FOUND", c);
        return null;
      }
      DefaultValueResult dv = r.get();
      if (dv.fallbackUsed()) {
        Map<String, Object> c = new LinkedHashMap<>(context);
        c.put("country", country);
        c.put("code", key);
        warn("CE_W_DV_FALLBACK_OTHER", c);
      }
      int markup = CbamDefaultValueService.markupPct(year);
      BigDecimal factor = CementCalculationService.markupFactor(year);
      final BigDecimal indir = !annexFour && dv.indirect() != null
          ? dv.indirect().multiply(factor, MC) : BigDecimal.ZERO;
      DefaultResolution res = new DefaultResolution();
      res.result = dv;
      res.markup = markup;
      res.annexFour = annexFour;
      res.seeIndirect = indir;
      res.seeDirect = dv.valueForYear().subtract(indir, MC);
      return res;
    }

    // ------------------------------------------------------------------ helpers

    Proc processForOutput(String key) {
      return processes.values().stream().filter(p -> p.outputs.contains(key)).findFirst()
          .orElse(null);
    }

    BigDecimal balanceValue(JsonNode n, String key) {
      BigDecimal v = dec(n, key);
      if (v == null) {
        throw new CementCalculationException("CE_E_BALANCE_INCOMPLETE", key);
      }
      return v;
    }

    void deviation(Proc pr, BigDecimal table, BigDecimal user, String code) {
      if (table == null || user == null || table.signum() == 0) {
        return;
      }
      BigDecimal rel = user.subtract(table).abs().divide(table, MC);
      if (rel.compareTo(DEVIATION_LIMIT) > 0) {
        warn("CE_W_CC_DEVIATION", ctx("process_id", pr.id, "material", code, "table", table,
            "user", user));
      }
    }

    BigDecimal positive(BigDecimal v, String field) {
      if (v == null || v.signum() <= 0) {
        throw new CementCalculationException("CE_E_QTY", field);
      }
      return v;
    }

    BigDecimal nonNegative(BigDecimal v, String field) {
      if (v == null || v.signum() < 0) {
        throw new CementCalculationException("CE_E_FACTOR_RANGE", field);
      }
      return v;
    }

    BigDecimal fraction(BigDecimal v, BigDecimal dflt, String field) {
      BigDecimal x = v == null ? dflt : v;
      if (x.signum() <= 0 || x.compareTo(BigDecimal.ONE) > 0) {
        throw new CementCalculationException("CE_E_FACTOR_RANGE", field);
      }
      return x;
    }

    BigDecimal percent(BigDecimal v) {
      BigDecimal x = v == null ? BigDecimal.ZERO : v;
      if (x.signum() < 0 || x.compareTo(HUNDRED) > 0) {
        throw new CementCalculationException("CE_E_PERCENT_RANGE", "percent");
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
          warn("CE_W_ORPHAN_ROW", ctx("question", questionCode, "answer_id", a.getId(),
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

  /** Maps exceptions of the shared steel formulas to CE_ codes. */
  static String mapCode(RuntimeException e) {
    if (e instanceof CementCalculationException ce) {
      return ce.getCode();
    }
    if (e instanceof SteelCalculationException se) {
      String code = se.getCode();
      if ("IS_E_CC_RANGE".equals(code)) {
        return "CE_E_PERCENT_RANGE";
      }
      return code.startsWith("IS_E_") ? "CE_E_" + code.substring(5) : code;
    }
    return "CE_E_FACTOR_RANGE";
  }

  static boolean ckInRange(BigDecimal percent) {
    return percent.signum() > 0 && percent.compareTo(HUNDRED) <= 0;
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
    String taric;
    BigDecimal quantity;
    String origin;
    BigDecimal ckPercent;
  }

  /** Clinker content used for a product and where it came from. */
  private record Ck(BigDecimal value, String source) {
  }

  /** Resolved default value with the direct/indirect split. */
  private static final class DefaultResolution {
    DefaultValueResult result;
    int markup;
    boolean annexFour;
    BigDecimal seeDirect;
    BigDecimal seeIndirect;

    Map<String, Object> snapshot() {
      Map<String, Object> m = new LinkedHashMap<>();
      m.put("annex", annexFour ? "IV" : "I");
      m.put("table_country", result.country());
      m.put("matched_code", result.matchedCnCode());
      m.put("direct", result.direct());
      m.put("indirect", result.indirect());
      m.put("total", result.total());
      m.put("markup_pct", markup);
      m.put("year", result.year());
      m.put("value", result.valueForYear());
      m.put("see_dir_display", seeDirect);
      m.put("see_indir_display", seeIndirect);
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
    CementCategory category;
    boolean valid = true;
    boolean seeDone;
    final Set<CementCategory> covered = EnumSet.noneOf(CementCategory.class);
    final Set<String> outputs = new LinkedHashSet<>();
    final Map<String, BigDecimal> outputCk = new HashMap<>();
    final Set<String> keyMulti = new HashSet<>();
    BigDecimal al = BigDecimal.ZERO;
    BigDecimal alMass = BigDecimal.ZERO;
    BigDecimal emComb = BigDecimal.ZERO;
    BigDecimal emA = BigDecimal.ZERO;
    BigDecimal cliProd = BigDecimal.ZERO;
    BigDecimal emB = BigDecimal.ZERO;
    BigDecimal emCkd = BigDecimal.ZERO;
    BigDecimal dirEmStar = BigDecimal.ZERO;
    BigDecimal emhImp = BigDecimal.ZERO;
    BigDecimal emhExp = BigDecimal.ZERO;
    BigDecimal elProd = BigDecimal.ZERO;
    BigDecimal elMwh = BigDecimal.ZERO;
    BigDecimal attrDir = BigDecimal.ZERO;
    BigDecimal attrIndir = BigDecimal.ZERO;
    BigDecimal defaultShare = BigDecimal.ZERO;
    final List<JsonNode> fuels = new ArrayList<>();
    final List<JsonNode> materials = new ArrayList<>();
    final List<JsonNode> clinkerRows = new ArrayList<>();
    final List<JsonNode> ckdRows = new ArrayList<>();
    final List<JsonNode> heat = new ArrayList<>();
    final List<JsonNode> elProduced = new ArrayList<>();
    final List<JsonNode> electricity = new ArrayList<>();
    final List<JsonNode> precursors = new ArrayList<>();
    final List<Map<String, Object>> outputSnapshot = new ArrayList<>();
    final List<Map<String, Object>> rowSnapshots = new ArrayList<>();
    final List<Map<String, Object>> precursorSnapshot = new ArrayList<>();

    Map<String, Object> snapshot(String unit) {
      Map<String, Object> m = new LinkedHashMap<>();
      m.put("unit", unit);
      m.put("process_id", id);
      m.put("naziv", name);
      m.put("tip", joint ? "JOINT" : "SINGLE");
      m.put("kategorija", category == null ? null : category.name());
      m.put("obuhvacene_kategorije", covered.stream().map(Enum::name).toList());
      m.put("al_fu", al);
      m.put("al_mass", alMass);
      m.put("outputs", outputSnapshot);
      m.put("rows", rowSnapshots);
      m.put("precursors", precursorSnapshot);
      return m;
    }
  }
}
