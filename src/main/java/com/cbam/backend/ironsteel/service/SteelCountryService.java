package com.cbam.backend.ironsteel.service;

import com.cbam.backend.country.persistence.entity.Country;
import com.cbam.backend.country.repository.CountryRepository;
import com.cbam.backend.defaultvalue.persistence.entity.CbamGridEfDefault;
import com.cbam.backend.defaultvalue.repository.CbamGridEfDefaultRepository;
import com.cbam.backend.defaultvalue.repository.CountryAliasRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Country rules of the iron and steel sector: origin status (EU / CBAM-exempt / third
 * country) and default grid emission factors.
 */
@Service
public class SteelCountryService {

  /**
   * Territories outside CBAM per CBAM-R (consolidated) Annex III pt 1, p. 52 (not in the
   * countries table; offered only as steel precursor origins).
   */
  public static final List<String> EXEMPT_TERRITORIES =
      List.of("Büsingen", "Heligoland", "Livigno", "Ceuta", "Melilla");

  /** Name of the fallback row of 2025/2621 Annex II (p. 2353). */
  public static final String GRID_OTHER = "Other countries and territories";

  /** Origin classes relevant for embedded emissions. */
  public enum OriginStatus {
    /** EU Member State: outside CBAM (app convention for final goods, zero for precursors). */
    EU,
    /** CBAM-R Annex III pt 1 country or territory: outside CBAM, precursors count as zero. */
    EXEMPT,
    /** Any other origin. */
    THIRD_COUNTRY
  }

  /**
   * Resolved grid factor.
   *
   * @param requestedCountry country as asked for
   * @param country Annex II row used
   * @param efPerMwh emission factor [t CO2e/MWh]
   * @param fallbackUsed true if the 'Other countries and territories' row was used
   * @param source legal source incl. page
   */
  public record GridEf(String requestedCountry, String country, BigDecimal efPerMwh,
      boolean fallbackUsed, String source) {
  }

  private final CountryRepository countryRepository;
  private final CountryAliasRepository aliasRepository;
  private final CbamGridEfDefaultRepository gridRepository;

  /** Creates the service. */
  public SteelCountryService(CountryRepository countryRepository,
      CountryAliasRepository aliasRepository, CbamGridEfDefaultRepository gridRepository) {
    this.countryRepository = countryRepository;
    this.aliasRepository = aliasRepository;
    this.gridRepository = gridRepository;
  }

  /**
   * Origin status of a country or territory name (countries.is_eu / is_cbam_exempt and the
   * fixed exempt territories).
   */
  @Transactional(readOnly = true)
  public OriginStatus originStatus(String country) {
    if (country == null || country.isBlank()) {
      return OriginStatus.THIRD_COUNTRY;
    }
    String c = country.trim();
    if (EXEMPT_TERRITORIES.stream().anyMatch(t -> t.equalsIgnoreCase(c))) {
      return OriginStatus.EXEMPT;
    }
    Optional<Country> row = countryRepository.findFirstByCountryIgnoreCase(c);
    if (row.isPresent()) {
      if (Boolean.TRUE.equals(row.get().getIsEu())) {
        return OriginStatus.EU;
      }
      if (Boolean.TRUE.equals(row.get().getIsCbamExempt())) {
        return OriginStatus.EXEMPT;
      }
    }
    return OriginStatus.THIRD_COUNTRY;
  }

  /** True for EU or CBAM-exempt origins (precursor SEE counted as zero, 2547 Annex III B). */
  public boolean isZeroRatedOrigin(String country) {
    return originStatus(country) != OriginStatus.THIRD_COUNTRY;
  }

  /** Countries flagged is_cbam_exempt (CBAM-R Annex III pt 1). */
  @Transactional(readOnly = true)
  public List<String> exemptCountries() {
    return countryRepository.findByIsActiveTrueOrderBySortOrderAsc().stream()
        .filter(c -> Boolean.TRUE.equals(c.getIsCbamExempt()))
        .map(Country::getCountry)
        .toList();
  }

  /**
   * Default grid emission factor of 2025/2621 Annex II for the country (alias-aware), with
   * fallback to 'Other countries and territories'.
   */
  @Transactional(readOnly = true)
  public Optional<GridEf> gridEf(String country) {
    String name = country == null ? null : country.trim();
    if (name != null && !name.isEmpty()) {
      String annex2 = aliasRepository.findFirstByAppCountryIgnoreCase(name)
          .map(a -> a.getDvaAnnex2Name()).orElse(name);
      Optional<CbamGridEfDefault> row = gridRepository.findFirstByCountryNameIgnoreCase(annex2);
      if (row.isPresent()) {
        return Optional.of(new GridEf(country, row.get().getCountryName(),
            row.get().getEfPerMwh(), GRID_OTHER.equalsIgnoreCase(annex2), row.get().getSource()));
      }
    }
    return gridRepository.findFirstByCountryNameIgnoreCase(GRID_OTHER)
        .map(r -> new GridEf(country, r.getCountryName(), r.getEfPerMwh(), true, r.getSource()));
  }

  static String norm(String s) {
    return s == null ? "" : s.trim().toLowerCase(Locale.ROOT);
  }
}
