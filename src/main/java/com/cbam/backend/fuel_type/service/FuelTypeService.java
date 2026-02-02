package com.cbam.backend.fuel_type.service;

import com.cbam.backend.common.exceptions.ConflictException;
import com.cbam.backend.common.exceptions.NotFoundException;
import com.cbam.backend.common.service.AbstractLoggingService;
import com.cbam.backend.fuel_type.persistence.entity.FuelType;
import com.cbam.backend.fuel_type.repository.FuelTypeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FuelTypeService extends AbstractLoggingService {

    @Autowired
    private FuelTypeRepository fuelTypeRepository;

    @Transactional
    public FuelType create(FuelType fuelType) {
        logStart("FuelTypeService#create");

        if (fuelType == null) {
            log.warn("Create fuel type rejected: null payload");
            throw new IllegalArgumentException("Fuel type is required");
        }
        if (fuelType.getCode() == null || fuelType.getCode().isBlank()) {
            log.warn("Create fuel type rejected: blank code");
            throw new IllegalArgumentException("Fuel type code is required");
        }
        if (fuelType.getLabel() == null || fuelType.getLabel().isBlank()) {
            log.warn("Create fuel type rejected: blank label code={}", fuelType.getCode());
            throw new IllegalArgumentException("Fuel type label is required");
        }

        String normalizedCode = fuelType.getCode().trim().toUpperCase();
        fuelType.setCode(normalizedCode);

        if (fuelType.getSortOrder() == null) {
            fuelType.setSortOrder(0);
        }
        if (fuelType.getIsActive() == null) {
            fuelType.setIsActive(true);
        }

        if (fuelTypeRepository.existsByCode(normalizedCode)) {
            log.info("Create fuel type rejected: code already exists code={}", normalizedCode);
            throw new ConflictException("Fuel type code already exists: " + normalizedCode);
        }

        FuelType saved = fuelTypeRepository.save(fuelType);
        log.info("Fuel type created: id={} code={} active={} sortOrder={}",
                saved.getId(), saved.getCode(), saved.getIsActive(), saved.getSortOrder());

        logEnd("FuelTypeService#create");
        return saved;
    }

    @Transactional(readOnly = true)
    public FuelType getById(Long id) {
        logStart("FuelTypeService#getById");
        log.debug("Fetching fuel type id={}", id);

        FuelType ft = fuelTypeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Fuel type not found: " + id));

        logEnd("FuelTypeService#getById");
        return ft;
    }

    @Transactional(readOnly = true)
    public FuelType getByCode(String code) {
        logStart("FuelTypeService#getByCode");

        if (code == null || code.isBlank()) {
            log.warn("Get fuel type rejected: blank code");
            throw new IllegalArgumentException("Fuel type code is required");
        }

        String normalizedCode = code.trim().toUpperCase();
        log.debug("Fetching fuel type code={}", normalizedCode);

        FuelType ft = fuelTypeRepository.findByCode(normalizedCode)
                .orElseThrow(() -> new NotFoundException("Fuel type not found: " + normalizedCode));

        logEnd("FuelTypeService#getByCode");
        return ft;
    }

    @Transactional(readOnly = true)
    public List<FuelType> getAllOrdered() {
        logStart("FuelTypeService#getAllOrdered");
        List<FuelType> list = fuelTypeRepository.findAllByOrderBySortOrderAsc();
        log.debug("Fetched fuel types: count={}", list.size());
        logEnd("FuelTypeService#getAllOrdered");
        return list;
    }

    @Transactional(readOnly = true)
    public List<FuelType> getActiveOrdered() {
        logStart("FuelTypeService#getActiveOrdered");
        List<FuelType> list = fuelTypeRepository.findByIsActiveTrueOrderBySortOrderAsc();
        log.debug("Fetched active fuel types: count={}", list.size());
        logEnd("FuelTypeService#getActiveOrdered");
        return list;
    }
}
