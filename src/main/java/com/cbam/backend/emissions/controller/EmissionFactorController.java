package com.cbam.backend.emissions.controller;

import com.cbam.backend.common.i18n.NameTranslationService;
import com.cbam.backend.common.i18n.SupportedLanguages;
import com.cbam.backend.emissions.persistence.entity.EmissionFactor;
import com.cbam.backend.emissions.service.EmissionFactorService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import web.dto.request.CreateEmissionFactorRequest;

@RestController
@RequestMapping("/emission-factors")
public class EmissionFactorController {

    @Autowired
    private EmissionFactorService emissionFactorService;

    /**
     * Display labels for the lookup lists. The lists themselves stay the original values (they are
     * sent back as filters and stored); "labels" maps each value to its name in the request language
     * (emission_factor_name_translation, pre/039), or to itself when there is no translation.
     */
    @Autowired
    private NameTranslationService nameTranslationService;

    private Map<String, String> labels(List<String> values, Locale locale) {
        return nameTranslationService.emissionFactorLabels(values, SupportedLanguages.of(locale));
    }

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
    public ResponseEntity<Map<String, Object>> create(@Valid @RequestBody CreateEmissionFactorRequest request) {
        try {
            EmissionFactor emissionFactor = emissionFactorService.create(request, getCurrentUsername(), isAdmin());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Emission factor created successfully");
            response.put("emissionFactor", emissionFactor);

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
            emissionFactorService.deleteById(id, getCurrentUsername(), isAdmin());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Emission factor deleted successfully");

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
    public ResponseEntity<Map<String, Object>> getAll() {
        try {
            List<EmissionFactor> emissionFactors = emissionFactorService.getAll(getCurrentUsername(), isAdmin());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("emissionFactors", emissionFactors);
            response.put("count", emissionFactors.size());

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
            EmissionFactor emissionFactor = emissionFactorService.getById(id, getCurrentUsername(), isAdmin());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("emissionFactor", emissionFactor);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }
    }

    @GetMapping("/sector/{sector}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<Map<String, Object>> getBySector(@PathVariable String sector) {
        try {
            List<EmissionFactor> emissionFactors = emissionFactorService.getBySector(sector, getCurrentUsername(), isAdmin());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("emissionFactors", emissionFactors);
            response.put("count", emissionFactors.size());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @GetMapping("/sector/{sector}/subsector/{subsector}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<Map<String, Object>> getBySectorAndSubsector(
            @PathVariable String sector,
            @PathVariable String subsector) {
        try {
            List<EmissionFactor> emissionFactors = emissionFactorService.getBySectorAndSubsector(sector, subsector, getCurrentUsername(), isAdmin());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("emissionFactors", emissionFactors);
            response.put("count", emissionFactors.size());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @GetMapping("/sector/{sector}/subsector/{subsector}/subsubsector/{subsubsector}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<Map<String, Object>> getBySectorAndSubsectorAndSubsubsector(
            @PathVariable String sector,
            @PathVariable String subsector,
            @PathVariable String subsubsector) {
        try {
            List<EmissionFactor> emissionFactors = emissionFactorService.getBySectorAndSubsectorAndSubsubsector(sector, subsector, subsubsector, getCurrentUsername(), isAdmin());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("emissionFactors", emissionFactors);
            response.put("count", emissionFactors.size());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @GetMapping("/name/{emissionFactorName}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<Map<String, Object>> getByEmissionFactorName(@PathVariable String emissionFactorName) {
        try {
            List<EmissionFactor> emissionFactors = emissionFactorService.getByEmissionFactorName(emissionFactorName, getCurrentUsername(), isAdmin());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("emissionFactors", emissionFactors);
            response.put("count", emissionFactors.size());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    // --- Lookup endpoints for fuel-step dropdowns and resolving emission_factor_id ---

    @GetMapping("/lookup/sectors")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<Map<String, Object>> getLookupSectors(Locale locale) {
        try {
            List<String> sectors = emissionFactorService.getLookupSectors();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("sectors", sectors);
            response.put("labels", labels(sectors, locale));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @GetMapping("/lookup/subsectors")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<Map<String, Object>> getLookupSubsectors(@RequestParam String sector, Locale locale) {
        try {
            List<String> subsectors = emissionFactorService.getLookupSubsectors(sector);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("subsectors", subsectors);
            response.put("labels", labels(subsectors, locale));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @GetMapping("/lookup/subsubsectors")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<Map<String, Object>> getLookupSubsubsectors(
            @RequestParam String sector,
            @RequestParam String subsector,
            Locale locale) {
        try {
            List<String> subsubsectors = emissionFactorService.getLookupSubsubsectors(sector, subsector);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("subsubsectors", subsubsectors);
            response.put("labels", labels(subsubsectors, locale));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @GetMapping("/lookup/emission-factor-names")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<Map<String, Object>> getLookupEmissionFactorNames(
            @RequestParam String sector,
            @RequestParam String subsector,
            @RequestParam(required = false) String subsubsector,
            Locale locale) {
        try {
            List<String> names = emissionFactorService.getLookupEmissionFactorNames(sector, subsector, subsubsector);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("emissionFactorNames", names);
            response.put("labels", labels(names, locale));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @GetMapping("/lookup/denominators")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<Map<String, Object>> getLookupDenominators(
            @RequestParam String sector,
            @RequestParam String subsector,
            @RequestParam(required = false) String subsubsector,
            @RequestParam String emissionFactorName) {
        try {
            List<String> denominators = emissionFactorService.getLookupDenominators(sector, subsector, subsubsector, emissionFactorName);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("denominators", denominators);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @GetMapping("/lookup/id")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<Map<String, Object>> getLookupId(
            @RequestParam String sector,
            @RequestParam String subsector,
            @RequestParam(required = false) String subsubsector,
            @RequestParam String emissionFactorName,
            @RequestParam String denominator) {
        try {
            var lookup = emissionFactorService.findEmissionFactorLookupBySelection(
                    sector, subsector, subsubsector, emissionFactorName, denominator);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("emissionFactorId", lookup.map(EmissionFactorService.EmissionFactorLookupResult::getEmissionFactorId).orElse(null));
            response.put("value", lookup.map(EmissionFactorService.EmissionFactorLookupResult::getValue).orElse(null));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}
