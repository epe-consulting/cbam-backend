package com.cbam.backend.emissions.service;

import com.cbam.backend.common.exceptions.NotFoundException;
import com.cbam.backend.common.service.AbstractLoggingService;
import org.springframework.security.access.AccessDeniedException;
import com.cbam.backend.emissions.persistence.entity.Denominator;
import com.cbam.backend.emissions.persistence.entity.EmissionFactor;
import com.cbam.backend.emissions.persistence.entity.EmissionFactorType;
import com.cbam.backend.emissions.persistence.entity.EmissionFactorValue;
import com.cbam.backend.emissions.persistence.entity.Nominator;
import com.cbam.backend.emissions.repository.DenominatorRepository;
import com.cbam.backend.emissions.repository.EmissionFactorRepository;
import com.cbam.backend.emissions.repository.EmissionFactorTypeRepository;
import com.cbam.backend.emissions.repository.EmissionFactorValueRepository;
import com.cbam.backend.emissions.repository.NominatorRepository;
import com.cbam.backend.users.persistence.entity.User;
import com.cbam.backend.users.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import web.dto.request.CreateEmissionFactorRequest;

import java.util.List;
import java.util.Optional;

@Service
public class EmissionFactorService extends AbstractLoggingService {

    @Autowired
    private EmissionFactorRepository emissionFactorRepository;

    @Autowired
    private EmissionFactorTypeRepository emissionFactorTypeRepository;

    @Autowired
    private NominatorRepository nominatorRepository;

    @Autowired
    private DenominatorRepository denominatorRepository;

    @Autowired
    private EmissionFactorValueRepository emissionFactorValueRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public EmissionFactor create(CreateEmissionFactorRequest request, String currentUsername, boolean isAdmin) {
        EmissionFactor emissionFactor = new EmissionFactor();
        emissionFactor.setSector(request.getSector());
        emissionFactor.setSubsector(request.getSubsector());
        emissionFactor.setSubsubsector(request.getSubsubsector());
        emissionFactor.setEmissionFactorName(request.getEmissionFactorName());

        if (request.getEmissionFactorTypeId() != null) {
            EmissionFactorType type = emissionFactorTypeRepository.findById(request.getEmissionFactorTypeId())
                    .orElseThrow(() -> new NotFoundException("Emission factor type not found: " + request.getEmissionFactorTypeId()));
            emissionFactor.setEmissionFactorType(type);
        }
        if (request.getNominatorId() != null) {
            Nominator nominator = nominatorRepository.findById(request.getNominatorId())
                    .orElseThrow(() -> new NotFoundException("Nominator not found: " + request.getNominatorId()));
            emissionFactor.setNominator(nominator);
        }
        if (request.getDenominatorId() != null) {
            Denominator denominator = denominatorRepository.findById(request.getDenominatorId())
                    .orElseThrow(() -> new NotFoundException("Denominator not found: " + request.getDenominatorId()));
            emissionFactor.setDenominator(denominator);
        }
        if (request.getEmissionFactorValueId() != null) {
            EmissionFactorValue value = emissionFactorValueRepository.findById(request.getEmissionFactorValueId())
                    .orElseThrow(() -> new NotFoundException("Emission factor value not found: " + request.getEmissionFactorValueId()));
            emissionFactor.setEmissionFactorValue(value);
        }
        if (!isAdmin) {
            User currentUser = userRepository.findByUsername(currentUsername)
                    .orElseThrow(() -> new NotFoundException("Current user not found: " + currentUsername));
            emissionFactor.setCreatedByUser(currentUser);
        }
        // isAdmin -> createdByUser stays null (all users can see; only admin can delete)

        EmissionFactor saved = emissionFactorRepository.save(emissionFactor);
        log.info("Emission factor created: id={} name={} by={}", saved.getId(), saved.getEmissionFactorName(), isAdmin ? "admin" : currentUsername);
        return saved;
    }

    @Transactional
    public void deleteById(Long id, String currentUsername, boolean isAdmin) {
        EmissionFactor emissionFactor = emissionFactorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Emission factor not found: " + id));

        if (isAdmin) {
            emissionFactorRepository.delete(emissionFactor);
            log.info("Emission factor deleted by admin: id={}", id);
            return;
        }

        if (emissionFactor.getCreatedByUser() == null) {
            log.warn("User {} attempted to delete emission factor id={} which has no creator (admin only)", currentUsername, id);
            throw new AccessDeniedException("Only an administrator can delete this emission factor.");
        }

        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new NotFoundException("Current user not found: " + currentUsername));

        if (!currentUser.getId().equals(emissionFactor.getCreatedByUser().getId())) {
            log.warn("User {} attempted to delete emission factor id={} created by another user", currentUsername, id);
            throw new AccessDeniedException("You can only delete emission factors that you created.");
        }

        emissionFactorRepository.delete(emissionFactor);
        log.info("Emission factor deleted by creator: id={} user={}", id, currentUsername);
    }

    @Transactional(readOnly = true)
    public Page<EmissionFactor> getAll(String currentUsername, boolean isAdmin, Pageable pageable) {
        if (isAdmin) {
            return emissionFactorRepository.findAll(pageable);
        }
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new NotFoundException("Current user not found: " + currentUsername));
        return emissionFactorRepository.findAllVisibleToUser(currentUser.getId(), pageable);
    }

    @Transactional(readOnly = true)
    public EmissionFactor getById(Long id, String currentUsername, boolean isAdmin) {
        EmissionFactor emissionFactor = emissionFactorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Emission factor not found: " + id));
        if (isAdmin) {
            return emissionFactor;
        }
        if (emissionFactor.getCreatedByUser() == null) {
            return emissionFactor;
        }
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new NotFoundException("Current user not found: " + currentUsername));
        if (emissionFactor.getCreatedByUser().getId().equals(currentUser.getId())) {
            return emissionFactor;
        }
        throw new NotFoundException("Emission factor not found: " + id);
    }

    @Transactional(readOnly = true)
    public List<EmissionFactor> getBySector(String sector, String currentUsername, boolean isAdmin) {
        if (isAdmin) {
            return emissionFactorRepository.findBySector(sector);
        }
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new NotFoundException("Current user not found: " + currentUsername));
        return emissionFactorRepository.findBySectorAndCreatedByUserIsNullOrCreatedByUser_Id(sector, currentUser.getId());
    }

    @Transactional(readOnly = true)
    public List<EmissionFactor> getBySectorAndSubsector(String sector, String subsector, String currentUsername, boolean isAdmin) {
        if (isAdmin) {
            return emissionFactorRepository.findBySectorAndSubsector(sector, subsector);
        }
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new NotFoundException("Current user not found: " + currentUsername));
        return emissionFactorRepository.findBySectorAndSubsectorAndCreatedByUserIsNullOrCreatedByUser_Id(sector, subsector, currentUser.getId());
    }

    @Transactional(readOnly = true)
    public List<EmissionFactor> getBySectorAndSubsectorAndSubsubsector(String sector, String subsector, String subsubsector, String currentUsername, boolean isAdmin) {
        if (isAdmin) {
            return emissionFactorRepository.findBySectorAndSubsectorAndSubsubsector(sector, subsector, subsubsector);
        }
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new NotFoundException("Current user not found: " + currentUsername));
        return emissionFactorRepository.findBySectorAndSubsectorAndSubsubsectorAndCreatedByUserIsNullOrCreatedByUser_Id(sector, subsector, subsubsector, currentUser.getId());
    }

    @Transactional(readOnly = true)
    public List<EmissionFactor> getByEmissionFactorName(String emissionFactorName, String currentUsername, boolean isAdmin) {
        if (isAdmin) {
            return emissionFactorRepository.findByEmissionFactorName(emissionFactorName);
        }
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new NotFoundException("Current user not found: " + currentUsername));
        return emissionFactorRepository.findByEmissionFactorNameAndCreatedByUserIsNullOrCreatedByUser_Id(emissionFactorName, currentUser.getId());
    }

    // --- Lookup for fuel-step dropdowns (distinct values from emission_factors, e.g. Defra data) ---

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "lookupSectors")
    public List<String> getLookupSectors() {
        return emissionFactorRepository.findDistinctSectors();
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "lookupSubsectors", key = "T(String).valueOf(#sector)")
    public List<String> getLookupSubsectors(String sector) {
        return emissionFactorRepository.findDistinctSubsectorsBySector(sector);
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "lookupSubsubsectors", key = "T(String).valueOf(#sector) + '|' + T(String).valueOf(#subsector)")
    public List<String> getLookupSubsubsectors(String sector, String subsector) {
        return emissionFactorRepository.findDistinctSubsubsectorsBySectorAndSubsector(sector, subsector);
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "lookupEmissionFactorNames", key = "T(String).valueOf(#sector) + '|' + T(String).valueOf(#subsector) + '|' + T(String).valueOf(#subsubsector)")
    public List<String> getLookupEmissionFactorNames(String sector, String subsector, String subsubsector) {
        return emissionFactorRepository.findDistinctEmissionFactorNamesBySectorAndSubsectorAndSubsubsector(sector, subsector, subsubsector);
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "lookupDenominators", key = "T(String).valueOf(#sector) + '|' + T(String).valueOf(#subsector) + '|' + T(String).valueOf(#subsubsector) + '|' + T(String).valueOf(#emissionFactorName)")
    public List<String> getLookupDenominators(String sector, String subsector, String subsubsector, String emissionFactorName) {
        return emissionFactorRepository.findDistinctDenominatorsBySectorAndSubsectorAndSubsubsectorAndEmissionFactorName(
                sector, subsector, subsubsector, emissionFactorName);
    }

    /**
     * Resolves a single emission factor by full selection (sector, subsector, subsubsector, name, denominator)
     * and returns its id for storing on calculation_answer.
     */
    @Transactional(readOnly = true)
    public Optional<Long> findEmissionFactorIdBySelection(String sector, String subsector, String subsubsector,
                                                          String emissionFactorName, String denominator) {
        Optional<EmissionFactor> ef = emissionFactorRepository
                .findFirstBySectorAndSubsectorAndSubsubsectorAndEmissionFactorNameAndDenominator_Denominator(
                        sector, subsector, subsubsector, emissionFactorName, denominator);
        return ef.map(EmissionFactor::getId);
    }

    /**
     * Resolves emission factor by selection and returns id and numeric value (for formula: value × Količina).
     */
    @Transactional(readOnly = true)
    public Optional<EmissionFactorLookupResult> findEmissionFactorLookupBySelection(String sector, String subsector,
            String subsubsector, String emissionFactorName, String denominator) {
        Optional<EmissionFactor> ef = emissionFactorRepository
                .findFirstBySectorAndSubsectorAndSubsubsectorAndEmissionFactorNameAndDenominator_Denominator(
                        sector, subsector, subsubsector, emissionFactorName, denominator);
        return ef.map(e -> {
            java.math.BigDecimal val = e.getEmissionFactorValue() != null ? e.getEmissionFactorValue().getValue() : null;
            return new EmissionFactorLookupResult(e.getId(), val != null ? val.doubleValue() : null);
        });
    }

    /** DTO for lookup response: id + value for formula display. */
    public static class EmissionFactorLookupResult {
        private final Long emissionFactorId;
        private final Double value;

        public EmissionFactorLookupResult(Long emissionFactorId, Double value) {
            this.emissionFactorId = emissionFactorId;
            this.value = value;
        }

        public Long getEmissionFactorId() { return emissionFactorId; }
        public Double getValue() { return value; }
    }
}
