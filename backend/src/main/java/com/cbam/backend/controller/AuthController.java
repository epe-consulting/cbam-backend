package com.cbam.backend.controller;

import com.cbam.backend.dto.LoginRequest;
import com.cbam.backend.model.Admin;
import com.cbam.backend.model.User;
import com.cbam.backend.repository.AdminRepository;
import com.cbam.backend.repository.UserRepository;
import com.cbam.backend.security.JwtTokenProvider;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private AdminRepository adminRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtTokenProvider tokenProvider;
    
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            // Try to find as Admin first
            Admin admin = adminRepository.findByUsername(loginRequest.getUsername()).orElse(null);
            if (admin != null) {
                if (!passwordEncoder.matches(loginRequest.getPassword(), admin.getPassword())) {
                    throw new RuntimeException("Invalid username or password");
                }
                
                String token = tokenProvider.generateToken(admin.getUsername(), "ADMIN");
                
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("token", token);
                response.put("user", Map.of(
                    "id", admin.getId(),
                    "username", admin.getUsername(),
                    "email", admin.getEmail(),
                    "role", "ADMIN"
                ));
                
                return ResponseEntity.ok(response);
            }
            
            // Try to find as User
            User user = userRepository.findByUsername(loginRequest.getUsername())
                    .orElseThrow(() -> new RuntimeException("Invalid username or password"));
            
            if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
                throw new RuntimeException("Invalid username or password");
            }
            
            String token = tokenProvider.generateToken(user.getUsername(), "USER");
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("token", token);
            response.put("user", Map.of(
                "id", user.getId(),
                "username", user.getUsername(),
                "email", user.getEmail(),
                "role", "USER",
                "companyName", user.getCompanyName() != null ? user.getCompanyName() : ""
            ));
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(401).body(errorResponse);
        }
    }
}

