package com.cbam.backend.product_category.controller;

import com.cbam.backend.product_category.persistence.entity.ProductCategory;
import com.cbam.backend.product_category.service.ProductCategoryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/product-categories")
@Validated
public class ProductCategoryController {

    @Autowired
    private ProductCategoryService productCategoryService;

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
    public ResponseEntity<Map<String, Object>> getAllOrdered(
            @PageableDefault(size = 50) Pageable pageable
    ) {
        try {
            Page<ProductCategory> categories = productCategoryService.getAllOrdered(pageable);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", categories.getNumberOfElements());
            response.put("productCategories", categories.getContent());
            response.put("total", categories.getTotalElements());
            response.put("page", categories.getNumber());
            response.put("size", categories.getSize());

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
    public ResponseEntity<Map<String, Object>> getActiveOrdered() {
        try {
            List<ProductCategory> categories = productCategoryService.getActiveOrdered();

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
    public ResponseEntity<Map<String, Object>> getById(@PathVariable Long id) {
        try {
            ProductCategory category = productCategoryService.getById(id);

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
    public ResponseEntity<Map<String, Object>> getByCode(@RequestParam @NotBlank String code) {
        try {
            ProductCategory category = productCategoryService.getByCode(code);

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
}
