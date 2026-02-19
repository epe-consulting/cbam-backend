package com.cbam.backend.installation.service;

import com.cbam.backend.common.exceptions.NotFoundException;
import com.cbam.backend.common.service.AbstractLoggingService;
import com.cbam.backend.company.persistence.entity.Companies;
import com.cbam.backend.company.repository.CompaniesRepository;
import com.cbam.backend.installation.persistence.entity.Installation;
import com.cbam.backend.installation.repository.InstallationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class InstallationService extends AbstractLoggingService {

    @Autowired
    private InstallationRepository installationRepository;

    @Autowired
    private CompaniesRepository companiesRepository;

    @Transactional(readOnly = true)
    public List<Installation> getByCompanyId(Long companyId) {
        return installationRepository.findByCompanyId(companyId);
    }

    @Transactional(readOnly = true)
    public Installation getById(Long id) {
        return installationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Installation not found: " + id));
    }

    @Transactional
    public Installation create(Long companyId, Map<String, String> body) {
        Companies company = companiesRepository.findById(companyId)
                .orElseThrow(() -> new NotFoundException("Company not found: " + companyId));

        Installation inst = new Installation();
        inst.setCompany(company);
        applyFields(inst, body);

        Installation saved = installationRepository.save(inst);
        log.info("Installation created: id={} companyId={} name={}", saved.getId(), companyId, saved.getInstallationName());
        return saved;
    }

    @Transactional
    public Installation update(Long id, Map<String, String> body) {
        Installation inst = installationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Installation not found: " + id));

        applyFields(inst, body);

        Installation saved = installationRepository.save(inst);
        log.info("Installation updated: id={} name={}", saved.getId(), saved.getInstallationName());
        return saved;
    }

    @Transactional
    public void delete(Long id) {
        if (!installationRepository.existsById(id)) {
            throw new NotFoundException("Installation not found: " + id);
        }
        installationRepository.deleteById(id);
        log.info("Installation deleted: id={}", id);
    }

    private void applyFields(Installation inst, Map<String, String> body) {
        if (body.containsKey("installationName")) {
            inst.setInstallationName(trimOrNull(body.get("installationName")));
        }
        if (body.containsKey("address")) {
            inst.setAddress(trimOrNull(body.get("address")));
        }
        if (body.containsKey("country")) {
            inst.setCountry(trimOrNull(body.get("country")));
        }
        if (body.containsKey("unLocode")) {
            inst.setUnLocode(trimOrNull(body.get("unLocode")));
        }
        if (body.containsKey("latitude")) {
            inst.setLatitude(parseBigDecimal(body.get("latitude")));
        }
        if (body.containsKey("longitude")) {
            inst.setLongitude(parseBigDecimal(body.get("longitude")));
        }
        if (body.containsKey("cbamRegistryInstallationId")) {
            inst.setCbamRegistryInstallationId(trimOrNull(body.get("cbamRegistryInstallationId")));
        }
    }

    private String trimOrNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    private BigDecimal parseBigDecimal(String s) {
        if (s == null || s.isBlank()) return null;
        try {
            return new BigDecimal(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
