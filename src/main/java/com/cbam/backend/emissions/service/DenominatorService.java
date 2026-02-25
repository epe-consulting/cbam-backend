package com.cbam.backend.emissions.service;

import com.cbam.backend.common.exceptions.ConflictException;
import com.cbam.backend.common.exceptions.NotFoundException;
import com.cbam.backend.common.service.AbstractLoggingService;
import com.cbam.backend.emissions.persistence.entity.Denominator;
import com.cbam.backend.emissions.repository.DenominatorRepository;
import com.cbam.backend.users.persistence.entity.User;
import com.cbam.backend.users.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import web.dto.request.CreateDenominatorRequest;

import java.util.List;

@Service
public class DenominatorService extends AbstractLoggingService {

    @Autowired
    private DenominatorRepository denominatorRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public Denominator create(CreateDenominatorRequest request, String currentUsername, boolean isAdmin) {
        if (denominatorRepository.existsByDenominator(request.getDenominator())) {
            log.error("Denominator already exists: {}", request.getDenominator());
            throw new ConflictException("Denominator already exists: " + request.getDenominator());
        }

        Denominator denominator = new Denominator();
        denominator.setDenominator(request.getDenominator());
        if (!isAdmin) {
            User currentUser = userRepository.findByUsername(currentUsername)
                    .orElseThrow(() -> new NotFoundException("Current user not found: " + currentUsername));
            denominator.setCreatedByUser(currentUser);
        }
        // isAdmin -> createdByUser stays null (all users can see; only admin can delete)

        Denominator saved = denominatorRepository.save(denominator);
        log.info("Denominator created: id={} denominator={} by={}", saved.getId(), saved.getDenominator(), isAdmin ? "admin" : currentUsername);
        return saved;
    }

    @Transactional
    public void deleteById(Long id, String currentUsername, boolean isAdmin) {
        Denominator denominator = denominatorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Denominator not found: " + id));

        if (isAdmin) {
            denominatorRepository.delete(denominator);
            log.info("Denominator deleted by admin: id={}", id);
            return;
        }

        if (denominator.getCreatedByUser() == null) {
            throw new AccessDeniedException("Only an administrator can delete this denominator.");
        }

        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new NotFoundException("Current user not found: " + currentUsername));
        if (!currentUser.getId().equals(denominator.getCreatedByUser().getId())) {
            throw new AccessDeniedException("You can only delete denominators that you created.");
        }

        denominatorRepository.delete(denominator);
        log.info("Denominator deleted by creator: id={} user={}", id, currentUsername);
    }

    @Transactional(readOnly = true)
    public Page<Denominator> getAll(String currentUsername, boolean isAdmin, Pageable pageable) {
        if (isAdmin) {
            return denominatorRepository.findAll(pageable);
        }
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new NotFoundException("Current user not found: " + currentUsername));
        return denominatorRepository.findByCreatedByUserIsNullOrCreatedByUser_IdOrderById(currentUser.getId(), pageable);
    }

    @Transactional(readOnly = true)
    public Denominator getById(Long id, String currentUsername, boolean isAdmin) {
        Denominator denominator = denominatorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Denominator not found: " + id));
        if (isAdmin) {
            return denominator;
        }
        if (denominator.getCreatedByUser() == null) {
            return denominator; // admin-created, all users can see
        }
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new NotFoundException("Current user not found: " + currentUsername));
        if (denominator.getCreatedByUser().getId().equals(currentUser.getId())) {
            return denominator;
        }
        throw new NotFoundException("Denominator not found: " + id); // hide existence from other users
    }

    @Transactional(readOnly = true)
    public Denominator getByName(String denominatorName, String currentUsername, boolean isAdmin) {
        Denominator denominator = denominatorRepository.findByDenominator(denominatorName)
                .orElseThrow(() -> new NotFoundException("Denominator not found: " + denominatorName));
        if (isAdmin) {
            return denominator;
        }
        if (denominator.getCreatedByUser() == null) {
            return denominator;
        }
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new NotFoundException("Current user not found: " + currentUsername));
        if (denominator.getCreatedByUser().getId().equals(currentUser.getId())) {
            return denominator;
        }
        throw new NotFoundException("Denominator not found: " + denominatorName);
    }
}
