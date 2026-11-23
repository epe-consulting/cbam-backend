package com.cbam.backend.aluminium2.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.cbam.backend.aluminium2.Al2Fixtures;
import com.cbam.backend.aluminium2.service.Al2CnService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Endpoint bodies of docs/aluminium2-api-contract.md §3 (called directly, no MVC context). */
class Aluminium2ControllerTest {

  private final Aluminium2Controller c =
      new Aluminium2Controller(new Al2CnService(), Al2Fixtures.defaultValueService());

  @Test
  @SuppressWarnings("unchecked")
  void cnMapping() {
    Map<String, Object> b = c.cnMapping().getBody();
    assertEquals(true, b.get("success"));
    assertEquals(14, b.get("count"));
    assertEquals(List.of("7602", "7615"), b.get("excluded"));
    Map<String, Object> first = ((List<Map<String, Object>>) b.get("rows")).get(0);
    assertEquals("7601", first.get("heading"));
    assertEquals("UNWROUGHT_ALUMINIUM", first.get("category"));
    assertEquals(false, first.get("complex"));
    assertEquals(5, ((List<?>) first.get("suggestions")).size());
  }

  @Test
  void cnValidate() {
    Map<String, Object> ok = c.cnValidate("7606 11 99").getBody();
    assertEquals(true, ok.get("success"));
    assertEquals("76061199", ok.get("cnDigits"));
    assertEquals("ALUMINIUM_PRODUCTS", ok.get("category"));
    assertEquals(true, ok.get("inSuggestionList"));
    assertEquals("AL2_E_CN_EXCLUDED", c.cnValidate("7615 10 10").getBody().get("errorCode"));
    assertEquals("AL2_E_CN_FORMAT", c.cnValidate("7606").getBody().get("errorCode"));
  }

  @Test
  @SuppressWarnings("unchecked")
  void defaultValue_specExample() {
    Map<String, Object> b = c.defaultValue("76061199", "Bosnia and Herzegovina", 2026, "I")
        .getBody();
    assertEquals(true, b.get("success"));
    Map<String, Object> v = (Map<String, Object>) b.get("value");
    assertEquals("7606", v.get("matchedCode"));
    assertEquals(0, new BigDecimal("4.532").compareTo((BigDecimal) v.get("total")));
    assertEquals(0, new BigDecimal("4.9852").compareTo((BigDecimal) v.get("valueForYear")));
    assertEquals(10, v.get("markupPct"));
    assertEquals("(K)", v.get("bmRoute"));
    assertEquals(false, v.get("dvcCorrection"));
    assertEquals("AL2_E_PERIOD",
        c.defaultValue("76061199", "Serbia", 2025, "I").getBody().get("errorCode"));
    Map<String, Object> f = c.defaultValue("76012080", "Albania", 2026, "I").getBody();
    assertEquals(true, ((Map<String, Object>) f.get("value")).get("fallbackUsed"));
    assertEquals("AL2_W_DV_FALLBACK_OTHER",
        ((List<Map<String, Object>>) f.get("warnings")).get(0).get("code"));
  }

  @Test
  void pfcFactors() {
    Map<String, Object> b = c.pfcFactors().getBody();
    assertEquals(7, b.get("count"));
  }
}
