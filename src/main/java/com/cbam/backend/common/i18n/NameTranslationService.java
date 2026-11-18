package com.cbam.backend.common.i18n;

import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Translated display names of reference data (tables from pre/039): CN code descriptions, product
 * category names, standard factor descriptions and emission factor texts.
 *
 * <p>The base columns hold the original English source text and are never changed (they are
 * stored / compared values). A missing translation falls back to that original text, so an English
 * request needs no 'en' rows. (Questionnaire texts differ: their base text is Bosnian, see
 * {@link SupportedLanguages}.)
 */
@Service
public class NameTranslationService {

  private final NamedParameterJdbcTemplate jdbc;

  /** Creates the service. */
  public NameTranslationService(NamedParameterJdbcTemplate jdbc) {
    this.jdbc = jdbc;
  }

  /** cn_codes.id -> translated description (only ids that have a translation). */
  @Transactional(readOnly = true)
  public Map<Long, String> cnCodeDescriptions(Collection<Long> ids, String lang) {
    return byId("SELECT cn_code_id AS id, description AS txt FROM cn_code_translation "
        + "WHERE lang = :lang AND cn_code_id IN (:ids)", ids, lang);
  }

  /** cn_codes.cn_code -> translated description, for all CN codes that have a translation. */
  @Transactional(readOnly = true)
  public Map<String, String> cnCodeDescriptionsByCode(String lang) {
    Map<String, String> result = new HashMap<>();
    String language = normalize(lang);
    if (language == null) {
      return result;
    }
    jdbc.query("SELECT c.cn_code, t.description FROM cn_code_translation t "
            + "JOIN cn_codes c ON c.id = t.cn_code_id WHERE t.lang = :lang",
        new MapSqlParameterSource().addValue("lang", language),
        rs -> {
          result.put(rs.getString("cn_code"), rs.getString("description"));
        });
    return result;
  }

  /** product_category.id -> translated name (only ids that have a translation). */
  @Transactional(readOnly = true)
  public Map<Long, String> categoryNames(Collection<Long> ids, String lang) {
    return byId("SELECT category_id AS id, name AS txt FROM product_category_translation "
        + "WHERE lang = :lang AND category_id IN (:ids)", ids, lang);
  }

  /** cbam_standard_factor.id -> translated description (only ids that have a translation). */
  @Transactional(readOnly = true)
  public Map<Long, String> standardFactorDescriptions(Collection<Long> ids, String lang) {
    return byId("SELECT factor_id AS id, description AS txt FROM cbam_standard_factor_translation "
        + "WHERE lang = :lang AND factor_id IN (:ids)", ids, lang);
  }

  /**
   * Display labels for emission factor texts (sector, subsector, subsubsector or
   * emission_factor_name): original text -> translated text, or the original when there is no
   * translation. Every non-null input value is a key of the result, in input order.
   */
  @Transactional(readOnly = true)
  public Map<String, String> emissionFactorLabels(Collection<String> values, String lang) {
    Map<String, String> labels = new LinkedHashMap<>();
    if (values == null) {
      return labels;
    }
    List<String> distinct = values.stream().filter(Objects::nonNull).distinct().toList();
    distinct.forEach(v -> labels.put(v, v));
    String language = normalize(lang);
    if (distinct.isEmpty() || language == null) {
      return labels;
    }
    jdbc.query("SELECT source_name, name FROM emission_factor_name_translation "
            + "WHERE lang = :lang AND source_name IN (:names)",
        new MapSqlParameterSource().addValue("lang", language).addValue("names", distinct),
        rs -> {
          String name = rs.getString("name");
          if (name != null && !name.isBlank()) {
            labels.put(rs.getString("source_name"), name);
          }
        });
    return labels;
  }

  /** Translated text if present and not blank, otherwise the original. */
  public static String pick(Map<Long, String> translations, Long id, String original) {
    String t = id == null ? null : translations.get(id);
    return t != null && !t.isBlank() ? t : original;
  }

  /** Ids of a list, for the lookup methods. */
  public static <T> List<Long> ids(Collection<T> items, Function<T, Long> id) {
    return items.stream().map(id).filter(Objects::nonNull).distinct().toList();
  }

  private Map<Long, String> byId(String sql, Collection<Long> ids, String lang) {
    Map<Long, String> result = new HashMap<>();
    List<Long> list = ids == null ? List.of() : ids.stream().filter(Objects::nonNull).distinct().toList();
    String language = normalize(lang);
    if (list.isEmpty() || language == null) {
      return result;
    }
    jdbc.query(sql, new MapSqlParameterSource().addValue("lang", language).addValue("ids", list),
        rs -> {
          result.put(rs.getLong("id"), rs.getString("txt"));
        });
    return result;
  }

  private static String normalize(String lang) {
    return SupportedLanguages.match(lang);
  }
}
