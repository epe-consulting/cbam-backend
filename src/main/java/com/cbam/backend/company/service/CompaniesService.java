package com.cbam.backend.company.service;

import com.cbam.backend.common.exceptions.ConflictException;
import com.cbam.backend.common.exceptions.NotFoundException;
import com.cbam.backend.common.service.AbstractLoggingService;
import com.cbam.backend.company.persistence.entity.Companies;
import com.cbam.backend.company.repository.CompaniesRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CompaniesService extends AbstractLoggingService {

    @Autowired
    private CompaniesRepository companiesRepository;

    @Transactional
    public Companies createCompany(String name, String country) {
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
        if (country != null && !country.isBlank()) {
            company.setCountry(country.trim());
        }

        Companies saved = companiesRepository.save(company);
        log.info("Company created: id={} name={} country={}", saved.getId(), saved.getName(), saved.getCountry());
        return saved;
    }

    @Transactional(readOnly = true)
    public Page<Companies> getAllCompanies(Pageable pageable) {
        return companiesRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Companies getById(Long id) {
        return companiesRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Company not found: " + id));
    }

    @Transactional
    public Companies updateCompany(Long id, String name, String country, String registrationNumber, String contactPerson) {
        Companies company = companiesRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Company not found: " + id));

        if (name != null && !name.isBlank()) {
            String normalizedName = name.trim();
            if (!normalizedName.equals(company.getName()) && companiesRepository.existsByName(normalizedName)) {
                throw new ConflictException("Company name already exists: " + normalizedName);
            }
            company.setName(normalizedName);
        }
        if (country != null) {
            company.setCountry(country.isBlank() ? null : country.trim());
        }
        if (registrationNumber != null) {
            company.setRegistrationNumber(registrationNumber.isBlank() ? null : registrationNumber.trim());
        }
        if (contactPerson != null) {
            company.setContactPerson(contactPerson.isBlank() ? null : contactPerson.trim());
        }

        Companies saved = companiesRepository.save(company);
        log.info("Company updated: id={} name={} country={}", saved.getId(), saved.getName(), saved.getCountry());
        return saved;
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
