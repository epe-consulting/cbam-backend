package com.cbam.backend.emissions.service;

import com.cbam.backend.common.exceptions.ConflictException;
import com.cbam.backend.common.exceptions.NotFoundException;
import com.cbam.backend.common.service.AbstractLoggingService;
import com.cbam.backend.emissions.persistence.entity.Nominator;
import com.cbam.backend.emissions.repository.NominatorRepository;
import com.cbam.backend.users.persistence.entity.User;
import com.cbam.backend.users.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import web.dto.request.CreateNominatorRequest;

import java.util.List;

@Service
public class NominatorService extends AbstractLoggingService {

    @Autowired
    private NominatorRepository nominatorRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public Nominator create(CreateNominatorRequest request, String currentUsername, boolean isAdmin) {
        if (nominatorRepository.existsByNominator(request.getNominator())) {
            log.error("Nominator already exists: {}", request.getNominator());
            throw new ConflictException("Nominator already exists: " + request.getNominator());
        }

        Nominator nominator = new Nominator();
        nominator.setNominator(request.getNominator());
        if (!isAdmin) {
            User currentUser = userRepository.findByUsername(currentUsername)
                    .orElseThrow(() -> new NotFoundException("Current user not found: " + currentUsername));
            nominator.setCreatedByUser(currentUser);
        }

        Nominator saved = nominatorRepository.save(nominator);
        log.info("Nominator created: id={} nominator={} by={}", saved.getId(), saved.getNominator(), isAdmin ? "admin" : currentUsername);
        return saved;
    }

    @Transactional
    public void deleteById(Long id, String currentUsername, boolean isAdmin) {
        Nominator nominator = nominatorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Nominator not found: " + id));

        if (isAdmin) {
            nominatorRepository.delete(nominator);
            log.info("Nominator deleted by admin: id={}", id);
            return;
        }

        if (nominator.getCreatedByUser() == null) {
            throw new AccessDeniedException("Only an administrator can delete this nominator.");
        }

        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new NotFoundException("Current user not found: " + currentUsername));
        if (!currentUser.getId().equals(nominator.getCreatedByUser().getId())) {
            throw new AccessDeniedException("You can only delete nominators that you created.");
        }

        nominatorRepository.delete(nominator);
        log.info("Nominator deleted by creator: id={} user={}", id, currentUsername);
    }

    @Transactional(readOnly = true)
    public Page<Nominator> getAll(String currentUsername, boolean isAdmin, Pageable pageable) {
        if (isAdmin) {
            return nominatorRepository.findAll(pageable);
        }
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new NotFoundException("Current user not found: " + currentUsername));
        return nominatorRepository.findByCreatedByUserIsNullOrCreatedByUser_IdOrderById(currentUser.getId(), pageable);
    }

    @Transactional(readOnly = true)
    public Nominator getById(Long id, String currentUsername, boolean isAdmin) {
        Nominator nominator = nominatorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Nominator not found: " + id));
        if (isAdmin) {
            return nominator;
        }
        if (nominator.getCreatedByUser() == null) {
            return nominator;
        }
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new NotFoundException("Current user not found: " + currentUsername));
        if (nominator.getCreatedByUser().getId().equals(currentUser.getId())) {
            return nominator;
        }
        throw new NotFoundException("Nominator not found: " + id);
    }

    @Transactional(readOnly = true)
    public Nominator getByName(String nominatorName, String currentUsername, boolean isAdmin) {
        Nominator nominator = nominatorRepository.findByNominator(nominatorName)
                .orElseThrow(() -> new NotFoundException("Nominator not found: " + nominatorName));
        if (isAdmin) {
            return nominator;
        }
        if (nominator.getCreatedByUser() == null) {
            return nominator;
        }
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new NotFoundException("Current user not found: " + currentUsername));
        if (nominator.getCreatedByUser().getId().equals(currentUser.getId())) {
            return nominator;
        }
        throw new NotFoundException("Nominator not found: " + nominatorName);
    }
}
