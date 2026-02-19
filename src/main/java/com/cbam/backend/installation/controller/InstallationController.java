package com.cbam.backend.installation.controller;

import com.cbam.backend.installation.persistence.entity.Installation;
import com.cbam.backend.installation.service.InstallationService;
import com.cbam.backend.users.persistence.entity.User;
import com.cbam.backend.users.service.UserService;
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
import java.util.Map;

@RestController
@RequestMapping("/installations")
public class InstallationController {

    @Autowired
    private InstallationService installationService;

    @Autowired
    private UserService userService;

    @GetMapping("/company/{companyId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getByCompany(@PathVariable Long companyId) {
        try {
            assertCompanyAccess(companyId);
            List<Installation> installations = installationService.getByCompanyId(companyId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("installations", installations.stream().map(this::toMap).toList());
            return ResponseEntity.ok(response);
        } catch (AccessDeniedException e) {
            return forbidden(e.getMessage());
        } catch (RuntimeException e) {
            return error(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/company/{companyId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> create(
            @PathVariable Long companyId,
            @RequestBody Map<String, String> body) {
        try {
            assertCompanyAccess(companyId);
            Installation inst = installationService.create(companyId, body);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("installation", toMap(inst));
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (AccessDeniedException e) {
            return forbidden(e.getMessage());
        } catch (RuntimeException e) {
            return error(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> update(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        try {
            Installation existing = installationService.getById(id);
            assertCompanyAccess(existing.getCompanyId());

            Installation inst = installationService.update(id, body);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("installation", toMap(inst));
            return ResponseEntity.ok(response);
        } catch (AccessDeniedException e) {
            return forbidden(e.getMessage());
        } catch (RuntimeException e) {
            return error(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable Long id) {
        try {
            Installation existing = installationService.getById(id);
            assertCompanyAccess(existing.getCompanyId());

            installationService.delete(id);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Installation deleted");
            return ResponseEntity.ok(response);
        } catch (AccessDeniedException e) {
            return forbidden(e.getMessage());
        } catch (RuntimeException e) {
            return error(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    private void assertCompanyAccess(Long companyId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        if (!isAdmin) {
            User user = userService.getUserByUsername(auth.getName());
            if (user.getCompanyId() == null || !user.getCompanyId().equals(companyId)) {
                throw new AccessDeniedException("You can only manage installations for your own company");
            }
        }
    }

    private Map<String, Object> toMap(Installation inst) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", inst.getId());
        map.put("companyId", inst.getCompanyId());
        map.put("installationName", inst.getInstallationName() != null ? inst.getInstallationName() : "");
        map.put("address", inst.getAddress() != null ? inst.getAddress() : "");
        map.put("country", inst.getCountry() != null ? inst.getCountry() : "");
        map.put("unLocode", inst.getUnLocode() != null ? inst.getUnLocode() : "");
        map.put("latitude", inst.getLatitude());
        map.put("longitude", inst.getLongitude());
        map.put("cbamRegistryInstallationId", inst.getCbamRegistryInstallationId() != null ? inst.getCbamRegistryInstallationId() : "");
        map.put("createdAt", inst.getCreatedAt());
        map.put("modifiedAt", inst.getModifiedAt());
        return map;
    }

    private ResponseEntity<Map<String, Object>> forbidden(String msg) {
        Map<String, Object> r = new HashMap<>();
        r.put("success", false);
        r.put("message", msg);
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(r);
    }

    private ResponseEntity<Map<String, Object>> error(String msg, HttpStatus status) {
        Map<String, Object> r = new HashMap<>();
        r.put("success", false);
        r.put("message", msg);
        return ResponseEntity.status(status).body(r);
    }
}
