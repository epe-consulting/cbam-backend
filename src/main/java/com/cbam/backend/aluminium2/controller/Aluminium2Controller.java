package com.cbam.backend.aluminium2.controller;

import com.cbam.backend.aluminium2.model.Al2DefaultValue;
import com.cbam.backend.aluminium2.model.PfcTechnology;
import com.cbam.backend.aluminium2.service.Al2CalculationException;
import com.cbam.backend.aluminium2.service.Al2CnService;
import com.cbam.backend.aluminium2.service.Al2CnService.CnValidation;
import com.cbam.backend.aluminium2.service.Al2CnService.Heading;
import com.cbam.backend.aluminium2.service.Al2CnService.Suggestion;
import com.cbam.backend.aluminium2.service.Al2DefaultValueService;
import com.cbam.backend.defaultvalue.service.CbamDefaultValueService;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Reference data endpoints of the Aluminium II wizard (docs/aluminium2-api-contract.md §3).
 * Validation errors are returned as HTTP 200 with {@code success:false}, like {@code /is} and
 * {@code /ce}.
 */
@RestController
@RequestMapping("/al2")
public class Aluminium2Controller {

  private final Al2CnService cnService;
  private final Al2DefaultValueService defaultValueService;

  /** Creates the controller. */
  public Aluminium2Controller(Al2CnService cnService,
      Al2DefaultValueService defaultValueService) {
    this.cnService = cnService;
    this.defaultValueService = defaultValueService;
  }

  /** The 14 headings with category and 8-digit suggestions (spec §2.1). */
  @GetMapping("/cn-mapping")
  @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
  public ResponseEntity<Map<String, Object>> cnMapping() {
    List<Map<String, Object>> rows = new ArrayList<>();
    for (Map.Entry<Heading, List<Suggestion>> e : cnService.mapping().entrySet()) {
      Heading h = e.getKey();
      Map<String, Object> m = new LinkedHashMap<>();
      m.put("heading", h.heading());
      m.put("headingDigits", h.digits());
      m.put("category", h.category().name());
      m.put("categoryLabel", h.category().label());
      m.put("description", h.description());
      m.put("complex", h.category().complex());
      List<Map<String, Object>> s = new ArrayList<>();
      for (Suggestion x : e.getValue()) {
        Map<String, Object> sm = new LinkedHashMap<>();
        sm.put("cnCode", x.cnCode());
        sm.put("cnDigits", x.cnDigits());
        sm.put("description", x.description());
        s.add(sm);
      }
      m.put("suggestions", s);
      rows.add(m);
    }
    Map<String, Object> body = ok();
    body.put("count", rows.size());
    body.put("rows", rows);
    body.put("excluded", Al2CnService.EXCLUDED);
    return ResponseEntity.ok(body);
  }

  /** Validates an 8-digit CN code against the Aluminium II scope. */
  @GetMapping("/cn-validate")
  @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
  public ResponseEntity<Map<String, Object>> cnValidate(@RequestParam("cn") String cn) {
    CnValidation v = cnService.validate(cn);
    if (!v.ok()) {
      return ResponseEntity.ok(fail(v.errorCode(), "CN " + cn + ": " + v.errorCode()));
    }
    Map<String, Object> body = ok();
    body.put("cnDigits", v.cnDigits());
    body.put("cnCode", Al2CnService.format(v.cnDigits()));
    body.put("heading", v.heading().heading());
    body.put("category", v.category().name());
    body.put("complex", v.category().complex());
    body.put("inSuggestionList", v.inSuggestionList());
    return ResponseEntity.ok(body);
  }

  /**
   * Default value (2026/1740 Annex I, or Annex II = new Annex IV of 2025/2621) with the computed
   * mark-up (spec §2.3.3).
   */
  @GetMapping("/default-value")
  @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
  public ResponseEntity<Map<String, Object>> defaultValue(@RequestParam("cn") String cn,
      @RequestParam(name = "country", required = false) String country,
      @RequestParam("year") int year,
      @RequestParam(name = "annex", defaultValue = "I") String annex) {
    // definitive period only (CBAM-R Art. 36; 2025/2547 Art. 7(1), p. 8; spec §1.5)
    if (year < CbamDefaultValueService.FIRST_DEFINITIVE_YEAR) {
      return ResponseEntity.ok(fail("AL2_E_PERIOD", "Year must be 2026 or later"));
    }
    CnValidation v = cnService.validate(cn);
    if (!v.ok()) {
      return ResponseEntity.ok(fail(v.errorCode(), "CN " + cn + ": " + v.errorCode()));
    }
    boolean annexFour = "IV".equalsIgnoreCase(annex);
    Al2DefaultValue dv;
    try {
      dv = defaultValueService.lookup(country, v.cnDigits(), year, annexFour);
    } catch (Al2CalculationException e) {
      return ResponseEntity.ok(fail(e.getCode(), e.getMessage()));
    }
    Map<String, Object> value = new LinkedHashMap<>();
    value.put("annex", dv.annex());
    value.put("requestedCode", dv.requestedCode());
    value.put("matchedCode", dv.matchedCode());
    value.put("requestedCountry", dv.requestedCountry());
    value.put("country", dv.tableCountry());
    value.put("fallbackUsed", dv.fallbackUsed());
    value.put("year", dv.year());
    value.put("total", dv.total());
    value.put("markupPct", dv.markupPct());
    value.put("valueForYear", dv.value());
    value.put("bmRoute", dv.route());
    value.put("dvcCorrection", dv.dvcCorrection());
    value.put("source", dv.source());
    List<Map<String, Object>> warnings = new ArrayList<>();
    for (String code : dv.warningCodes()) {
      Map<String, Object> w = new LinkedHashMap<>();
      w.put("code", code);
      w.put("severity", "WARNING");
      w.put("context", Map.of("cn", v.cnDigits(), "country", String.valueOf(country),
          "table_country", String.valueOf(dv.tableCountry())));
      warnings.add(w);
    }
    Map<String, Object> body = ok();
    body.put("value", value);
    body.put("warnings", warnings);
    return ResponseEntity.ok(body);
  }

  /**
   * PFC technology factors: Table 2 (slope) and Table 3 (overvoltage) of 2025/2547 Annex II B.7,
   * p. 46-47.
   */
  @GetMapping("/pfc-factors")
  @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
  public ResponseEntity<Map<String, Object>> pfcFactors() {
    List<Map<String, Object>> rows = new ArrayList<>();
    for (PfcTechnology t : PfcTechnology.values()) {
      Map<String, Object> m = new LinkedHashMap<>();
      m.put("technology", t.name());
      m.put("slopeSefCf4", t.slopeSefCf4());
      m.put("slopeFC2f6", t.slopeFC2f6());
      m.put("slopeSource", t.slopeSefCf4() == null
          ? "2025/2547 Annex II B.7.1 Table 2 footnote (1), p. 47: own measurements; "
              + "CWPB values if technically not feasible or unreasonable costs"
          : "2025/2547 Annex II B.7.1 Table 2, p. 46-47");
      m.put("slopeFallbackTechnology", t == PfcTechnology.PFPB_MW ? "CWPB" : null);
      m.put("overvoltageOvc", t.overvoltageOvc());
      m.put("overvoltageFC2f6", t.overvoltageFC2f6());
      m.put("overvoltageSource", t.overvoltageOvc() == null
          ? "not in 2025/2547 Annex II B.7.2 Table 3 (installation-specific factors required)"
          : "2025/2547 Annex II B.7.2 Table 3, p. 47");
      rows.add(m);
    }
    Map<String, Object> body = ok();
    body.put("count", rows.size());
    body.put("rows", rows);
    body.put("units", Map.of("slopeSefCf4", "(kg CF4/t Al)/(AE-min/cell-day)",
        "overvoltageOvc", "(kg CF4/t Al)/mV", "fC2f6", "t C2F6/t CF4"));
    return ResponseEntity.ok(body);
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
