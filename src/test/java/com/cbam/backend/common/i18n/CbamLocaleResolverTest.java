package com.cbam.backend.common.i18n;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Locale;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

class CbamLocaleResolverTest {

  private static String resolve(String langParam, String header) {
    return CbamLocaleResolver.resolveLanguage(langParam, header);
  }

  @Test
  void defaultIsBosnian() {
    assertEquals("bs", resolve(null, null));
    assertEquals("bs", resolve("", " "));
  }

  @Test
  void acceptLanguageHeader() {
    assertEquals("en", resolve(null, "en"));
    assertEquals("en", resolve(null, "en-US,en;q=0.9"));
    assertEquals("bs", resolve(null, "bs-BA"));
    assertEquals("en", resolve(null, "de-DE,de;q=0.9,en;q=0.8"));
    assertEquals("bs", resolve(null, "en;q=0.5,bs;q=0.9"));
    assertEquals("tr", resolve(null, "tr-TR,tr;q=0.9"));
    assertEquals("tr", resolve(null, "tr"));
  }

  @Test
  void unsupportedOrMalformedHeader_fallsBackToBosnian() {
    assertEquals("bs", resolve(null, "de"));
    assertEquals("bs", resolve(null, "*"));
    assertEquals("bs", resolve(null, "en;q=0"));
    assertEquals("bs", resolve(null, ";;;=="));
  }

  @Test
  void langParameterOverridesHeader_unlessUnsupported() {
    assertEquals("en", resolve("en", "bs"));
    assertEquals("bs", resolve("BS", "en"));
    assertEquals("en", resolve("xx", "en"));
  }

  @Test
  void resolveLocale_readsRequest() {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.addHeader("Accept-Language", "en-GB");
    assertEquals(Locale.forLanguageTag("en"), new CbamLocaleResolver().resolveLocale(request));
    request.setParameter("lang", "bs");
    assertEquals("bs", SupportedLanguages.of(new CbamLocaleResolver().resolveLocale(request)));
  }
}
