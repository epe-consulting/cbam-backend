package com.cbam.backend.emissions.controller;

import com.cbam.backend.emissions.persistence.entity.Denominator;
import com.cbam.backend.emissions.service.DenominatorService;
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

import web.dto.request.CreateDenominatorRequest;

@RestController
@RequestMapping("/denominators")
public class DenominatorController {

    @Autowired
    private DenominatorService denominatorService;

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
    public ResponseEntity<Map<String, Object>> create(@Valid @RequestBody CreateDenominatorRequest request) {
        try {
            Denominator denominator = denominatorService.create(request, getCurrentUsername(), isAdmin());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Denominator created successfully");
            response.put("denominator", Map.of(
                    "id", denominator.getId(),
                    "denominator", denominator.getDenominator()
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
            denominatorService.deleteById(id, getCurrentUsername(), isAdmin());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Denominator deleted successfully");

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
            Page<Denominator> denominators = denominatorService.getAll(getCurrentUsername(), isAdmin(), pageable);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("denominators", denominators.getContent());
            response.put("count", denominators.getNumberOfElements());
            response.put("total", denominators.getTotalElements());
            response.put("page", denominators.getNumber());
            response.put("size", denominators.getSize());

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
            Denominator denominator = denominatorService.getById(id, getCurrentUsername(), isAdmin());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("denominator", denominator);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }
    }

    @GetMapping("/name/{denominator}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<Map<String, Object>> getByName(@PathVariable String denominator) {
        try {
            Denominator found = denominatorService.getByName(denominator, getCurrentUsername(), isAdmin());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("denominator", found);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }
    }
}
