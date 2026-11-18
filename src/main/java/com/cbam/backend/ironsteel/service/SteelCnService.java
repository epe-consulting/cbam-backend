package com.cbam.backend.ironsteel.service;

import com.cbam.backend.cn_code.persistence.entity.CnCode;
import com.cbam.backend.cn_code.repository.CnCodeRepository;
import com.cbam.backend.ironsteel.model.SteelCategory;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * CN code scope and category mapping of the iron and steel sector. Positive list = cn_codes
 * rows with sector IRON_AND_STEEL (pre/033, 2025/2547 Annex I pt 2 Table 1); longest prefix
 * of the declared code wins.
 */
@Service
public class SteelCnService {

  /** Value of cn_codes.sector for the steel rows. */
  public static final String SECTOR = "IRON_AND_STEEL";

  /**
   * Codes excluded from chapter 72 by CBAM-R (consolidated) Annex I, p. 46 (7202 2, 7202 30 00,
   * 7202 50 00, 7202 70 00, 7202 80 00, 7202 91 00, 7202 92 00, 7202 93 00, 7202 99, 7204).
   */
  public static final List<String> EXCLUDED_PREFIXES = List.of("72022", "72023000", "72025000",
      "72027000", "72028000", "72029100", "72029200", "72029300", "720299", "7204");

  /** Hydrogen 2804 10 00 (2025/2547 Annex I pt 2 Table 1, p. 18): precursor only. */
  public static final String HYDROGEN_DIGITS = "28041000";

  /**
   * One mapping row (spec §2.1).
   *
   * @param cnCode code as printed
   * @param cnDigits digits only
   * @param category category
   * @param description description
   * @param sortOrder order
   */
  public record MappingRow(String cnCode, String cnDigits, SteelCategory category,
      String description, int sortOrder) {

    /** True for 7205 (pig iron or iron/steel products, Table 1 p. 15-16). */
    public boolean ambiguous() {
      return cnDigits.startsWith("7205");
    }

    /** True for hydrogen (not a declared steel good). */
    public boolean precursorOnly() {
      return category == SteelCategory.HYDROGEN;
    }
  }

  /**
   * Validation outcome; {@code errorCode} null when valid.
   *
   * @param errorCode one of IS_E_CN_FORMAT, IS_E_CN_EXCLUDED, IS_E_CN_NOT_CBAM_STEEL or null
   * @param cnDigits normalised digits
   * @param row matched mapping row (null on error)
   */
  public record CnValidation(String errorCode, String cnDigits, MappingRow row) {

    /** True when valid. */
    public boolean ok() {
      return errorCode == null;
    }
  }

  private final CnCodeRepository cnCodeRepository;

  /** Creates the service. */
  public SteelCnService(CnCodeRepository cnCodeRepository) {
    this.cnCodeRepository = cnCodeRepository;
  }

  /** All mapping rows: steel cn_codes rows plus the hydrogen precursor row. */
  @Transactional(readOnly = true)
  public List<MappingRow> mappingRows() {
    List<MappingRow> rows = new ArrayList<>();
    for (CnCode c : cnCodeRepository.findBySectorAndIsActiveTrueOrderBySortOrderAsc(SECTOR)) {
      SteelCategory.fromLabel(c.getAggregatedGoodsCategory()).ifPresent(cat -> rows.add(
          new MappingRow(c.getCnCode(), digits(c.getCnCode()), cat, c.getDescription(),
              c.getSortOrder() == null ? 0 : c.getSortOrder())));
    }
    rows.add(new MappingRow("2804 10 00", HYDROGEN_DIGITS, SteelCategory.HYDROGEN, "Hydrogen",
        999));
    return rows;
  }

  /**
   * Validates a CN code against the steel scope.
   *
   * <p>Since 2026-11-18 (user decision) declared goods and process outputs may use 4 to 8 digits,
   * like the headings of CBAM-R Annex I (p.46–48); whether a short code is precise enough for a
   * default value is checked separately ({@code CbamDefaultValueService#isTooShort}).
   *
   * @param cn code with or without spaces
   * @param declared true for declared goods and process outputs (kept for callers; same format)
   */
  @Transactional(readOnly = true)
  public CnValidation validate(String cn, boolean declared) {
    return validate(cn, declared, mappingRows());
  }

  /** Same as {@link #validate(String, boolean)} with preloaded mapping rows. */
  public static CnValidation validate(String cn, boolean declared,
      List<MappingRow> rows) {
    String d = digits(cn);
    boolean formatOk = d.matches("\\d{4,8}");
    if (!formatOk) {
      return new CnValidation("IS_E_CN_FORMAT", d, null);
    }
    if (EXCLUDED_PREFIXES.stream().anyMatch(d::startsWith)) {
      return new CnValidation("IS_E_CN_EXCLUDED", d, null);
    }
    Optional<MappingRow> best = rows.stream().filter(r -> d.startsWith(r.cnDigits()))
        .max(Comparator.comparingInt(r -> r.cnDigits().length()));
    return best.map(r -> new CnValidation(null, d, r))
        .orElseGet(() -> new CnValidation("IS_E_CN_NOT_CBAM_STEEL", d, null));
  }

  /** Digits of a CN code (spaces and dots removed). */
  public static String digits(String cn) {
    return cn == null ? "" : cn.replaceAll("[\\s.]", "");
  }
}
