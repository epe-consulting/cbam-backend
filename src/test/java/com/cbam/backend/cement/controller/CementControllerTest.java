package com.cbam.backend.cement.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.cbam.backend.cement.CementFixtures;
import com.cbam.backend.common.i18n.NameTranslationService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Reference endpoints /ce/* (docs/cement-api-contract.md §3) on the seed data. */
class CementControllerTest {

  private final CementController controller;

  CementControllerTest() {
    NameTranslationService names = mock(NameTranslationService.class);
    when(names.cnCodeDescriptionsByCode(anyString())).thenReturn(Map.of("2523 10 00",
        "Cementni klinker"));
    controller = new CementController(CementFixtures.cnService(),
        CementFixtures.defaultValueService(), names);
  }

  @Test
  @SuppressWarnings("unchecked")
  void cnMapping() {
    Map<String, Object> body = controller.cnMapping(Locale.forLanguageTag("bs")).getBody();
    assertEquals(6, body.get("count"));
    Map<String, Object> clinker = ((List<Map<String, Object>>) body.get("rows")).get(1);
    assertEquals("2523 10 00", clinker.get("cnCode"));
    assertEquals("CEMENT_CLINKER", clinker.get("category"));
    assertEquals("Cementni klinker", clinker.get("description"));
    assertEquals("CLINKER_CONTENT", clinker.get("functionalUnit"));
    assertEquals(true, clinker.get("taricRequired"));
    assertEquals(2, ((List<?>) clinker.get("taricOptions")).size());
    assertEquals(202, clinker.get("sortOrder"));
  }

  @Test
  void cnValidate() {
    Map<String, Object> ok = controller.cnValidate("2523 90 00", "2523 90 00 90").getBody();
    assertEquals(true, ok.get("success"));
    assertEquals("2523900090", ok.get("key"));
    assertEquals(false, ok.get("white"));
    assertEquals(true, ok.get("complex"));
    assertEquals("CE_E_TARIC_REQUIRED",
        controller.cnValidate("2523 10 00", null).getBody().get("errorCode"));
    assertEquals("CE_E_CN_NOT_CALCINED",
        controller.cnValidate("2507 00 80", "2507 00 80 10").getBody().get("errorCode"));
  }

  @Test
  @SuppressWarnings("unchecked")
  void defaultValue() {
    Map<String, Object> body = controller.defaultValue("2523100090", null,
        "Bosnia and Herzegovina", 2026, "I").getBody();
    Map<String, Object> v = (Map<String, Object>) body.get("value");
    assertEquals(0, new BigDecimal("1.012").compareTo((BigDecimal) v.get("valueForYear")));
    assertEquals(0, new BigDecimal("0.066").compareTo((BigDecimal) v.get("seeIndirectDisplay")));
    assertEquals(0, new BigDecimal("0.946").compareTo((BigDecimal) v.get("seeDirectDisplay")));
    assertEquals("(A)", v.get("bmRoute"));
    assertEquals(10, v.get("markupPct"));
    assertTrue(((List<?>) body.get("warnings")).isEmpty());

    Map<String, Object> fb = controller.defaultValue(null, "2523 21 00",
        "Bosnia and Herzegovina", 2026, "I").getBody();
    assertEquals(true, ((Map<String, Object>) fb.get("value")).get("fallbackUsed"));
    assertEquals(1, ((List<?>) fb.get("warnings")).size());

    Map<String, Object> a4 = controller.defaultValue("2523 10 00 90", null, null, 2026, "IV")
        .getBody();
    Map<String, Object> v4 = (Map<String, Object>) a4.get("value");
    assertEquals(0, new BigDecimal("1.584").compareTo((BigDecimal) v4.get("valueForYear")));
    assertEquals(0, BigDecimal.ZERO.compareTo((BigDecimal) v4.get("seeIndirectDisplay")));

    assertEquals("CE_E_TARIC_REQUIRED", controller.defaultValue("25231000", null,
        "Bosnia and Herzegovina", 2026, "I").getBody().get("errorCode"));
    assertEquals("CE_E_PERIOD", controller.defaultValue("25232900", null, "Serbia", 2025, "I")
        .getBody().get("errorCode"));
    assertEquals("CE_E_CN_FORMAT", controller.defaultValue("2523", null, "Serbia", 2026, "I")
        .getBody().get("errorCode"));
  }
}
