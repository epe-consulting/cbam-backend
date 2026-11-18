package com.cbam.backend.common.i18n;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.cbam.backend.product_category.controller.ProductCategoryController;
import com.cbam.backend.product_category.persistence.entity.ProductCategory;
import com.cbam.backend.product_category.service.ProductCategoryService;
import java.sql.ResultSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.jdbc.core.RowCallbackHandler;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.test.util.ReflectionTestUtils;

/** Fallback to the original text and unchanged stored values for reference-data names. */
class NameTranslationServiceTest {

  /** jdbc mock that answers every query with the given rows (column -> value). */
  private static NamedParameterJdbcTemplate jdbcReturning(List<Map<String, Object>> rows) {
    NamedParameterJdbcTemplate jdbc = mock(NamedParameterJdbcTemplate.class);
    doAnswer(inv -> {
      RowCallbackHandler handler = inv.getArgument(2);
      for (Map<String, Object> row : rows) {
        ResultSet rs = mock(ResultSet.class);
        Mockito.when(rs.getString(anyString())).thenAnswer(a -> {
          Object v = row.get(a.getArgument(0, String.class));
          return v == null ? null : v.toString();
        });
        Mockito.when(rs.getLong(anyString())).thenAnswer(a -> ((Number) row.get(a.getArgument(0, String.class))).longValue());
        handler.processRow(rs);
      }
      return null;
    }).when(jdbc).query(anyString(), any(SqlParameterSource.class), any(RowCallbackHandler.class));
    return jdbc;
  }

  @Test
  void pick_fallsBackToOriginalWhenMissingOrBlank() {
    Map<Long, String> t = Map.of(1L, "Aluminij", 2L, " ");
    assertEquals("Aluminij", NameTranslationService.pick(t, 1L, "Aluminium"));
    assertEquals("Hydrogen", NameTranslationService.pick(t, 2L, "Hydrogen"));
    assertEquals("Cement", NameTranslationService.pick(t, 3L, "Cement"));
    assertEquals("Cement", NameTranslationService.pick(t, null, "Cement"));
  }

  @Test
  void emissionFactorLabels_translatedOrOriginal() {
    NameTranslationService service = new NameTranslationService(
        jdbcReturning(List.of(Map.of("source_name", "Natural gas", "name", "Prirodni plin"))));
    Map<String, String> labels = service.emissionFactorLabels(List.of("Natural gas", "New imported fuel"), "bs");
    assertEquals("Prirodni plin", labels.get("Natural gas"));
    assertEquals("New imported fuel", labels.get("New imported fuel"), "unknown text falls back to the original");
    assertEquals(List.of("Natural gas", "New imported fuel"), List.copyOf(labels.keySet()), "keys are the original values");
  }

  @Test
  void unsupportedLanguage_noQueryAndOriginalText() {
    NamedParameterJdbcTemplate jdbc = jdbcReturning(List.of());
    NameTranslationService service = new NameTranslationService(jdbc);
    assertEquals(Map.of("Fuels", "Fuels"), service.emissionFactorLabels(List.of("Fuels"), "de"));
    assertTrue(service.cnCodeDescriptions(List.of(1L), "de").isEmpty());
    verify(jdbc, never()).query(anyString(), any(SqlParameterSource.class), any(RowCallbackHandler.class));
  }

  @Test
  void productCategory_nameStaysStoredValue_displayNameIsLocalized() {
    ProductCategory steel = new ProductCategory(2L, "IRON_AND_STEEL", "Iron and Steel", 20, true);
    ProductCategory cement = new ProductCategory(1L, "CEMENT", "Cement", 10, true);
    ProductCategoryService categories = mock(ProductCategoryService.class);
    Mockito.when(categories.getAllOrdered()).thenReturn(List.of(cement, steel));
    NameTranslationService names = new NameTranslationService(
        jdbcReturning(List.of(Map.of("id", 2L, "txt", "Željezo i čelik"))));
    ProductCategoryController controller = new ProductCategoryController();
    ReflectionTestUtils.setField(controller, "productCategoryService", categories);
    ReflectionTestUtils.setField(controller, "nameTranslationService", names);

    @SuppressWarnings("unchecked")
    List<Map<String, Object>> body = (List<Map<String, Object>>) controller.getAllOrdered(Locale.forLanguageTag("bs"))
        .getBody().get("productCategories");

    Map<String, Object> steelJson = body.get(1);
    assertEquals("Iron and Steel", steelJson.get("name"), "stored value used for routing is unchanged");
    assertEquals("Željezo i čelik", steelJson.get("displayName"));
    assertEquals("IRON_AND_STEEL", steelJson.get("code"));
    assertEquals("Cement", body.get(0).get("displayName"), "no translation -> original name");
    assertEquals("Iron and Steel", steel.getName(), "entity not modified");
  }
}
