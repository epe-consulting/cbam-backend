package com.cbam.backend.ironsteel.controller;

import com.cbam.backend.common.i18n.NameTranslationService;
import com.cbam.backend.common.i18n.SupportedLanguages;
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
 * Reference data endpoints of the iron and steel wizard (docs/steel-api-contract.md §3).
 */
@RestController
@RequestMapping("/is")
public class IronSteelController {

  private final SteelCnService cnService;
  private final CbamDefaultValueService defaultValueService;
  private final SteelCountryService countryService;
  private final CbamStandardFactorRepository factorRepository;
  private final NameTranslationService names;

  /**
   * Bosnian name of the hydrogen precursor row, which is not a cn_codes row (SteelCnService).
   * Same word as the product category HYDROGEN (post/content/034).
   */
  private static final Map<String, String> HYDROGEN_NAME = Map.of("bs", "Vodik", "tr", "Hidrojen");

  /** Creates the controller. */
  public IronSteelController(SteelCnService cnService, CbamDefaultValueService defaultValueService,
      SteelCountryService countryService, CbamStandardFactorRepository factorRepository,
      NameTranslationService names) {
    this.cnService = cnService;
    this.defaultValueService = defaultValueService;
    this.countryService = countryService;
    this.factorRepository = factorRepository;
    this.names = names;
  }

  /** CN mapping rows (spec §2.1). */
  @GetMapping("/cn-mapping")
  @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
  public ResponseEntity<Map<String, Object>> cnMapping(Locale locale) {
    // description in the request language (cn_code_translation, pre/039); other fields unchanged
    String lang = SupportedLanguages.of(locale);
    Map<String, String> descriptions = names.cnCodeDescriptionsByCode(lang);
    List<Map<String, Object>> rows = new ArrayList<>();
    for (MappingRow r : cnService.mappingRows()) {
      Map<String, Object> m = mappingJson(r);
      localizeDescription(m, r.cnCode(), lang, descriptions);
      String sector = sectorOf(r.cnDigits());
      m.put("dvSpecific", !defaultValueService.isTooShort(r.cnDigits(), sector));
      // Rows below the heading as printed in 2025/2621 Annex I (English, as in the regulation).
      List<Map<String, Object>> subs = new ArrayList<>();
      if (!r.precursorOnly()) {
        for (CbamDefaultValueService.SubCode s : defaultValueService.subCodes(r.cnDigits(), sector)) {
          Map<String, Object> sm = new LinkedHashMap<>();
          sm.put("cnCode", s.cnCode());
          sm.put("cnDigits", s.cnDigits());
          sm.put("description", s.description());
          sm.put("dvSpecific", !defaultValueService.isTooShort(s.cnDigits(), sector));
          subs.add(sm);
        }
      }
      m.put("subCodes", subs);
      rows.add(m);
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
      @RequestParam(name = "allowShort", defaultValue = "false") boolean allowShort, Locale locale) {
    CnValidation v = cnService.validate(cn, !allowShort);
    if (!v.ok()) {
      return ResponseEntity.ok(fail(v.errorCode(), "CN " + cn + ": " + v.errorCode()));
    }
    boolean dvSpecific = !defaultValueService.isTooShort(v.cnDigits(), sectorOf(v.cnDigits()));
    if (!allowShort && !dvSpecific) {
      // Declared goods / process outputs: the code must pick one 2025/2621 Annex I value.
      return ResponseEntity.ok(fail("IS_E_CN_TOO_SHORT", "CN " + cn
          + ": default values differ below this code, a more precise code is needed"));
    }
    Map<String, Object> body = ok();
    body.put("dvSpecific", dvSpecific);
    body.putAll(mappingJson(v.row()));
    localizeDescription(body, v.row().cnCode(), SupportedLanguages.of(locale),
        names.cnCodeDescriptionsByCode(SupportedLanguages.of(locale)));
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
      @RequestParam(name = "category", required = false) String category, Locale locale) {
    List<CbamStandardFactor> list = category == null || category.isBlank()
        ? factorRepository.findAllByOrderByCodeAsc()
        : factorRepository.findByCategoryOrderByCodeAsc(category.trim().toUpperCase());
    // description in the request language (cbam_standard_factor_translation, pre/039)
    Map<Long, String> descriptions = names.standardFactorDescriptions(
        NameTranslationService.ids(list, CbamStandardFactor::getId), SupportedLanguages.of(locale));
    List<Map<String, Object>> rows = new ArrayList<>();
    for (CbamStandardFactor f : list) {
      Map<String, Object> m = new LinkedHashMap<>();
      m.put("code", f.getCode());
      m.put("wizardCode", f.getWizardCode());
      m.put("category", f.getCategory());
      m.put("description", NameTranslationService.pick(descriptions, f.getId(), f.getDescription()));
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

  /** Replaces "description" with the translation for the CN code, if there is one. */
  private static void localizeDescription(Map<String, Object> m, String cnCode, String lang,
      Map<String, String> descriptions) {
    String translated = descriptions.get(cnCode);
    if (translated == null && "2804 10 00".equals(cnCode)) {
      translated = HYDROGEN_NAME.get(lang);
    }
    if (translated != null && !translated.isBlank()) {
      m.put("description", translated);
    }
  }

  /** cbam_default_value.sector of a steel-mapping code (hydrogen precursor has its own rows). */
  private static String sectorOf(String digits) {
    return digits.startsWith(SteelCnService.HYDROGEN_DIGITS) ? "HYDROGEN" : SteelCnService.SECTOR;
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
