package com.cbam.backend.calculation.controller;

import com.cbam.backend.calculation.dto.CalculationProductResponse;
import com.cbam.backend.calculation.persistence.entity.CalculationProduct;
import com.cbam.backend.calculation.service.CalculationProductService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/calculation-products")
@Validated
public class CalculationProductController {

    @Autowired
    private CalculationProductService calculationProductService;

    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> createOrUpdate(@Valid @RequestBody CalculationProduct calculationProduct) {
        try {
            CalculationProduct saved = calculationProductService.createOrUpdate(calculationProduct);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Calculation product saved successfully");
            response.put("calculationProduct", CalculationProductResponse.from(saved));

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @GetMapping("/{calculationId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getByCalculationId(@PathVariable Long calculationId) {
        try {
            CalculationProduct cp = calculationProductService.getByCalculationId(calculationId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("calculationProduct", CalculationProductResponse.from(cp));

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    @GetMapping("/category/{productCategoryId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getByProductCategoryId(@PathVariable Long productCategoryId) {
        try {
            List<CalculationProduct> list = calculationProductService.getByProductCategoryId(productCategoryId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", list.size());
            response.put("calculationProducts", list.stream().map(CalculationProductResponse::from).toList());

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @GetMapping("/company/{companyId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getByCompanyId(@PathVariable Long companyId) {
        try {
            List<CalculationProduct> list = calculationProductService.getByCompanyId(companyId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", list.size());
            response.put("calculationProducts", list.stream().map(CalculationProductResponse::from).toList());

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getByCreatedByUserId(@PathVariable Long userId) {
        try {
            List<CalculationProduct> list = calculationProductService.getByCreatedByUserId(userId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", list.size());
            response.put("calculationProducts", list.stream().map(CalculationProductResponse::from).toList());

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @DeleteMapping("/{calculationId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> deleteByCalculationId(@PathVariable @NotNull Long calculationId) {
        try {
            // Ensure it exists first to return a clean 404 when missing
            calculationProductService.getByCalculationId(calculationId);

            // JpaRepository.deleteById exists; keeping controller consistent with your current style
            // If you want this as a dedicated service method, tell me and I'll add it there.
            // For now, simplest is to call repository via service later.
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Delete endpoint is declared but not implemented in service yet");
            return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).body(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }
}
