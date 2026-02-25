package com.cbam.backend.users.service;

import com.cbam.backend.common.exceptions.NotFoundException;
import com.cbam.backend.common.service.AbstractLoggingService;
import com.cbam.backend.company.persistence.entity.Companies;
import com.cbam.backend.company.repository.CompaniesRepository;
import web.dto.request.CreateUserRequest;
import com.cbam.backend.users.persistence.entity.User;
import com.cbam.backend.users.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService extends AbstractLoggingService {
    
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CompaniesRepository companiesRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Transactional
    public User createUser(CreateUserRequest request) {
        // Check if username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            log.error("Username already exists: {}", request.getUsername());
            throw new RuntimeException("Username already exists: " + request.getUsername());
        }
        
        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            log.error("Email already exists: {}", request.getEmail());
            throw new RuntimeException("Email already exists: " + request.getEmail());
        }

        try {
            // Create new user
            User user = new User();
            user.setUsername(request.getUsername());
            user.setEmail(request.getEmail());
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            if (request.getCompanyId() != null) {
                Companies company = companiesRepository.findById(request.getCompanyId())
                        .orElseThrow(() -> new RuntimeException("Company not found: " + request.getCompanyId()));
                user.setCompany(company);
            }

            return userRepository.save(user);
        } catch (Exception e) {
            log.error("Error creating user: {}", e.getMessage());
            throw e;
        }
    }

    public Page<User> getAllUsers(Pageable pageable) {
        try {
            return userRepository.findAll(pageable);
        } catch (Exception e) {
            log.error("Error getting all users: {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @Transactional
    public User getUserByUsername(String username) {
        try {
            return userRepository.findByUsername(username)
                    .orElseThrow(() -> new NotFoundException("User not found: " + username));
        } catch (Exception e) {
            log.error("Error getting user by username: {}", e.getMessage());
            throw e;
        }
    }

    @Transactional(readOnly = true)
    public Object getById(Long id) {
        log.debug("Fetching user id={}", id);
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found: " + id));
    }

    @Transactional
    public User updateUser(User user, String email, String username) {
        if (email != null && !email.isBlank()) {
            String trimmedEmail = email.trim();
            if (!trimmedEmail.equals(user.getEmail()) && userRepository.existsByEmail(trimmedEmail)) {
                throw new RuntimeException("Email already exists: " + trimmedEmail);
            }
            user.setEmail(trimmedEmail);
        }
        if (username != null && !username.isBlank()) {
            String trimmedUsername = username.trim();
            if (!trimmedUsername.equals(user.getUsername()) && userRepository.existsByUsername(trimmedUsername)) {
                throw new RuntimeException("Username already exists: " + trimmedUsername);
            }
            user.setUsername(trimmedUsername);
        }
        User saved = userRepository.save(user);
        log.info("User updated: id={} username={} email={}", saved.getId(), saved.getUsername(), saved.getEmail());
        return saved;
    }

    @Transactional(readOnly = true)
    public Object getByEmail(String email) {
        log.debug("Fetching user email={}", email);
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found: " + email));
    }
}
