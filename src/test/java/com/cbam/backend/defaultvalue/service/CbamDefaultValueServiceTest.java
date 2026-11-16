package com.cbam.backend.defaultvalue.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.cbam.backend.defaultvalue.persistence.entity.CbamDefaultValue;
import com.cbam.backend.defaultvalue.persistence.entity.CountryAlias;
import com.cbam.backend.defaultvalue.repository.CbamDefaultValueRepository;
import com.cbam.backend.defaultvalue.repository.CountryAliasRepository;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Lookup tests running against the rows of the real seed file
 * post/content/017-seed-cbam-default-values.sql (generated from 2025/2621).
 */
class CbamDefaultValueServiceTest {

  private static final String SEED = "db/changelog/post/content/017-seed-cbam-default-values.sql";
  private static final Pattern ROW = Pattern.compile(
      "^\\s*\\('([^']*)', '([^']*)', '((?:[^']|'')*)', '([^']*)', '([^']*)', "
          + "([^,]+), ([^,]+), ([^,]+), ([^,]+), ([^,]+), ([^,]+), (NULL|'[^']*'), "
          + "'([^']*)'\\),?\\s*$");

  private static List<CbamDefaultValue> seedRows;

  private CbamDefaultValueService service;

  @BeforeAll
  static void loadSeed() throws IOException {
    seedRows = new ArrayList<>();
    try (InputStream in = CbamDefaultValueServiceTest.class.getClassLoader()
        .getResourceAsStream(SEED)) {
      String sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
      for (String line : sql.split("\n")) {
        Matcher m = ROW.matcher(line);
        if (!m.matches()) {
          continue;
        }
        CbamDefaultValue r = new CbamDefaultValue();
        r.setCnCode(m.group(1));
        r.setCnCodeDigits(m.group(2));
        r.setDescription(m.group(3));
        r.setCountry(m.group(4));
        r.setSector(m.group(5));
        r.setDirect(num(m.group(6)));
        r.setIndirect(num(m.group(7)));
        r.setTotal(num(m.group(8)));
        r.setValue2026(num(m.group(9)));
        r.setValue2027(num(m.group(10)));
        r.setValue2028Onwards(num(m.group(11)));
        r.setBmRoute("NULL".equals(m.group(12)) ? null : m.group(12).replace("'", ""));
        r.setSource(m.group(13));
        seedRows.add(r);
      }
    }
  }

  private static BigDecimal num(String s) {
    return "NULL".equals(s.trim()) ? null : new BigDecimal(s.trim());
  }

  @BeforeEach
  void setUp() {
    CbamDefaultValueRepository repo = mock(CbamDefaultValueRepository.class);
    when(repo.findByCountryIgnoreCase(anyString())).thenAnswer(inv -> {
      String c = inv.getArgument(0);
      return seedRows.stream().filter(r -> r.getCountry().equalsIgnoreCase(c)).toList();
    });
    CountryAliasRepository aliases = mock(CountryAliasRepository.class);
    when(aliases.findFirstByAppCountryIgnoreCase(anyString())).thenAnswer(inv -> {
      String c = inv.getArgument(0);
      if ("Turkey".equalsIgnoreCase(c)) {
        CountryAlias a = new CountryAlias();
        a.setAppCountry("Turkey");
        a.setDvaAnnex1Name("Türkiye");
        a.setDvaAnnex2Name("Türkiye");
        return Optional.of(a);
      }
      return Optional.empty();
    });
    service = new CbamDefaultValueService(repo, aliases);
  }

  private static void assertNum(String expected, BigDecimal actual) {
    assertEquals(0, new BigDecimal(expected).compareTo(actual),
        () -> "expected " + expected + " but was " + actual);
  }

  @Test
  void seedFileIsComplete() {
    assertEquals(2245, seedRows.size());
  }

  // 2025/2621 Annex I, Bosnia and Herzegovina, p. 269: 7208 -> 2,290 direct, 2,519 (2026)
  @Test
  void bosnia7208() {
    DefaultValueResult r = service.getDefault("7208 10 00", "Bosnia and Herzegovina", 2026)
        .orElseThrow();
    assertEquals("7208", r.matchedCnCode());
    assertFalse(r.fallbackUsed());
    assertNum("2.29", r.direct());
    assertNum("2.519", r.valueForYear());
    assertEquals("(C)", r.bmRoute());
    assertNum("2.748", service.getDefault("72081000", "Bosnia and Herzegovina", 2027)
        .orElseThrow().valueForYear());
    assertNum("2.977", service.getDefault("72081000", "Bosnia and Herzegovina", 2031)
        .orElseThrow().valueForYear());
  }

  // 2025/2621 Annex I, Bosnia and Herzegovina, p. 263: 7201 -> 2,160 direct, 2,376 (2026)
  @Test
  void bosnia7201() {
    DefaultValueResult r = service.getDefault("7201", "Bosnia and Herzegovina", 2026)
        .orElseThrow();
    assertNum("2.16", r.direct());
    assertNum("2.376", r.valueForYear());
    assertEquals(null, r.indirect());
  }

  // BiH 7202 11 is '–' (p. 263) -> 'Other countries and territories' 7202 11:
  // 1,690 / 1,859 (p. 2304)
  @Test
  void dashFallsBackToOtherCountries() {
    DefaultValueResult r = service.getDefault("7202 11 20", "Bosnia and Herzegovina", 2026)
        .orElseThrow();
    assertTrue(r.fallbackUsed());
    assertEquals(CbamDefaultValueService.OTHER_COUNTRIES, r.country());
    assertNum("1.69", r.direct());
    assertNum("1.859", r.valueForYear());
  }

  // Country not listed -> Other countries and territories, 7208: 4,049 / 4,454 (p. 2310)
  @Test
  void unlistedCountryFallsBackToOtherCountries() {
    DefaultValueResult r = service.getDefault("72081000", "Atlantis", 2026).orElseThrow();
    assertTrue(r.fallbackUsed());
    assertNum("4.049", r.direct());
    assertNum("4.454", r.valueForYear());
    // Albania has no iron & steel rows in Annex I -> fallback as well
    assertTrue(service.getDefault("7208", "Albania", 2026).orElseThrow().fallbackUsed());
  }

  // Most specific row wins: BiH 7318 15 -> 2,810 (p. 304) for 7318 15 88
  @Test
  void mostSpecificCnMatchWins() {
    DefaultValueResult r = service.getDefault("7318 15 88", "Bosnia and Herzegovina", 2026)
        .orElseThrow();
    assertEquals("7318 15", r.matchedCnCode());
    assertNum("3.091", r.valueForYear());
    // 7318 itself is only a 'see below' header row -> nothing at 4-digit level
    assertEquals(Optional.empty(), service.getDefault("7318", "Bosnia and Herzegovina", 2026));
  }

  // Annex IV, p. 2364: 7201 highest default 7,920, 2026 8,712
  @Test
  void unknownOriginPrecursor() {
    DefaultValueResult r = service.getUnknownOriginPrecursorDefault("7201", 2026).orElseThrow();
    assertNum("7.92", r.direct());
    assertNum("8.712", r.valueForYear());
  }

  @Test
  void turkeyAliasAndAluminiumRowsPresent() {
    // 2025/2621 Annex I, Türkiye, p. 1906: 7201 -> 2,035 (2026)
    assertNum("2.035", service.getDefault("7201", "Turkey", 2026).orElseThrow().valueForYear());
    // 2025/2621 Annex I, Bosnia and Herzegovina, p. 260: 7601 -> 1,870 (2026)
    assertNum("1.87", service.getDefault("7601", "Bosnia and Herzegovina", 2026).orElseThrow()
        .valueForYear());
  }

  @Test
  void transitionalYearsRejected() {
    assertThrows(IllegalArgumentException.class,
        () -> service.getDefault("7208", "Serbia", 2025));
    assertThrows(IllegalArgumentException.class,
        () -> service.getDefault("72x8", "Serbia", 2026));
  }
}
