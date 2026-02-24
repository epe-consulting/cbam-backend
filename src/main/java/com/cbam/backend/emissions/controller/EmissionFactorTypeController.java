package com.cbam.backend.emissions.controller;

import com.cbam.backend.emissions.persistence.entity.EmissionFactorType;
import com.cbam.backend.emissions.service.EmissionFactorTypeService;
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

import web.dto.request.CreateEmissionFactorTypeRequest;

@RestController
@RequestMapping("/emission-factor-types")
public class EmissionFactorTypeController {

    @Autowired
    private EmissionFactorTypeService emissionFactorTypeService;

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
    public ResponseEntity<Map<String, Object>> create(@Valid @RequestBody CreateEmissionFactorTypeRequest request) {
        try {
            EmissionFactorType emissionFactorType = emissionFactorTypeService.create(request, getCurrentUsername(), isAdmin());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Emission factor type created successfully");
            response.put("emissionFactorType", Map.of(
                    "id", emissionFactorType.getId(),
                    "emissionFactorType", emissionFactorType.getEmissionFactorType()
            ));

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
            emissionFactorTypeService.deleteById(id, getCurrentUsername(), isAdmin());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Emission factor type deleted successfully");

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
            Page<EmissionFactorType> emissionFactorTypes = emissionFactorTypeService.getAll(getCurrentUsername(), isAdmin(), pageable);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("emissionFactorTypes", emissionFactorTypes.getContent());
            response.put("count", emissionFactorTypes.getNumberOfElements());
            response.put("total", emissionFactorTypes.getTotalElements());
            response.put("page", emissionFactorTypes.getNumber());
            response.put("size", emissionFactorTypes.getSize());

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
            EmissionFactorType emissionFactorType = emissionFactorTypeService.getById(id, getCurrentUsername(), isAdmin());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("emissionFactorType", emissionFactorType);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }
    }

    @GetMapping("/name/{emissionFactorType}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<Map<String, Object>> getByEmissionFactorType(@PathVariable String emissionFactorType) {
        try {
            EmissionFactorType found = emissionFactorTypeService.getByEmissionFactorType(emissionFactorType, getCurrentUsername(), isAdmin());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("emissionFactorType", found);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }
    }
}
