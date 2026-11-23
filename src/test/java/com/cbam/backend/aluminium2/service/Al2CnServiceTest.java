package com.cbam.backend.aluminium2.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cbam.backend.aluminium2.model.Al2Category;
import com.cbam.backend.aluminium2.service.Al2CnService.CnValidation;
import org.junit.jupiter.api.Test;

/** CN scope (spec §1.1, §2.1; Appendix A T2 n-p). */
class Al2CnServiceTest {

  private final Al2CnService service = new Al2CnService();

  @Test
  void fourteenHeadings_58Suggestions_twoExclusions() {
    assertEquals(14, Al2CnService.HEADINGS.size());
    assertEquals(58, Al2CnService.SUGGESTIONS.size());
    assertEquals(5, Al2CnService.SUGGESTIONS.stream()
        .filter(s -> s.cnDigits().startsWith("7601")).count());
    // every suggestion is valid and lies under a heading
    Al2CnService.SUGGESTIONS.forEach(s -> assertTrue(service.validate(s.cnCode()).ok(),
        s.cnCode()));
    int sum = service.mapping().values().stream().mapToInt(java.util.List::size).sum();
    assertEquals(58, sum);
  }

  @Test
  void categories() {
    CnValidation v = service.validate("7601 10 10");
    assertTrue(v.ok());
    assertEquals(Al2Category.UNWROUGHT_ALUMINIUM, v.category());
    assertTrue(v.inSuggestionList());
    v = service.validate("7606 11 99");
    assertEquals(Al2Category.ALUMINIUM_PRODUCTS, v.category());
    assertEquals("7606", v.heading().heading());
    // any 8-digit code under a heading is accepted (OQ-AL2-10)
    v = service.validate("76169955");
    assertTrue(v.ok());
    assertFalse(v.inSuggestionList());
  }

  @Test
  void errors() {
    assertEquals("AL2_E_CN_EXCLUDED", service.validate("7602 00 11").errorCode()); // T2n
    assertEquals("AL2_E_CN_EXCLUDED", service.validate("7615 10 10").errorCode()); // T2o
    assertEquals("AL2_E_CN_FORMAT", service.validate("7606").errorCode()); // T2p
    assertEquals("AL2_E_CN_FORMAT", service.validate("7606 11 99 00").errorCode());
    assertEquals("AL2_E_CN_FORMAT", service.validate(null).errorCode());
    assertEquals("AL2_E_CN_NOT_CBAM_ALUMINIUM", service.validate("7617 00 00").errorCode());
    assertEquals("AL2_E_CN_NOT_CBAM_ALUMINIUM", service.validate("7609 10 00").errorCode());
    assertEquals("AL2_E_CN_NOT_CBAM_ALUMINIUM", service.validate("7208 10 00").errorCode());
  }
}
