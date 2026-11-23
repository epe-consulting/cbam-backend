package com.cbam.backend.aluminium2;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.cbam.backend.aluminium2.service.Al2CalculationService;
import com.cbam.backend.aluminium2.service.Al2DefaultValueService;
import com.cbam.backend.aluminium2.persistence.entity.Al2DefaultValueOverride;
import com.cbam.backend.aluminium2.repository.Al2DefaultValueOverrideRepository;
import com.cbam.backend.aluminium2.service.Al2OverrideDefaultValueCorrection;
import com.cbam.backend.aluminium2.service.Al2ResultCalculator;
import com.cbam.backend.cement.CementFixtures;
import com.cbam.backend.defaultvalue.service.CbamDefaultValueService;
import com.cbam.backend.ironsteel.SteelFixtures;
import com.cbam.backend.ironsteel.service.SteelCalculationService;
import com.cbam.backend.ironsteel.service.SteelCountryService;
import com.cbam.backend.standardfactor.persistence.entity.CbamStandardFactor;
import com.cbam.backend.standardfactor.repository.CbamStandardFactorRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Builds the Aluminium II services on top of the real seed SQL files (default values 019,
 * countries 016/021, standard factors 018 incl. GWP Table 6), with mocked repositories. No
 * database needed. 2026/1740 corrections: the 30 rows of post/content/047 (BQ-1 option B).
 */
public final class Al2Fixtures {

  private static final Pattern GWP_ROW = Pattern.compile(
      "^\\s*\\('(GWP_[A-Z0-9]+)', 'GWP', '([A-Z0-9]+)', ([0-9.]+), .*'([^']*)'\\),?;?\\s*$");

  private static final Pattern OVERRIDE_ROW = Pattern.compile(
      "^\\s*\\('((?:[^']|'')*)', '([^']*)', '([^']*)', '((?:[^']|'')*)', (NULL|[0-9.]+), "
          + "'([^']*)', '((?:[^']|'')*)', '((?:[^']|'')*)'\\),?\\s*$");

  private Al2Fixtures() {
  }

  /** Rows of post/content/047. */
  public static List<Al2DefaultValueOverride> overrideRows() {
    List<Al2DefaultValueOverride> list = new ArrayList<>();
    for (String line : CementFixtures.lines(
        "db/changelog/post/content/047-seed-al2-default-value-override.sql")) {
      Matcher m = OVERRIDE_ROW.matcher(line);
      if (m.matches()) {
        list.add(new Al2DefaultValueOverride(null, m.group(1).replace("''", "'"), m.group(2),
            m.group(3), m.group(4).replace("''", "'"),
            "NULL".equals(m.group(5)) ? null : new BigDecimal(m.group(5)), m.group(6),
            m.group(7).replace("''", "'"), m.group(8).replace("''", "'")));
      }
    }
    return list;
  }

  /** Correction source over the rows of post/content/047. */
  public static Al2OverrideDefaultValueCorrection correction() {
    List<Al2DefaultValueOverride> rows = overrideRows();
    Al2DefaultValueOverrideRepository repo = mock(Al2DefaultValueOverrideRepository.class);
    when(repo.findByCountryIgnoreCase(anyString())).thenAnswer(inv -> rows.stream()
        .filter(r -> r.getCountry().equalsIgnoreCase(inv.getArgument(0))).toList());
    return new Al2OverrideDefaultValueCorrection(repo);
  }

  /** Default value service over seed 019 (all sectors). */
  public static CbamDefaultValueService sharedDefaultValueService() {
    return SteelFixtures.defaultValueService();
  }

  /** Aluminium II default value service with the 2026/1740 corrections. */
  public static Al2DefaultValueService defaultValueService() {
    return new Al2DefaultValueService(sharedDefaultValueService(), correction());
  }

  /** Standard factors of 018 (fuels, carbonates via the cement fixture) plus GWP rows of 018. */
  public static CbamStandardFactorRepository factorRepository() {
    CbamStandardFactorRepository repo = CementFixtures.factorRepository();
    int found = 0;
    for (String line : CementFixtures.lines(
        "db/changelog/post/content/018-seed-cbam-standard-factors.sql")) {
      Matcher m = GWP_ROW.matcher(line);
      if (!m.matches()) {
        continue;
      }
      CbamStandardFactor f = new CbamStandardFactor();
      f.setCode(m.group(1));
      f.setCategory("GWP");
      f.setDescription(m.group(2));
      f.setWizardCode(m.group(2));
      f.setEmissionFactor(new BigDecimal(m.group(3)));
      f.setSource(m.group(4));
      when(repo.findFirstByCategoryAndWizardCode("GWP", m.group(2))).thenReturn(Optional.of(f));
      found++;
    }
    if (found < 2) {
      throw new IllegalStateException("GWP rows of 018 not parsed: " + found);
    }
    return repo;
  }

  /** Full calculator on the seed data. */
  public static Al2ResultCalculator calculator() {
    CbamDefaultValueService dv = sharedDefaultValueService();
    SteelCountryService cs = SteelFixtures.countryService();
    return new Al2ResultCalculator(new SteelCalculationService(dv, cs),
        new Al2CalculationService(),
        new Al2DefaultValueService(dv, correction()), cs,
        factorRepository(), new ObjectMapper());
  }
}
