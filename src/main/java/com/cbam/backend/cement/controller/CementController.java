package com.cbam.backend.cement.controller;

import com.cbam.backend.cement.service.CementCalculationService;
import com.cbam.backend.cement.service.CementCnService;
import com.cbam.backend.cement.service.CementCnService.CnValidation;
import com.cbam.backend.cement.service.CementCnService.MappingRow;
import com.cbam.backend.cement.service.CementCnService.TaricOption;
import com.cbam.backend.common.i18n.NameTranslationService;
import com.cbam.backend.common.i18n.SupportedLanguages;
import com.cbam.backend.defaultvalue.service.CbamDefaultValueService;
import com.cbam.backend.defaultvalue.service.DefaultValueResult;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Reference data endpoints of the cement wizard (docs/cement-api-contract.md §3). Errors are
 * returned as HTTP 200 with {@code success:false}, like {@code /is}.
 */
@RestController
@RequestMapping("/ce")
public class CementController {

  private static final MathContext MC = new MathContext(20, RoundingMode.HALF_UP);

  private final CementCnService cnService;
  private final CbamDefaultValueService defaultValueService;
  private final NameTranslationService names;

  /** Creates the controller. */
  public CementController(CementCnService cnService, CbamDefaultValueService defaultValueService,
      NameTranslationService names) {
    this.cnService = cnService;
    this.defaultValueService = defaultValueService;
    this.names = names;
  }

  /** CN mapping rows with TARIC options (spec §2.1). */
  @GetMapping("/cn-mapping")
  @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
  public ResponseEntity<Map<String, Object>> cnMapping(Locale locale) {
    Map<String, String> descriptions =
        names.cnCodeDescriptionsByCode(SupportedLanguages.of(locale));
    List<Map<String, Object>> rows = new ArrayList<>();
    for (MappingRow r : cnService.mappingRows()) {
      rows.add(mappingJson(r, descriptions));
    }
    Map<String, Object> body = ok();
    body.put("count", rows.size());
    body.put("rows", rows);
    return ResponseEntity.ok(body);
  }

  /** Validates CN + TARIC against the cement scope. */
  @GetMapping("/cn-validate")
  @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
  public ResponseEntity<Map<String, Object>> cnValidate(@RequestParam("cn") String cn,
      @RequestParam(name = "taric", required = false) String taric) {
    CnValidation v = cnService.validate(cn, taric);
    if (!v.ok()) {
      return ResponseEntity.ok(fail(v.errorCode(), "CN " + cn + " / TARIC " + taric + ": "
          + v.errorCode()));
    }
    Map<String, Object> body = ok();
    body.put("cnDigits", v.cnDigits());
    body.put("taricDigits", v.taricDigits());
    body.put("key", v.key());
    body.put("category", v.rule().category().name());
    body.put("functionalUnit", v.rule().functionalUnit().name());
    body.put("white", v.white());
    body.put("complex", v.rule().category().complex());
    return ResponseEntity.ok(body);
  }

  /**
   * Default value lookup (2026/1740 Annex I, or Annex II = new Annex IV of 2025/2621).
   * {@code code} is the TARIC (when the CN requires one) or the 8-digit CN.
   */
  @GetMapping("/default-value")
  @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
  public ResponseEntity<Map<String, Object>> defaultValue(
      @RequestParam(name = "code", required = false) String code,
      @RequestParam(name = "cn", required = false) String cn,
      @RequestParam(name = "country", required = false) String country,
      @RequestParam("year") int year,
      @RequestParam(name = "annex", defaultValue = "I") String annex) {
    String requested = code != null && !code.isBlank() ? code : cn;
    if (year < CbamDefaultValueService.FIRST_DEFINITIVE_YEAR) {
      return ResponseEntity.ok(fail("CE_E_PERIOD", "Year must be 2026 or later"));
    }
    String digits = CementCnService.digits(requested);
    if (!digits.matches("\\d{8}|\\d{10}")) {
      return ResponseEntity.ok(fail("CE_E_CN_FORMAT", "code must have 8 or 10 digits"));
    }
    CnValidation v = digits.length() == 10
        ? cnService.validate(digits.substring(0, 8), digits)
        : cnService.validate(digits, null);
    if (!v.ok()) {
      return ResponseEntity.ok(fail(v.errorCode(), "code " + requested + ": " + v.errorCode()));
    }
    boolean annexFour = "IV".equalsIgnoreCase(annex);
    Optional<DefaultValueResult> r = annexFour
        ? defaultValueService.getUnknownOriginPrecursorDefault(v.key(), year)
        : defaultValueService.getDefault(v.key(), country, year);
    if (r.isEmpty()) {
      return ResponseEntity.ok(fail("CE_E_DV_NOT_FOUND", "No default value"));
    }
    DefaultValueResult dv = r.get();
    // display split (spec §3.2 step 5, OPEN QUESTION OQ-CE-7): indirect x (1 + m), rest direct;
    // Annex IV has no split -> whole value direct
    BigDecimal factor = CementCalculationService.markupFactor(year);
    BigDecimal indir = !annexFour && dv.indirect() != null
        ? dv.indirect().multiply(factor, MC) : BigDecimal.ZERO;
    Map<String, Object> value = new LinkedHashMap<>();
    value.put("requestedCode", requested);
    value.put("matchedCode", dv.matchedCnCode());
    value.put("requestedCountry", country);
    value.put("country", dv.country());
    value.put("fallbackUsed", dv.fallbackUsed());
    value.put("year", dv.year());
    value.put("direct", dv.direct());
    value.put("indirect", dv.indirect());
    value.put("total", dv.total());
    value.put("valueForYear", dv.valueForYear());
    value.put("markupPct", CbamDefaultValueService.markupPct(year));
    value.put("seeDirectDisplay", dv.valueForYear().subtract(indir, MC));
    value.put("seeIndirectDisplay", indir);
    value.put("bmRoute", dv.bmRoute());
    value.put("source", dv.source());
    List<Map<String, Object>> warnings = new ArrayList<>();
    if (dv.fallbackUsed()) {
      Map<String, Object> w = new LinkedHashMap<>();
      w.put("code", "CE_W_DV_FALLBACK_OTHER");
      w.put("severity", "WARNING");
      w.put("message_bs",
          "Korištena je zadana vrijednost tabele 'Other countries and territories'.");
      w.put("context", Map.of("code", requested, "country", String.valueOf(country)));
      warnings.add(w);
    }
    Map<String, Object> body = ok();
    body.put("value", value);
    body.put("warnings", warnings);
    return ResponseEntity.ok(body);
  }

  private static Map<String, Object> mappingJson(MappingRow r, Map<String, String> descriptions) {
    Map<String, Object> m = new LinkedHashMap<>();
    m.put("cnCode", r.cnCode());
    m.put("cnDigits", r.cnDigits());
    m.put("category", r.rule().category().name());
    m.put("categoryLabel", r.rule().category().label());
    String translated = descriptions.get(r.cnCode());
    m.put("description", translated == null || translated.isBlank() ? r.description()
        : translated);
    m.put("functionalUnit", r.rule().functionalUnit().name());
    m.put("complex", r.rule().category().complex());
    m.put("ckFixed", r.rule().ckFixed() ? BigDecimal.ONE : null);
    m.put("usesClinkerContent", r.rule().usesClinkerContent());
    m.put("taricRequired", r.rule().taricRequired());
    List<Map<String, Object>> options = new ArrayList<>();
    for (TaricOption o : r.rule().taricOptions()) {
      Map<String, Object> t = new LinkedHashMap<>();
      t.put("taric", o.taric());
      t.put("taricDigits", o.taricDigits());
      t.put("white", o.white());
      t.put("label", o.label());
      options.add(t);
    }
    m.put("taricOptions", options);
    m.put("white", r.rule().white());
    m.put("sortOrder", r.sortOrder());
    return m;
  }

  private static Map<String, Object> ok() {
    Map<String, Object> m = new LinkedHashMap<>();
    m.put("success", true);
    return m;
  }

  private static Map<String, Object> fail(String code, String message) {
    Map<String, Object> m = new LinkedHashMap<>();
    m.put("success", false);
    m.put("errorCode", code);
    m.put("message", message);
    return m;
  }
}
