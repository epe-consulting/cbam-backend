package com.cbam.backend.product_category.controller;

import com.cbam.backend.product_category.persistence.entity.ProductCategory;
import com.cbam.backend.product_category.service.ProductCategoryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.cbam.backend.common.i18n.NameTranslationService;
import com.cbam.backend.common.i18n.SupportedLanguages;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/product-categories")
@Validated
public class ProductCategoryController {

    @Autowired
    private ProductCategoryService productCategoryService;

    @Autowired
    private NameTranslationService nameTranslationService;

    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> create(@Valid @RequestBody ProductCategory category) {
        try {
            ProductCategory saved = productCategoryService.create(category);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Product category created successfully");
            response.put("productCategory", saved);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getAllOrdered(Locale locale) {
        try {
            List<Map<String, Object>> categories = localize(productCategoryService.getAllOrdered(), locale);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", categories.size());
            response.put("productCategories", categories);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getActiveOrdered(Locale locale) {
        try {
            List<Map<String, Object>> categories = localize(productCategoryService.getActiveOrdered(), locale);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", categories.size());
            response.put("productCategories", categories);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getById(@PathVariable Long id, Locale locale) {
        try {
            Map<String, Object> category = localize(List.of(productCategoryService.getById(id)), locale).get(0);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("productCategory", category);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    @GetMapping("/code")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getByCode(@RequestParam @NotBlank String code, Locale locale) {
        try {
            Map<String, Object> category = localize(List.of(productCategoryService.getByCode(code)), locale).get(0);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("productCategory", category);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    /**
     * Same fields as the entity; {@code name} stays the stored value (e.g. "Iron and Steel" routes the
     * wizard, post/content/022) and the new {@code displayName} is the name in the request language
     * (product_category_translation, pre/039), falling back to {@code name}.
     */
    private List<Map<String, Object>> localize(List<ProductCategory> categories, Locale locale) {
        Map<Long, String> names = nameTranslationService.categoryNames(
                NameTranslationService.ids(categories, ProductCategory::getId), SupportedLanguages.of(locale));
        return categories.stream().map(c -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", c.getId());
            m.put("code", c.getCode());
            m.put("name", c.getName());
            m.put("sortOrder", c.getSortOrder());
            m.put("isActive", c.getIsActive());
            m.put("displayName", NameTranslationService.pick(names, c.getId(), c.getName()));
            return m;
        }).toList();
    }
}
