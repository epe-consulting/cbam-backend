package com.cbam.backend.users.controller;

import web.dto.request.CreateUserRequest;
import com.cbam.backend.company.persistence.entity.Companies;
import com.cbam.backend.users.persistence.entity.User;
import com.cbam.backend.users.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/users")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> createUser(@Valid @RequestBody CreateUserRequest request) {
        try {
            User user = userService.createUser(request);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "User created successfully");
            response.put("user", toUserMap(user));
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getAllUsers(
            @PageableDefault(size = 50) Pageable pageable
    ) {
        Map<String, Object> response = new HashMap<>();

        try {
            Page<User> users = userService.getAllUsers(pageable);

            response.put("success", true);
            response.put("count", users.getNumberOfElements());
            response.put("total", users.getTotalElements());
            response.put("page", users.getNumber());
            response.put("size", users.getSize());
            response.put(
                    "users",
                    users.getContent().stream().map(this::toUserMap).toList()
            );

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getCurrentUser() {
        Map<String, Object> response = new HashMap<>();

        try {
            // Get username from SecurityContext (set by JwtAuthenticationFilter)
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            
            // Get user from database
            return getMapResponseEntity(username, response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }

    /**
     * Updates the current user's profile (email, username).
     */
    @PatchMapping("/me")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> updateCurrentUser(@RequestBody Map<String, String> body) {
        Map<String, Object> response = new HashMap<>();
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String currentUsername = authentication.getName();
            User user = userService.getUserByUsername(currentUsername);

            User updated = userService.updateUser(user, body.get("email"), body.get("username"));

            response.put("success", true);
            response.put("message", "Profile updated successfully");
            response.put("user", toUserMap(updated));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getUserById(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = (User) userService.getById(id);

            response.put("success", true);
            response.put("user", toUserMap(user));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }

    @GetMapping("/email")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getUserByEmail(@RequestParam String email) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = (User) userService.getByEmail(email);

            response.put("success", true);
            response.put("user", toUserMap(user));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }

    @GetMapping("/username/{username}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getUserByUsername(@PathVariable String username) {
        Map<String, Object> response = new HashMap<>();
        try {
            return getMapResponseEntity(username, response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }

    private Map<String, Object> toUserMap(User user) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", user.getId());
        map.put("username", user.getUsername());
        map.put("email", user.getEmail());
        Companies c = user.getCompany();
        map.put("companyName", c != null && c.getName() != null ? c.getName() : "");
        map.put("companyCountry", c != null && c.getCountry() != null ? c.getCountry() : "");
        map.put("companyRegistrationNumber", c != null && c.getRegistrationNumber() != null ? c.getRegistrationNumber() : "");
        map.put("companyContactPerson", c != null && c.getContactPerson() != null ? c.getContactPerson() : "");
        map.put("companyId", user.getCompanyId());
        map.put("createdAt", user.getCreatedAt());
        map.put("modifiedAt", user.getModifiedAt());
        return map;
    }

    private ResponseEntity<Map<String, Object>> getMapResponseEntity(String username, Map<String, Object> response) {
        User user = userService.getUserByUsername(username);
        response.put("success", true);
        response.put("user", toUserMap(user));
        return ResponseEntity.ok(response);
    }
}
