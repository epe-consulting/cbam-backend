package com.cbam.backend.emissions.controller;

import com.cbam.backend.emissions.persistence.entity.EmissionFactorValue;
import com.cbam.backend.emissions.service.EmissionFactorValueService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import web.dto.request.CreateEmissionFactorValueRequest;

@RestController
@RequestMapping("/emission-factor-values")
public class EmissionFactorValueController {

    @Autowired
    private EmissionFactorValueService emissionFactorValueService;

    private static String getCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? (String) auth.getPrincipal() : null;
    }

    private static boolean isAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }

    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<Map<String, Object>> create(@Valid @RequestBody CreateEmissionFactorValueRequest request) {
        try {
            EmissionFactorValue emissionFactorValue = emissionFactorValueService.create(request, getCurrentUsername(), isAdmin());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Emission factor value created successfully");
            response.put("emissionFactorValue", emissionFactorValue);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<Map<String, Object>> deleteById(@PathVariable Long id) {
        try {
            emissionFactorValueService.deleteById(id, getCurrentUsername(), isAdmin());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Emission factor value deleted successfully");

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

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<Map<String, Object>> getAll(
            @PageableDefault(size = 50) Pageable pageable
    ) {
        try {
            Page<EmissionFactorValue> emissionFactorValues = emissionFactorValueService.getAll(getCurrentUsername(), isAdmin(), pageable);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("emissionFactorValues", emissionFactorValues.getContent());
            response.put("count", emissionFactorValues.getNumberOfElements());
            response.put("total", emissionFactorValues.getTotalElements());
            response.put("page", emissionFactorValues.getNumber());
            response.put("size", emissionFactorValues.getSize());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<Map<String, Object>> getById(@PathVariable Long id) {
        try {
            EmissionFactorValue emissionFactorValue = emissionFactorValueService.getById(id, getCurrentUsername(), isAdmin());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("emissionFactorValue", emissionFactorValue);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }
    }

    @GetMapping("/year/{year}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<Map<String, Object>> getByYear(@PathVariable Integer year) {
        try {
            List<EmissionFactorValue> emissionFactorValues = emissionFactorValueService.getByYear(year, getCurrentUsername(), isAdmin());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("emissionFactorValues", emissionFactorValues);
            response.put("count", emissionFactorValues.size());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @GetMapping("/source-name/{sourceName}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<Map<String, Object>> getBySourceName(@PathVariable String sourceName) {
        try {
            List<EmissionFactorValue> emissionFactorValues = emissionFactorValueService.getBySourceName(sourceName, getCurrentUsername(), isAdmin());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("emissionFactorValues", emissionFactorValues);
            response.put("count", emissionFactorValues.size());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @GetMapping("/location/{location}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<Map<String, Object>> getByLocation(@PathVariable String location) {
        try {
            List<EmissionFactorValue> emissionFactorValues = emissionFactorValueService.getByLocation(location, getCurrentUsername(), isAdmin());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("emissionFactorValues", emissionFactorValues);
            response.put("count", emissionFactorValues.size());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}
