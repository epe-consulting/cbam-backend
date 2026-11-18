package com.cbam.backend.cement.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cbam.backend.cement.CementFixtures;
import com.cbam.backend.cement.model.CementCategory;
import com.cbam.backend.cement.model.FunctionalUnit;
import com.cbam.backend.cement.service.CementCnService.CnValidation;
import com.cbam.backend.cement.service.CementCnService.MappingRow;
import java.util.List;
import org.junit.jupiter.api.Test;

/** CN / TARIC rules of spec §2.1 and §7 against seed post/content/039. */
class CementCnServiceTest {

  private final CementCnService service = CementFixtures.cnService();
  private final List<MappingRow> rows = service.mappingRows();

  private CnValidation check(String cn, String taric) {
    return CementCnService.validate(cn, taric, rows);
  }

  @Test
  void seedHasTheSixAnnexOneCodes() {
    assertEquals(List.of("25070080", "25231000", "25232100", "25232900", "25239000", "25233000"),
        rows.stream().map(MappingRow::cnDigits).toList());
    // seeded aggregated goods category equals the code-side category
    CementFixtures.lines("db/changelog/post/content/039-cn-codes-cement.sql").stream()
        .filter(l -> l.trim().startsWith("('25")).filter(l -> l.contains("'CEMENT'"))
        .forEach(l -> {
          String digits = l.trim().substring(2, 12).replace(" ", "");
          String label = l.substring(l.lastIndexOf(", '") + 3, l.lastIndexOf("')"));
          assertEquals(CementCnService.RULES.get(digits).category(),
              CementCategory.fromLabel(label).orElseThrow(), l);
        });
  }

  @Test
  void validCodesAndDerivedFlags() {
    CnValidation c = check("2523 29 00", "");
    assertTrue(c.ok());
    assertEquals("25232900", c.key());
    assertEquals(Boolean.FALSE, c.white());
    assertEquals(FunctionalUnit.CLINKER_CONTENT, c.rule().functionalUnit());
    assertTrue(c.rule().usesClinkerContent());
    assertTrue(c.rule().category().complex());

    CnValidation k = check("2523 10 00", "2523 10 00 90");
    assertTrue(k.ok());
    assertEquals("2523100090", k.key());
    assertEquals("2523 10 00 90", k.keyPrinted());
    assertEquals(Boolean.FALSE, k.white());
    assertTrue(k.rule().ckFixed());
    assertFalse(k.rule().usesClinkerContent());
    assertEquals(Boolean.TRUE, check("2523 10 00", "2523100010").white());
    assertEquals(Boolean.TRUE, check("25232100", null).white());
    assertEquals(Boolean.TRUE, check("2523 90 00", "2523 90 00 10").white());

    CnValidation clay = check("2507 00 80", "2507 00 80 80");
    assertTrue(clay.ok());
    assertEquals(FunctionalUnit.TONNE_GOOD, clay.rule().functionalUnit());
    assertNull(clay.white());
    CnValidation alu = check("2523 30 00", null);
    assertEquals(CementCategory.ALUMINOUS_CEMENT, alu.rule().category());
    assertFalse(alu.rule().category().complex());
  }

  @Test
  void t10_errors() {
    assertEquals("CE_E_CN_NOT_CBAM_CEMENT", check("2523 90 10", null).errorCode());     // T10(a)
    assertEquals("CE_E_CN_NOT_CALCINED", check("2507 00 80", "2507 00 80 10").errorCode()); // T10b
    assertEquals("CE_E_TARIC_REQUIRED", check("2523 10 00", "").errorCode());           // T5(m)
    assertEquals("CE_E_TARIC_REQUIRED", check("2507 00 80", null).errorCode());
    assertEquals("CE_E_TARIC_INVALID", check("2523 10 00", "2523 10 00 50").errorCode());
    assertEquals("CE_E_TARIC_INVALID", check("2523 29 00", "2523 29 00 00").errorCode());
    assertEquals("CE_E_TARIC_INVALID", check("2523 90 00", "2523 10 00 90").errorCode());
    assertEquals("CE_E_CN_FORMAT", check("2523", null).errorCode());
    assertEquals("CE_E_CN_FORMAT", check("2523 10 00", "2523 10").errorCode());
    assertEquals("CE_E_CN_NOT_CBAM_CEMENT", check("2507 00 20", null).errorCode());
  }
}
