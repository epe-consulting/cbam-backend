package com.cbam.backend.company.service;

import com.cbam.backend.common.exceptions.ConflictException;
import com.cbam.backend.common.exceptions.NotFoundException;
import com.cbam.backend.common.service.AbstractLoggingService;
import com.cbam.backend.company.persistence.entity.Companies;
import com.cbam.backend.company.repository.CompaniesRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CompaniesService extends AbstractLoggingService {

    @Autowired
    private CompaniesRepository companiesRepository;

    @Transactional
    public Companies createCompany(String name) {
        if (name == null || name.isBlank()) {
            log.warn("Create company rejected: blank name");
            throw new IllegalArgumentException("Company name is required");
        }

        String normalizedName = name.trim();

        if (companiesRepository.existsByName(normalizedName)) {
            log.info("Create company rejected: name already exists name={}", normalizedName);
            throw new ConflictException("Company name already exists: " + normalizedName);
        }

        Companies company = new Companies();
        company.setName(normalizedName);

        Companies saved = companiesRepository.save(company);
        log.info("Company created: id={} name={}", saved.getId(), saved.getName());
        return saved;
    }

    @Transactional(readOnly = true)
    public List<Companies> getAllCompanies() {
        return companiesRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Companies getById(Long id) {
        return companiesRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Company not found: " + id));
    }

    @Transactional(readOnly = true)
    public Companies getByName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Company name is required");
        }

        String normalizedName = name.trim();

        return companiesRepository.findByName(normalizedName)
                .orElseThrow(() -> new NotFoundException("Company not found: " + normalizedName));
    }
}
