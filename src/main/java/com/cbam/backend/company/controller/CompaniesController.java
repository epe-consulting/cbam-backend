package com.cbam.backend.company.controller;

import com.cbam.backend.company.persistence.entity.Companies;
import com.cbam.backend.company.service.CompaniesService;
import jakarta.validation.constraints.NotBlank;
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
@RequestMapping("/companies")
@Validated
public class CompaniesController {

    @Autowired
    private CompaniesService companiesService;

    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> createCompany(@RequestParam @NotBlank String name) {
        try {
            Companies company = companiesService.createCompany(name);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Company created successfully");
            response.put("company", Map.of(
                    "id", company.getId(),
                    "name", company.getName(),
                    "createdAt", company.getCreatedAt(),
                    "modifiedAt", company.getModifiedAt()
            ));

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
    public ResponseEntity<Map<String, Object>> getAllCompanies() {
        try {
            List<Companies> companies = companiesService.getAllCompanies();

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("companies", companies);
            response.put("count", companies.size());

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getCompanyById(@PathVariable Long id) {
        try {
            Companies company = companiesService.getById(id);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("company", company);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }
    }

    @GetMapping("/name")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getCompanyByName(@RequestParam String name) {
        try {
            Companies company = companiesService.getByName(name);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("company", company);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }
    }
}
