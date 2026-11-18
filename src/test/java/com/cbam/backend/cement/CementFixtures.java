package com.cbam.backend.cement;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.cbam.backend.cement.service.CementCalculationService;
import com.cbam.backend.cement.service.CementCnService;
import com.cbam.backend.cement.service.CementResultCalculator;
import com.cbam.backend.cn_code.persistence.entity.CnCode;
import com.cbam.backend.cn_code.repository.CnCodeRepository;
import com.cbam.backend.defaultvalue.persistence.entity.CbamDefaultValue;
import com.cbam.backend.defaultvalue.repository.CbamDefaultValueRepository;
import com.cbam.backend.defaultvalue.service.CbamDefaultValueService;
import com.cbam.backend.ironsteel.SteelFixtures;
import com.cbam.backend.ironsteel.service.SteelCalculationService;
import com.cbam.backend.ironsteel.service.SteelCountryService;
import com.cbam.backend.standardfactor.persistence.entity.CbamStandardFactor;
import com.cbam.backend.standardfactor.repository.CbamStandardFactorRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Builds the cement services on top of the real seed SQL files (cement default values 040 plus
 * the existing 019, grid EF 020, countries 016/021, cement CN codes 039, standard factors 018
 * with the wizard codes of 021), with mocked repositories. No database needed.
 */
public final class CementFixtures {

  private static final Pattern DV_ROW = Pattern.compile(
      "^\\s*\\('([^']*)', '([^']*)', '((?:[^']|'')*)', '((?:[^']|'')*)', '([^']*)', "
          + "([^,]+), ([^,]+), ([^,]+), ([^,]+), ([^,]+), ([^,]+), (NULL|'[^']*'), "
          + "'((?:[^']|'')*)'\\),?\\s*$");
  private static final Pattern CN_ROW = Pattern.compile(
      "^\\s*\\('([^']*)', '((?:[^']|'')*)', (\\d+), 'CEMENT', '([^']*)'\\),?\\s*$");
  private static final Pattern SF_ROW = Pattern.compile(
      "^\\s*\\('([^']*)', '([^']*)', '((?:[^']|'')*)', ([^,]+), (NULL|'[^']*'), ([^,]+), "
          + "(NULL|'[^']*'), ([^,]+), '((?:[^']|'')*)'\\),?;?\\s*$");
  private static final Pattern FUEL_WC = Pattern.compile("\\('(FUEL_[A-Z_]+)', '([A-Z_]+)'\\)");

  private static List<CbamDefaultValue> cementRows;

  private CementFixtures() {
  }

  /** Rows of post/content/040. */
  public static synchronized List<CbamDefaultValue> cementDefaultRows() {
    if (cementRows == null) {
      List<CbamDefaultValue> list = new ArrayList<>();
      for (String line : lines("db/changelog/post/content/040-seed-cement-default-values.sql")) {
        Matcher m = DV_ROW.matcher(line);
        if (!m.matches()) {
          continue;
        }
        CbamDefaultValue r = new CbamDefaultValue();
        r.setCnCode(m.group(1));
        r.setCnCodeDigits(m.group(2));
        r.setDescription(m.group(3).replace("''", "'"));
        r.setCountry(m.group(4).replace("''", "'"));
        r.setSector(m.group(5));
        r.setDirect(num(m.group(6)));
        r.setIndirect(num(m.group(7)));
        r.setTotal(num(m.group(8)));
        r.setValue2026(num(m.group(9)));
        r.setValue2027(num(m.group(10)));
        r.setValue2028Onwards(num(m.group(11)));
        r.setBmRoute("NULL".equals(m.group(12)) ? null : m.group(12).replace("'", ""));
        r.setSource(m.group(13).replace("''", "'"));
        list.add(r);
      }
      cementRows = list;
    }
    return cementRows;
  }

  /** Default value service over seeds 019 + 040 (all sectors, as in the database). */
  public static CbamDefaultValueService defaultValueService() {
    List<CbamDefaultValue> all = new ArrayList<>(SteelFixtures.defaultRows());
    all.addAll(cementDefaultRows());
    CbamDefaultValueRepository repo = mock(CbamDefaultValueRepository.class);
    when(repo.findByCountryIgnoreCase(anyString())).thenAnswer(inv -> all.stream()
        .filter(r -> r.getCountry().equalsIgnoreCase(inv.getArgument(0))).toList());
    return new CbamDefaultValueService(repo, SteelFixtures.aliasRepository());
  }

  /** CN service over post/content/039. */
  public static CementCnService cnService() {
    List<CnCode> rows = new ArrayList<>();
    for (String line : lines("db/changelog/post/content/039-cn-codes-cement.sql")) {
      Matcher m = CN_ROW.matcher(line);
      if (m.matches()) {
        CnCode c = new CnCode();
        c.setCnCode(m.group(1));
        c.setDescription(m.group(2));
        c.setSortOrder(Integer.parseInt(m.group(3)));
        c.setSector("CEMENT");
        c.setAggregatedGoodsCategory(m.group(4));
        c.setIsActive(true);
        rows.add(c);
      }
    }
    CnCodeRepository repo = mock(CnCodeRepository.class);
    when(repo.findBySectorAndIsActiveTrueOrderBySortOrderAsc("CEMENT")).thenReturn(rows);
    return new CementCnService(repo);
  }

  /** Standard factors of post/content/018 with the wizard codes of post/content/021. */
  public static CbamStandardFactorRepository factorRepository() {
    Map<String, String> fuelCodes = new HashMap<>();
    Matcher wc = FUEL_WC.matcher(String.join("\n",
        lines("db/changelog/post/content/021-seed-is-reference-extras.sql")));
    while (wc.find()) {
      fuelCodes.put(wc.group(1), wc.group(2));
    }
    List<CbamStandardFactor> factors = new ArrayList<>();
    for (String line : lines("db/changelog/post/content/018-seed-cbam-standard-factors.sql")) {
      Matcher m = SF_ROW.matcher(line);
      if (!m.matches()) {
        continue;
      }
      CbamStandardFactor f = new CbamStandardFactor();
      f.setCode(m.group(1));
      f.setCategory(m.group(2));
      f.setDescription(m.group(3).replace("''", "'"));
      f.setEmissionFactor(num(m.group(4)));
      f.setNcv(num(m.group(6)));
      f.setCarbonContent(num(m.group(8)));
      f.setSource(m.group(9));
      if ("CARBONATE".equals(f.getCategory()) || "OXIDE".equals(f.getCategory())) {
        f.setWizardCode(f.getDescription());
      } else if (f.getCode().startsWith("BIO_")) {
        f.setWizardCode(f.getCode());
      } else {
        f.setWizardCode(fuelCodes.get(f.getCode()));
      }
      factors.add(f);
    }
    if (factors.size() < 60) {
      throw new IllegalStateException("standard factor seed not parsed: " + factors.size());
    }
    CbamStandardFactorRepository repo = mock(CbamStandardFactorRepository.class);
    when(repo.findFirstByCategoryAndWizardCode(anyString(), anyString())).thenAnswer(inv ->
        factors.stream().filter(f -> f.getCategory().equals(inv.getArgument(0))
            && inv.getArgument(1).equals(f.getWizardCode())).findFirst());
    return repo;
  }

  /** Full calculator on the seed data. */
  public static CementResultCalculator calculator() {
    CbamDefaultValueService dv = defaultValueService();
    SteelCountryService cs = SteelFixtures.countryService();
    return new CementResultCalculator(new SteelCalculationService(dv, cs),
        new CementCalculationService(), dv, cs, cnService(), factorRepository(),
        new ObjectMapper());
  }

  private static BigDecimal num(String s) {
    return "NULL".equals(s.trim()) ? null : new BigDecimal(s.trim());
  }

  /** Lines of a classpath resource. */
  public static List<String> lines(String resource) {
    try (InputStream in = CementFixtures.class.getClassLoader().getResourceAsStream(resource)) {
      if (in == null) {
        throw new IllegalStateException("missing " + resource);
      }
      return List.of(new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\n"));
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
  }
}
