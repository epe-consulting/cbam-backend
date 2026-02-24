package com.cbam.backend.emissions.controller;

import com.cbam.backend.emissions.persistence.entity.Nominator;
import com.cbam.backend.emissions.service.NominatorService;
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

import web.dto.request.CreateNominatorRequest;

@RestController
@RequestMapping("/nominators")
public class NominatorController {

    @Autowired
    private NominatorService nominatorService;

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
    public ResponseEntity<Map<String, Object>> create(@Valid @RequestBody CreateNominatorRequest request) {
        try {
            Nominator nominator = nominatorService.create(request, getCurrentUsername(), isAdmin());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Nominator created successfully");
            response.put("nominator", Map.of(
                    "id", nominator.getId(),
                    "nominator", nominator.getNominator()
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
            nominatorService.deleteById(id, getCurrentUsername(), isAdmin());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Nominator deleted successfully");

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
            Page<Nominator> nominators = nominatorService.getAll(getCurrentUsername(), isAdmin(), pageable);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("nominators", nominators.getContent());
            response.put("count", nominators.getNumberOfElements());
            response.put("total", nominators.getTotalElements());
            response.put("page", nominators.getNumber());
            response.put("size", nominators.getSize());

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
            Nominator nominator = nominatorService.getById(id, getCurrentUsername(), isAdmin());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("nominator", nominator);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }
    }

    @GetMapping("/name/{nominator}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<Map<String, Object>> getByName(@PathVariable String nominator) {
        try {
            Nominator found = nominatorService.getByName(nominator, getCurrentUsername(), isAdmin());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("nominator", found);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }
    }
}
