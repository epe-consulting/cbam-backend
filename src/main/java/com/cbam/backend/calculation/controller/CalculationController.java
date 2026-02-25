package com.cbam.backend.calculation.controller;

import com.cbam.backend.calculation.persistence.entity.Calculation;
import com.cbam.backend.calculation.service.CalculationService;
import com.cbam.backend.common.exceptions.ApiException;
import web.dto.request.UpdateCalculationWizardRequest;
import web.dto.response.CalculationResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/calculations")
@Validated
public class CalculationController {

    @Autowired
    private CalculationService calculationService;

    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> create(@RequestBody Calculation calculation) {
        try {
            Calculation saved = calculationService.create(calculation);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Calculation created successfully");
            response.put("calculation", saved);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getAll(
            @PageableDefault(size = 50) Pageable pageable
    ) {
        try {
            Page<Calculation> calculations = calculationService.getAll(pageable);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", calculations.getNumberOfElements());
            response.put("calculations", calculations.getContent());
            response.put("total", calculations.getTotalElements());
            response.put("page", calculations.getNumber());
            response.put("size", calculations.getSize());

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Updates wizard state (currentStep and/or status). Use after Next/Back or when marking complete.
     */
    @PatchMapping("/{id}/wizard")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> updateWizardState(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCalculationWizardRequest body
    ) {
        try {
            Calculation updated = calculationService.updateWizardState(
                    id,
                    body.getCurrentStep(),
                    body.getCurrentPassCode(),
                    body.getStatus()
            );
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("calculation", CalculationResponse.from(updated));
            return ResponseEntity.ok(response);
        } catch (AccessDeniedException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getById(@PathVariable Long id) {
        try {
            Calculation calculation = calculationService.getByIdForCurrentUser(id);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("calculation", calculation);

            return ResponseEntity.ok(response);
        } catch (AccessDeniedException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable Long id) {
        try {
            calculationService.deleteByIdForCurrentUser(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Calculation deleted successfully");
            return ResponseEntity.ok(response);
        } catch (AccessDeniedException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }
    }

    @GetMapping("/company/{companyId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getByCompanyId(@PathVariable Long companyId) {
        try {
            List<Calculation> calculations = calculationService.getByCompanyIdForCurrentUser(companyId);
            List<CalculationResponse> list = calculations.stream().map(CalculationResponse::from).toList();

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", list.size());
            response.put("calculations", list);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getByCreatedByUserId(@PathVariable Long userId) {
        try {
            List<Calculation> calculations = calculationService.getByCreatedByUserIdForCurrentUser(userId);
            List<CalculationResponse> list = calculations.stream().map(CalculationResponse::from).toList();

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", list.size());
            response.put("calculations", list);

            return ResponseEntity.ok(response);
        } catch (AccessDeniedException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse);
        } catch (ApiException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(e.getStatus()).body(errorResponse);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @GetMapping("/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getByStatus(@RequestParam @NotNull Calculation.CalculationStatus status) {
        try {
            List<Calculation> calculations = calculationService.getByStatus(status);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", calculations.size());
            response.put("calculations", calculations);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @GetMapping("/company-status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getByCompanyIdAndStatus(
            @RequestParam Long companyId,
            @RequestParam @NotNull Calculation.CalculationStatus status
    ) {
        try {
            List<Calculation> calculations = calculationService.getByCompanyIdAndStatus(companyId, status);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", calculations.size());
            response.put("calculations", calculations);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }
}
