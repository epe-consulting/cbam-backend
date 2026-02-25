package com.cbam.backend.emissions.service;

import com.cbam.backend.common.exceptions.ConflictException;
import com.cbam.backend.common.exceptions.NotFoundException;
import com.cbam.backend.common.service.AbstractLoggingService;
import com.cbam.backend.emissions.persistence.entity.EmissionFactorType;
import com.cbam.backend.emissions.repository.EmissionFactorTypeRepository;
import com.cbam.backend.users.persistence.entity.User;
import com.cbam.backend.users.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import web.dto.request.CreateEmissionFactorTypeRequest;

import java.util.List;

@Service
public class EmissionFactorTypeService extends AbstractLoggingService {

    @Autowired
    private EmissionFactorTypeRepository emissionFactorTypeRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public EmissionFactorType create(CreateEmissionFactorTypeRequest request, String currentUsername, boolean isAdmin) {
        if (emissionFactorTypeRepository.existsByEmissionFactorType(request.getEmissionFactorType())) {
            log.error("Emission factor type already exists: {}", request.getEmissionFactorType());
            throw new ConflictException("Emission factor type already exists: " + request.getEmissionFactorType());
        }

        EmissionFactorType emissionFactorType = new EmissionFactorType();
        emissionFactorType.setEmissionFactorType(request.getEmissionFactorType());
        if (!isAdmin) {
            User currentUser = userRepository.findByUsername(currentUsername)
                    .orElseThrow(() -> new NotFoundException("Current user not found: " + currentUsername));
            emissionFactorType.setCreatedByUser(currentUser);
        }

        EmissionFactorType saved = emissionFactorTypeRepository.save(emissionFactorType);
        log.info("Emission factor type created: id={} emissionFactorType={} by={}", saved.getId(), saved.getEmissionFactorType(), isAdmin ? "admin" : currentUsername);
        return saved;
    }

    @Transactional
    public void deleteById(Long id, String currentUsername, boolean isAdmin) {
        EmissionFactorType emissionFactorType = emissionFactorTypeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Emission factor type not found: " + id));

        if (isAdmin) {
            emissionFactorTypeRepository.delete(emissionFactorType);
            log.info("Emission factor type deleted by admin: id={}", id);
            return;
        }

        if (emissionFactorType.getCreatedByUser() == null) {
            throw new AccessDeniedException("Only an administrator can delete this emission factor type.");
        }

        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new NotFoundException("Current user not found: " + currentUsername));
        if (!currentUser.getId().equals(emissionFactorType.getCreatedByUser().getId())) {
            throw new AccessDeniedException("You can only delete emission factor types that you created.");
        }

        emissionFactorTypeRepository.delete(emissionFactorType);
        log.info("Emission factor type deleted by creator: id={} user={}", id, currentUsername);
    }

    @Transactional(readOnly = true)
    public Page<EmissionFactorType> getAll(String currentUsername, boolean isAdmin, Pageable pageable) {
        if (isAdmin) {
            return emissionFactorTypeRepository.findAll(pageable);
        }
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new NotFoundException("Current user not found: " + currentUsername));
        return emissionFactorTypeRepository.findByCreatedByUserIsNullOrCreatedByUser_IdOrderById(currentUser.getId(), pageable);
    }

    @Transactional(readOnly = true)
    public EmissionFactorType getById(Long id, String currentUsername, boolean isAdmin) {
        EmissionFactorType emissionFactorType = emissionFactorTypeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Emission factor type not found: " + id));
        if (isAdmin) {
            return emissionFactorType;
        }
        if (emissionFactorType.getCreatedByUser() == null) {
            return emissionFactorType;
        }
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new NotFoundException("Current user not found: " + currentUsername));
        if (emissionFactorType.getCreatedByUser().getId().equals(currentUser.getId())) {
            return emissionFactorType;
        }
        throw new NotFoundException("Emission factor type not found: " + id);
    }

    @Transactional(readOnly = true)
    public EmissionFactorType getByEmissionFactorType(String typeName, String currentUsername, boolean isAdmin) {
        EmissionFactorType emissionFactorType = emissionFactorTypeRepository.findByEmissionFactorType(typeName)
                .orElseThrow(() -> new NotFoundException("Emission factor type not found: " + typeName));
        if (isAdmin) {
            return emissionFactorType;
        }
        if (emissionFactorType.getCreatedByUser() == null) {
            return emissionFactorType;
        }
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new NotFoundException("Current user not found: " + currentUsername));
        if (emissionFactorType.getCreatedByUser().getId().equals(currentUser.getId())) {
            return emissionFactorType;
        }
        throw new NotFoundException("Emission factor type not found: " + typeName);
    }
}
