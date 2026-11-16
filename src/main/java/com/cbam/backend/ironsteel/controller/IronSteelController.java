package com.cbam.backend.ironsteel.controller;

import com.cbam.backend.defaultvalue.service.CbamDefaultValueService;
import com.cbam.backend.defaultvalue.service.DefaultValueResult;
import com.cbam.backend.ironsteel.service.SteelCnService;
import com.cbam.backend.ironsteel.service.SteelCnService.CnValidation;
import com.cbam.backend.ironsteel.service.SteelCnService.MappingRow;
import com.cbam.backend.ironsteel.service.SteelCountryService;
import com.cbam.backend.standardfactor.persistence.entity.CbamStandardFactor;
import com.cbam.backend.standardfactor.repository.CbamStandardFactorRepository;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Reference data endpoints of the iron and steel wizard (docs/steel-api-contract.md §3).
 */
@RestController
@RequestMapping("/is")
public class IronSteelController {

  private final SteelCnService cnService;
  private final CbamDefaultValueService defaultValueService;
  private final SteelCountryService countryService;
  private final CbamStandardFactorRepository factorRepository;

  /** Creates the controller. */
  public IronSteelController(SteelCnService cnService, CbamDefaultValueService defaultValueService,
      SteelCountryService countryService, CbamStandardFactorRepository factorRepository) {
    this.cnService = cnService;
    this.defaultValueService = defaultValueService;
    this.countryService = countryService;
    this.factorRepository = factorRepository;
  }

  /** CN mapping rows (spec §2.1). */
  @GetMapping("/cn-mapping")
  @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
  public ResponseEntity<Map<String, Object>> cnMapping() {
    List<Map<String, Object>> rows = new ArrayList<>();
    for (MappingRow r : cnService.mappingRows()) {
      rows.add(mappingJson(r));
    }
    Map<String, Object> body = ok();
    body.put("count", rows.size());
    body.put("rows", rows);
    return ResponseEntity.ok(body);
  }

  /** Validates a CN code against the steel scope. */
  @GetMapping("/cn-validate")
  @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
  public ResponseEntity<Map<String, Object>> cnValidate(@RequestParam("cn") String cn,
      @RequestParam(name = "allowShort", defaultValue = "false") boolean allowShort) {
    CnValidation v = cnService.validate(cn, !allowShort);
    if (!v.ok()) {
      return ResponseEntity.ok(fail(v.errorCode(), "CN " + cn + ": " + v.errorCode()));
    }
    Map<String, Object> body = ok();
    body.putAll(mappingJson(v.row()));
    body.remove("cnCode");
    body.put("cnDigits", v.cnDigits());
    body.put("matchedCnCode", v.row().cnCode());
    return ResponseEntity.ok(body);
  }

  /** Default value lookup (2025/2621 Annex I or IV). */
  @GetMapping("/default-value")
  @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
  public ResponseEntity<Map<String, Object>> defaultValue(@RequestParam("cn") String cn,
      @RequestParam(name = "country", required = false) String country,
      @RequestParam("year") int year,
      @RequestParam(name = "annex", defaultValue = "I") String annex) {
    if (year < CbamDefaultValueService.FIRST_DEFINITIVE_YEAR) {
      return ResponseEntity.ok(fail("IS_E_PERIOD", "Year must be 2026 or later"));
    }
    Optional<DefaultValueResult> r;
    try {
      r = "IV".equalsIgnoreCase(annex)
          ? defaultValueService.getUnknownOriginPrecursorDefault(cn, year)
          : defaultValueService.getDefault(cn, country, year);
    } catch (IllegalArgumentException e) {
      return ResponseEntity.ok(fail("IS_E_CN_FORMAT", e.getMessage()));
    }
    if (r.isEmpty()) {
      return ResponseEntity.ok(fail("IS_E_DV_NOT_FOUND", "No default value"));
    }
    DefaultValueResult dv = r.get();
    Map<String, Object> value = new LinkedHashMap<>();
    value.put("requestedCnCode", dv.requestedCnCode());
    value.put("matchedCnCode", dv.matchedCnCode());
    value.put("requestedCountry", dv.requestedCountry());
    value.put("country", dv.country());
    value.put("fallbackUsed", dv.fallbackUsed());
    value.put("year", dv.year());
    value.put("direct", dv.direct());
    value.put("indirect", dv.indirect());
    value.put("total", dv.total());
    value.put("valueForYear", dv.valueForYear());
    value.put("markupPct", CbamDefaultValueService.markupPct(year));
    value.put("bmRoute", dv.bmRoute());
    value.put("source", dv.source());
    List<Map<String, Object>> warnings = new ArrayList<>();
    if (dv.fallbackUsed()) {
      Map<String, Object> w = new LinkedHashMap<>();
      w.put("code", "IS_W_DV_FALLBACK_OTHER");
      w.put("severity", "WARNING");
      w.put("message_bs",
          "Korištena je zadana vrijednost tabele 'Other countries and territories'.");
      w.put("context", Map.of("cn", cn, "country", String.valueOf(country)));
      warnings.add(w);
    }
    Map<String, Object> body = ok();
    body.put("value", value);
    body.put("warnings", warnings);
    return ResponseEntity.ok(body);
  }

  /** Standard factors of 2025/2547 Annex II G. */
  @GetMapping("/standard-factors")
  @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
  public ResponseEntity<Map<String, Object>> standardFactors(
      @RequestParam(name = "category", required = false) String category) {
    List<CbamStandardFactor> list = category == null || category.isBlank()
        ? factorRepository.findAllByOrderByCodeAsc()
        : factorRepository.findByCategoryOrderByCodeAsc(category.trim().toUpperCase());
    List<Map<String, Object>> rows = new ArrayList<>();
    for (CbamStandardFactor f : list) {
      Map<String, Object> m = new LinkedHashMap<>();
      m.put("code", f.getCode());
      m.put("wizardCode", f.getWizardCode());
      m.put("category", f.getCategory());
      m.put("description", f.getDescription());
      m.put("emissionFactor", f.getEmissionFactor());
      m.put("unit", f.getUnit());
      m.put("ncv", f.getNcv());
      m.put("ncvUnit", f.getNcvUnit());
      m.put("carbonContent", f.getCarbonContent());
      m.put("source", f.getSource());
      rows.add(m);
    }
    Map<String, Object> body = ok();
    body.put("count", rows.size());
    body.put("factors", rows);
    return ResponseEntity.ok(body);
  }

  /** Default grid EF (2025/2621 Annex II). */
  @GetMapping("/grid-ef")
  @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
  public ResponseEntity<Map<String, Object>> gridEf(
      @RequestParam(name = "country", required = false) String country) {
    Optional<SteelCountryService.GridEf> g = countryService.gridEf(country);
    if (g.isEmpty()) {
      return ResponseEntity.ok(fail("IS_E_DV_NOT_FOUND", "No grid EF"));
    }
    Map<String, Object> body = ok();
    body.put("country", g.get().country());
    body.put("requestedCountry", country);
    body.put("efTPerMwh", g.get().efPerMwh());
    body.put("fallbackUsed", g.get().fallbackUsed());
    body.put("source", g.get().source());
    return ResponseEntity.ok(body);
  }

  /** Countries and territories outside CBAM (CBAM-R Annex III pt 1). */
  @GetMapping("/exempt-origins")
  @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
  public ResponseEntity<Map<String, Object>> exemptOrigins() {
    Map<String, Object> body = ok();
    body.put("countries", countryService.exemptCountries());
    body.put("territories", SteelCountryService.EXEMPT_TERRITORIES);
    return ResponseEntity.ok(body);
  }

  private static Map<String, Object> mappingJson(MappingRow r) {
    Map<String, Object> m = new LinkedHashMap<>();
    m.put("cnCode", r.cnCode());
    m.put("cnDigits", r.cnDigits());
    m.put("category", r.category().name());
    m.put("categoryLabel", r.category().label());
    m.put("description", r.description());
    m.put("directOnly", r.category().directOnly());
    m.put("ambiguous", r.ambiguous());
    m.put("precursorOnly", r.precursorOnly());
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
