package com.cbam.backend.ironsteel;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.cbam.backend.calculation_answer.persistence.entity.CalculationAnswer;
import com.cbam.backend.cn_code.persistence.entity.CnCode;
import com.cbam.backend.cn_code.repository.CnCodeRepository;
import com.cbam.backend.country.persistence.entity.Country;
import com.cbam.backend.country.repository.CountryRepository;
import com.cbam.backend.defaultvalue.persistence.entity.CbamDefaultValue;
import com.cbam.backend.defaultvalue.persistence.entity.CbamGridEfDefault;
import com.cbam.backend.defaultvalue.persistence.entity.CountryAlias;
import com.cbam.backend.defaultvalue.repository.CbamDefaultValueRepository;
import com.cbam.backend.defaultvalue.repository.CbamGridEfDefaultRepository;
import com.cbam.backend.defaultvalue.repository.CountryAliasRepository;
import com.cbam.backend.defaultvalue.service.CbamDefaultValueService;
import com.cbam.backend.ironsteel.service.SteelCalculationService;
import com.cbam.backend.ironsteel.service.SteelCnService;
import com.cbam.backend.ironsteel.service.SteelCountryService;
import com.cbam.backend.ironsteel.service.SteelResultCalculator;
import com.cbam.backend.question.persistence.entity.Question;
import com.cbam.backend.standardfactor.repository.CbamStandardFactorRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Builds the steel services on top of the real seed SQL files (default values 019, grid EF 020,
 * countries 016 + exemptions 021, aliases 021, steel CN codes pre/033), with mocked
 * repositories. Standard factor lookups return empty (tests pass explicit factors).
 */
public final class SteelFixtures {

  private static final Pattern DV_ROW = Pattern.compile(
      "^\\s*\\('([^']*)', '([^']*)', '((?:[^']|'')*)', '((?:[^']|'')*)', '([^']*)', "
          + "([^,]+), ([^,]+), ([^,]+), ([^,]+), ([^,]+), ([^,]+), (NULL|'[^']*'), "
          + "'([^']*)'\\),?\\s*$");
  private static final Pattern GRID_ROW = Pattern.compile(
      "^\\s*\\('((?:[^']|'')*)', ([0-9.]+), (\\d+), '([^']*)'\\),?\\s*$");
  private static final Pattern COUNTRY_ROW = Pattern.compile(
      "^\\s*\\('((?:[^']|'')*)', (true|false), (\\d+)\\),?\\s*;?\\s*$");
  private static final Pattern ALIAS_ROW = Pattern.compile(
      "^\\s*\\('((?:[^']|'')*)', '((?:[^']|'')*)', '((?:[^']|'')*)'\\),?.*$");
  private static final Pattern CN_ROW = Pattern.compile(
      "^\\s*\\('([^']*)', '((?:[^']|'')*)', (\\d+), 'IRON_AND_STEEL', '([^']*)'\\),?\\s*$");
  private static final List<String> EXEMPT =
      List.of("Iceland", "Liechtenstein", "Norway", "Switzerland");

  private static List<CbamDefaultValue> defaultRows;

  private SteelFixtures() {
  }

  /** All default value rows of seed 019. */
  public static synchronized List<CbamDefaultValue> defaultRows() {
    if (defaultRows == null) {
      List<CbamDefaultValue> list = new ArrayList<>();
      String seed = "db/changelog/post/content/019-seed-cbam-default-values-all-countries.sql";
      for (String line : lines(seed)) {
        Matcher m = DV_ROW.matcher(line);
        if (!m.matches()) {
          continue;
        }
        CbamDefaultValue r = new CbamDefaultValue();
        r.setCnCode(m.group(1));
        r.setCnCodeDigits(m.group(2));
        r.setDescription(m.group(3));
        r.setCountry(m.group(4).replace("''", "'"));
        r.setSector(m.group(5));
        r.setDirect(num(m.group(6)));
        r.setIndirect(num(m.group(7)));
        r.setTotal(num(m.group(8)));
        r.setValue2026(num(m.group(9)));
        r.setValue2027(num(m.group(10)));
        r.setValue2028Onwards(num(m.group(11)));
        r.setBmRoute("NULL".equals(m.group(12)) ? null : m.group(12).replace("'", ""));
        r.setSource(m.group(13));
        list.add(r);
      }
      defaultRows = list;
    }
    return defaultRows;
  }

  /** Alias repository mocked from post/content/021. */
  public static CountryAliasRepository aliasRepository() {
    List<CountryAlias> aliases = new ArrayList<>();
    boolean in = false;
    for (String line : lines("db/changelog/post/content/021-seed-is-reference-extras.sql")) {
      if (line.startsWith("INSERT INTO is_country_alias")) {
        in = true;
        continue;
      }
      if (in && line.startsWith("ON CONFLICT")) {
        break;
      }
      Matcher m = ALIAS_ROW.matcher(line);
      if (in && m.matches()) {
        CountryAlias a = new CountryAlias();
        a.setAppCountry(m.group(1).replace("''", "'"));
        a.setDvaAnnex1Name(m.group(2).replace("''", "'"));
        a.setDvaAnnex2Name(m.group(3).replace("''", "'"));
        aliases.add(a);
      }
    }
    CountryAliasRepository repo = mock(CountryAliasRepository.class);
    when(repo.findFirstByAppCountryIgnoreCase(anyString())).thenAnswer(inv -> aliases.stream()
        .filter(a -> a.getAppCountry().equalsIgnoreCase(inv.getArgument(0))).findFirst());
    return repo;
  }

  /** Default value service over seed 019. */
  public static CbamDefaultValueService defaultValueService() {
    CbamDefaultValueRepository repo = mock(CbamDefaultValueRepository.class);
    when(repo.findByCountryIgnoreCase(anyString())).thenAnswer(inv -> defaultRows().stream()
        .filter(r -> r.getCountry().equalsIgnoreCase(inv.getArgument(0))).toList());
    when(repo.findBySector(anyString())).thenAnswer(inv -> defaultRows().stream()
        .filter(r -> r.getSector().equals(inv.getArgument(0))).toList());
    return new CbamDefaultValueService(repo, aliasRepository());
  }

  /** Country service over seeds 016, 020, 021. */
  public static SteelCountryService countryService() {
    List<Country> countries = new ArrayList<>();
    for (String line : lines("db/changelog/post/content/016-seed-countries.sql")) {
      Matcher m = COUNTRY_ROW.matcher(line);
      if (m.matches()) {
        Country c = new Country();
        c.setCountry(m.group(1).replace("''", "'"));
        c.setIsEu(Boolean.parseBoolean(m.group(2)));
        c.setIsCbamExempt(EXEMPT.contains(c.getCountry()));
        c.setIsActive(true);
        countries.add(c);
      }
    }
    CountryRepository cr = mock(CountryRepository.class);
    when(cr.findFirstByCountryIgnoreCase(anyString())).thenAnswer(inv -> countries.stream()
        .filter(c -> c.getCountry().equalsIgnoreCase(inv.getArgument(0))).findFirst());
    when(cr.findByIsActiveTrueOrderBySortOrderAsc()).thenReturn(countries);
    List<CbamGridEfDefault> grid = new ArrayList<>();
    for (String line : lines("db/changelog/post/content/020-seed-cbam-grid-ef-defaults.sql")) {
      Matcher m = GRID_ROW.matcher(line);
      if (m.matches()) {
        CbamGridEfDefault g = new CbamGridEfDefault();
        g.setCountryName(m.group(1).replace("''", "'"));
        g.setEfPerMwh(new BigDecimal(m.group(2)));
        g.setSourcePage(Integer.parseInt(m.group(3)));
        g.setSource(m.group(4));
        grid.add(g);
      }
    }
    CbamGridEfDefaultRepository gr = mock(CbamGridEfDefaultRepository.class);
    when(gr.findFirstByCountryNameIgnoreCase(anyString())).thenAnswer(inv -> grid.stream()
        .filter(g -> g.getCountryName().equalsIgnoreCase(inv.getArgument(0))).findFirst());
    return new SteelCountryService(cr, aliasRepository(), gr);
  }

  /** CN service over pre/033. */
  public static SteelCnService cnService() {
    List<CnCode> rows = new ArrayList<>();
    for (String line : lines("db/changelog/pre/033-cn-codes-sector-and-iron-steel.sql")) {
      Matcher m = CN_ROW.matcher(line);
      if (m.matches()) {
        CnCode c = new CnCode();
        c.setCnCode(m.group(1));
        c.setDescription(m.group(2));
        c.setSortOrder(Integer.parseInt(m.group(3)));
        c.setSector("IRON_AND_STEEL");
        c.setAggregatedGoodsCategory(m.group(4));
        rows.add(c);
      }
    }
    CnCodeRepository repo = mock(CnCodeRepository.class);
    when(repo.findBySectorAndIsActiveTrueOrderBySortOrderAsc("IRON_AND_STEEL")).thenReturn(rows);
    return new SteelCnService(repo);
  }

  /** Full calculator. */
  public static SteelResultCalculator calculator() {
    CbamDefaultValueService dv = defaultValueService();
    SteelCountryService cs = countryService();
    CbamStandardFactorRepository factors = mock(CbamStandardFactorRepository.class);
    when(factors.findFirstByCategoryAndWizardCode(anyString(), anyString()))
        .thenReturn(Optional.empty());
    return new SteelResultCalculator(new SteelCalculationService(dv, cs), dv, cs, cnService(),
        factors, new ObjectMapper());
  }

  /** Answer with a question code and a text (JSON for rows). */
  public static CalculationAnswer answer(long id, String questionCode, String value) {
    Question q = new Question();
    q.setId((long) questionCode.hashCode());
    q.setCode(questionCode);
    CalculationAnswer a = new CalculationAnswer();
    a.setId(id);
    a.setQuestion(q);
    a.setValueText(value);
    return a;
  }

  private static BigDecimal num(String s) {
    return "NULL".equals(s.trim()) ? null : new BigDecimal(s.trim());
  }

  private static List<String> lines(String resource) {
    try (InputStream in = SteelFixtures.class.getClassLoader().getResourceAsStream(resource)) {
      if (in == null) {
        throw new IllegalStateException("missing " + resource);
      }
      return List.of(new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\n"));
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
  }
}
