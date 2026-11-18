package com.cbam.backend.cement.service;

import com.cbam.backend.cement.model.CementCategory;
import com.cbam.backend.cement.model.FunctionalUnit;
import com.cbam.backend.cn_code.persistence.entity.CnCode;
import com.cbam.backend.cn_code.repository.CnCodeRepository;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * CN / TARIC scope of the cement sector (docs/cement-implementation-spec.md §2.1).
 *
 * <p>Positive list = cn_codes rows with sector CEMENT (post/content/039; Regulation (EU) 2023/956
 * Annex I "Cement", consolidated p. 45; 2025/2547 Annex I pt 2 Table 1, p. 15). The declared CN
 * must equal one of the six 8-digit codes exactly. TARIC subdivisions are code constants: the
 * default values depend on them (Implementing Regulation (EU) 2026/1740 recitals 5-6, p. 1, and
 * its Annex I tables, e.g. p. 5; Guidance 05a Table 2-1 footnotes 3-5, p. 10).
 */
@Service
public class CementCnService {

  /** Value of cn_codes.sector and cbam_default_value.sector for cement (spec §0.3). */
  public static final String SECTOR = "CEMENT";

  /**
   * One TARIC subdivision, label as printed in the 2026/1740 tables (e.g. p. 5).
   *
   * @param taric code as printed, e.g. "2523 10 00 90"
   * @param taricDigits 10 digits
   * @param white white clinker/cement (true), other incl. grey (false), not applicable (null)
   * @param label description as printed in 2026/1740
   */
  public record TaricOption(String taric, String taricDigits, Boolean white, String label) {
  }

  /**
   * Code-side rule of one CN code (spec §2.1).
   *
   * @param cnDigits 8 digits
   * @param category aggregated goods category
   * @param functionalUnit functional unit (2547 Art. 4(5), p. 7)
   * @param taricOptions allowed TARIC codes; empty = no TARIC allowed
   * @param white white (true) / grey (false) for codes without TARIC; null if not applicable
   */
  public record CnRule(String cnDigits, CementCategory category, FunctionalUnit functionalUnit,
      List<TaricOption> taricOptions, Boolean white) {

    /** True when the declaration must carry a TARIC code. */
    public boolean taricRequired() {
      return !taricOptions.isEmpty();
    }

    /** Clinker content fixed to 1 for clinker itself (G03 §4.9.1.1, p. 105). */
    public boolean ckFixed() {
      return category == CementCategory.CEMENT_CLINKER;
    }

    /** True for 2523 21 00 / 2523 29 00 / 2523 90 00: CK of the good is used (Eq. 64, p. 73). */
    public boolean usesClinkerContent() {
      return functionalUnit == FunctionalUnit.CLINKER_CONTENT && !ckFixed();
    }
  }

  /**
   * Mapping row: DB description / sort order plus the code-side rule.
   *
   * @param cnCode code as stored, e.g. "2523 10 00"
   * @param cnDigits digits only
   * @param description base (English) description
   * @param sortOrder sort order
   * @param rule code-side rule
   */
  public record MappingRow(String cnCode, String cnDigits, String description, int sortOrder,
      CnRule rule) {
  }

  /**
   * Validation outcome; {@code errorCode} null when valid.
   *
   * @param errorCode CE_E_CN_FORMAT, CE_E_CN_NOT_CBAM_CEMENT, CE_E_CN_NOT_CALCINED,
   *     CE_E_TARIC_REQUIRED, CE_E_TARIC_INVALID or null
   * @param cnDigits normalised CN digits
   * @param taricDigits normalised TARIC digits (null when none)
   * @param row matched row (null on error)
   * @param taric matched TARIC option (null when the CN has none)
   */
  public record CnValidation(String errorCode, String cnDigits, String taricDigits,
      MappingRow row, TaricOption taric) {

    /** True when valid. */
    public boolean ok() {
      return errorCode == null;
    }

    /** Lookup key: the TARIC digits when the CN requires one, else the 8 CN digits. */
    public String key() {
      return taric != null ? taric.taricDigits() : cnDigits;
    }

    /** Key as printed (e.g. "2523 10 00 90" or "2523 29 00"). */
    public String keyPrinted() {
      return taric != null ? taric.taric() : row.cnCode();
    }

    /** White (true) / grey (false) / not applicable (null); spec §2.1. */
    public Boolean white() {
      return taric != null ? taric.white() : row.rule().white();
    }

    /** Rule of the matched row. */
    public CnRule rule() {
      return row.rule();
    }
  }

  /**
   * Code-side rules (spec §2.1). White/grey: 2523 10 00 10, 2523 21 00, 2523 90 00 10 white;
   * 2523 10 00 90, 2523 29 00, 2523 90 00 90 grey (2026/1740 table descriptions, e.g. p. 5;
   * G05a p. 10, p. 19). Labels as printed in 2026/1740 (e.g. p. 5).
   */
  public static final Map<String, CnRule> RULES;

  static {
    Map<String, CnRule> m = new LinkedHashMap<>();
    m.put("25070080", new CnRule("25070080", CementCategory.CALCINED_CLAY,
        FunctionalUnit.TONNE_GOOD,
        List.of(new TaricOption("2507 00 80 80", "2507008080", null, "Calcined clay")), null));
    m.put("25231000", new CnRule("25231000", CementCategory.CEMENT_CLINKER,
        FunctionalUnit.CLINKER_CONTENT,
        List.of(new TaricOption("2523 10 00 10", "2523100010", true, "White clinker"),
            new TaricOption("2523 10 00 90", "2523100090", false,
                "Other clinker including grey clinker")), null));
    m.put("25232100", new CnRule("25232100", CementCategory.CEMENT,
        FunctionalUnit.CLINKER_CONTENT, List.of(), true));
    m.put("25232900", new CnRule("25232900", CementCategory.CEMENT,
        FunctionalUnit.CLINKER_CONTENT, List.of(), false));
    m.put("25239000", new CnRule("25239000", CementCategory.CEMENT,
        FunctionalUnit.CLINKER_CONTENT,
        List.of(new TaricOption("2523 90 00 10", "2523900010", true, "White hydraulic cement"),
            new TaricOption("2523 90 00 90", "2523900090", false,
                "Other hydraulic cements including grey hydraulic cements")), null));
    m.put("25233000", new CnRule("25233000", CementCategory.ALUMINOUS_CEMENT,
        FunctionalUnit.TONNE_GOOD, List.of(), null));
    RULES = java.util.Collections.unmodifiableMap(m);
  }

  /** CN of calcined clay: a wrong TARIC means a non-calcined clay (CBAM-R Annex I M1, p. 45). */
  private static final String CALCINED_CLAY_CN = "25070080";

  private final CnCodeRepository cnCodeRepository;

  /** Creates the service. */
  public CementCnService(CnCodeRepository cnCodeRepository) {
    this.cnCodeRepository = cnCodeRepository;
  }

  /** Active cement cn_codes rows that have a code-side rule, in sort order. */
  @Transactional(readOnly = true)
  public List<MappingRow> mappingRows() {
    List<MappingRow> rows = new ArrayList<>();
    for (CnCode c : cnCodeRepository.findBySectorAndIsActiveTrueOrderBySortOrderAsc(SECTOR)) {
      String d = digits(c.getCnCode());
      CnRule rule = RULES.get(d);
      if (rule != null) {
        rows.add(new MappingRow(c.getCnCode(), d, c.getDescription(),
            c.getSortOrder() == null ? 0 : c.getSortOrder(), rule));
      }
    }
    return rows;
  }

  /** Validates CN (+ TARIC) against the cement scope. */
  @Transactional(readOnly = true)
  public CnValidation validate(String cn, String taric) {
    return validate(cn, taric, mappingRows());
  }

  /** Same as {@link #validate(String, String)} with preloaded mapping rows. */
  public static CnValidation validate(String cn, String taric, List<MappingRow> rows) {
    String d = digits(cn);
    String t = taric == null || taric.isBlank() ? null : digits(taric);
    if (!d.matches("\\d{8}") || (t != null && !t.matches("\\d{10}"))) {
      return new CnValidation("CE_E_CN_FORMAT", d, t, null, null);
    }
    Optional<MappingRow> row = rows.stream().filter(r -> r.cnDigits().equals(d)).findFirst();
    if (row.isEmpty()) {
      return new CnValidation("CE_E_CN_NOT_CBAM_CEMENT", d, t, null, null);
    }
    CnRule rule = row.get().rule();
    if (!rule.taricRequired()) {
      return t == null ? new CnValidation(null, d, null, row.get(), null)
          : new CnValidation("CE_E_TARIC_INVALID", d, t, null, null);
    }
    if (t == null) {
      return new CnValidation("CE_E_TARIC_REQUIRED", d, null, null, null);
    }
    Optional<TaricOption> opt = rule.taricOptions().stream()
        .filter(o -> o.taricDigits().equals(t)).findFirst();
    if (opt.isEmpty()) {
      String code = CALCINED_CLAY_CN.equals(d) && t.startsWith(d)
          ? "CE_E_CN_NOT_CALCINED" : "CE_E_TARIC_INVALID";
      return new CnValidation(code, d, t, null, null);
    }
    return new CnValidation(null, d, t, row.get(), opt.get());
  }

  /** Digits of a CN/TARIC code (spaces and dots removed). */
  public static String digits(String cn) {
    return cn == null ? "" : cn.replaceAll("[\\s.]", "");
  }
}
