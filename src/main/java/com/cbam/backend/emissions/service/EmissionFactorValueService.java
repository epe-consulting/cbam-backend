package com.cbam.backend.emissions.service;

import com.cbam.backend.common.exceptions.NotFoundException;
import com.cbam.backend.common.service.AbstractLoggingService;
import com.cbam.backend.emissions.persistence.entity.EmissionFactorValue;
import com.cbam.backend.emissions.repository.EmissionFactorValueRepository;
import com.cbam.backend.users.persistence.entity.User;
import com.cbam.backend.users.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import web.dto.request.CreateEmissionFactorValueRequest;

import java.util.HashSet;
import java.util.List;

@Service
public class EmissionFactorValueService extends AbstractLoggingService {

    @Autowired
    private EmissionFactorValueRepository emissionFactorValueRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public EmissionFactorValue create(CreateEmissionFactorValueRequest request, String currentUsername, boolean isAdmin) {
        EmissionFactorValue emissionFactorValue = new EmissionFactorValue();
        emissionFactorValue.setValue(request.getValue());
        emissionFactorValue.setCo2(request.getCo2());
        emissionFactorValue.setCh4(request.getCh4());
        emissionFactorValue.setN2o(request.getN2o());
        emissionFactorValue.setHfcs(request.getHfcs());
        emissionFactorValue.setPfcs(request.getPfcs());
        emissionFactorValue.setSf6(request.getSf6());
        emissionFactorValue.setNf3(request.getNf3());
        emissionFactorValue.setDescription(request.getDescription());
        emissionFactorValue.setYear(request.getYear());
        emissionFactorValue.setLocation(request.getLocation());
        emissionFactorValue.setSourceName(request.getSourceName());
        emissionFactorValue.setSourceUrl(request.getSourceUrl());
        emissionFactorValue.setSourceAuthor(request.getSourceAuthor());
        if (!isAdmin) {
            User currentUser = userRepository.findByUsername(currentUsername)
                    .orElseThrow(() -> new NotFoundException("Current user not found: " + currentUsername));
            emissionFactorValue.setCreatedByUser(currentUser);
        }

        if (request.getTags() != null && !request.getTags().isEmpty()) {
            emissionFactorValue.setTags(new HashSet<>(request.getTags()));
        }

        EmissionFactorValue saved = emissionFactorValueRepository.save(emissionFactorValue);
        log.info("Emission factor value created: id={} value={} by={}", saved.getId(), saved.getValue(), isAdmin ? "admin" : currentUsername);
        return saved;
    }

    @Transactional
    public void deleteById(Long id, String currentUsername, boolean isAdmin) {
        EmissionFactorValue emissionFactorValue = emissionFactorValueRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Emission factor value not found: " + id));

        if (isAdmin) {
            emissionFactorValueRepository.delete(emissionFactorValue);
            log.info("Emission factor value deleted by admin: id={}", id);
            return;
        }

        if (emissionFactorValue.getCreatedByUser() == null) {
            throw new AccessDeniedException("Only an administrator can delete this emission factor value.");
        }

        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new NotFoundException("Current user not found: " + currentUsername));
        if (!currentUser.getId().equals(emissionFactorValue.getCreatedByUser().getId())) {
            throw new AccessDeniedException("You can only delete emission factor values that you created.");
        }

        emissionFactorValueRepository.delete(emissionFactorValue);
        log.info("Emission factor value deleted by creator: id={} user={}", id, currentUsername);
    }

    @Transactional(readOnly = true)
    public Page<EmissionFactorValue> getAll(String currentUsername, boolean isAdmin, Pageable pageable) {
        if (isAdmin) {
            return emissionFactorValueRepository.findAll(pageable);
        }
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new NotFoundException("Current user not found: " + currentUsername));
        return emissionFactorValueRepository.findByCreatedByUserIsNullOrCreatedByUser_IdOrderById(currentUser.getId(), pageable);
    }

    @Transactional(readOnly = true)
    public EmissionFactorValue getById(Long id, String currentUsername, boolean isAdmin) {
        EmissionFactorValue emissionFactorValue = emissionFactorValueRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Emission factor value not found: " + id));
        if (isAdmin) {
            return emissionFactorValue;
        }
        if (emissionFactorValue.getCreatedByUser() == null) {
            return emissionFactorValue;
        }
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new NotFoundException("Current user not found: " + currentUsername));
        if (emissionFactorValue.getCreatedByUser().getId().equals(currentUser.getId())) {
            return emissionFactorValue;
        }
        throw new NotFoundException("Emission factor value not found: " + id);
    }

    @Transactional(readOnly = true)
    public List<EmissionFactorValue> getByYear(Integer year, String currentUsername, boolean isAdmin) {
        if (isAdmin) {
            return emissionFactorValueRepository.findByYear(year);
        }
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new NotFoundException("Current user not found: " + currentUsername));
        return emissionFactorValueRepository.findByYearAndCreatedByUserIsNullOrCreatedByUser_Id(year, currentUser.getId());
    }

    @Transactional(readOnly = true)
    public List<EmissionFactorValue> getBySourceName(String sourceName, String currentUsername, boolean isAdmin) {
        if (isAdmin) {
            return emissionFactorValueRepository.findBySourceName(sourceName);
        }
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new NotFoundException("Current user not found: " + currentUsername));
        return emissionFactorValueRepository.findBySourceNameAndCreatedByUserIsNullOrCreatedByUser_Id(sourceName, currentUser.getId());
    }

    @Transactional(readOnly = true)
    public List<EmissionFactorValue> getByLocation(String location, String currentUsername, boolean isAdmin) {
        if (isAdmin) {
            return emissionFactorValueRepository.findByLocation(location);
        }
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new NotFoundException("Current user not found: " + currentUsername));
        return emissionFactorValueRepository.findByLocationAndCreatedByUserIsNullOrCreatedByUser_Id(location, currentUser.getId());
    }
}
