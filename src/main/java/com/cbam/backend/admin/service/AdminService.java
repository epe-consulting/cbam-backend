package com.cbam.backend.admin.service;

import com.cbam.backend.common.exceptions.ConflictException;
import com.cbam.backend.common.exceptions.NotFoundException;
import com.cbam.backend.common.service.AbstractLoggingService;
import com.cbam.backend.common.exceptions.BadRequestException;
import web.dto.request.CreateAdminUserRequest;
import com.cbam.backend.admin.persistence.entity.Admin;
import com.cbam.backend.admin.repository.AdminRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminService extends AbstractLoggingService {
    
    @Autowired
    private AdminRepository adminRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Transactional
    public Admin createAdmin(CreateAdminUserRequest request) throws BadRequestException {
        // Check if username already exists
        if (adminRepository.existsByUsername(request.getUsername())) {
            log.error("Username already exists: {}", request.getUsername());
            throw new ConflictException("Username already exists: " + request.getUsername());
        }
        
        // Check if email already exists
        if (adminRepository.existsByEmail(request.getEmail())) {
            log.error("Email already exists: {}", request.getEmail());
            throw new ConflictException("Email already exists: " + request.getEmail());
        }

        try {
            // Create new admin
            Admin admin = new Admin();
            admin.setUsername(request.getUsername());
            admin.setEmail(request.getEmail());
            admin.setPassword(passwordEncoder.encode(request.getPassword()));

            Admin saved = adminRepository.save(admin);
            log.info("Admin created: id={} username={}", saved.getId(), saved.getUsername());
            return saved;
        } catch (Exception e) {
            log.error("Error creating admin: {}", e.getMessage());
            throw new RuntimeException("Error creating admin: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public Page<Admin> getAllAdmins(Pageable pageable) {
        return adminRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Admin getById(Long id) {
        return adminRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Admin not found: " + id));
    }

    @Transactional(readOnly = true)
    public Admin getByUsername(String username) {
        return adminRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("Admin not found: " + username));
    }

    @Transactional(readOnly = true)
    public Admin getByEmail(String email) {
        return adminRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Admin not found: " + email));
    }
}
