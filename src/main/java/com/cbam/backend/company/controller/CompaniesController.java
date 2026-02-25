package com.cbam.backend.company.controller;

import com.cbam.backend.company.persistence.entity.Companies;
import com.cbam.backend.company.service.CompaniesService;
import com.cbam.backend.users.persistence.entity.User;
import com.cbam.backend.users.service.UserService;
import jakarta.validation.constraints.NotBlank;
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

    @Autowired
    private UserService userService;

    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> createCompany(
            @RequestParam @NotBlank String name,
            @RequestParam(required = false) String country) {
        try {
            Companies company = companiesService.createCompany(name, country);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Company created successfully");
            response.put("company", toCompanyMap(company));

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
    public ResponseEntity<Map<String, Object>> getAllCompanies(
            @PageableDefault(size = 50) Pageable pageable
    ) {
        try {
            Page<Companies> companies = companiesService.getAllCompanies(pageable);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("companies", companies.getContent());
            response.put("count", companies.getNumberOfElements());
            response.put("total", companies.getTotalElements());
            response.put("page", companies.getNumber());
            response.put("size", companies.getSize());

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

    /**
     * Updates a company. Users can update their own company; admins can update any company.
     */
    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> updateCompany(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            boolean isAdmin = auth.getAuthorities().stream()
                    .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
            if (!isAdmin) {
                User currentUser = userService.getUserByUsername(auth.getName());
                if (currentUser.getCompanyId() == null || !currentUser.getCompanyId().equals(id)) {
                    throw new AccessDeniedException("You can only update your own company");
                }
            }

            Companies company = companiesService.updateCompany(
                    id,
                    body.get("name"),
                    body.get("country"),
                    body.get("registrationNumber"),
                    body.get("contactPerson"));

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Company updated successfully");
            response.put("company", toCompanyMap(company));
            return ResponseEntity.ok(response);
        } catch (AccessDeniedException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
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

    private Map<String, Object> toCompanyMap(Companies company) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", company.getId());
        map.put("name", company.getName());
        map.put("country", company.getCountry() != null ? company.getCountry() : "");
        map.put("registrationNumber", company.getRegistrationNumber() != null ? company.getRegistrationNumber() : "");
        map.put("contactPerson", company.getContactPerson() != null ? company.getContactPerson() : "");
        map.put("createdAt", company.getCreatedAt());
        map.put("modifiedAt", company.getModifiedAt());
        return map;
    }
}
