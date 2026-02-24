package com.cbam.backend.calculation.service;

import com.cbam.backend.calculation.persistence.entity.Calculation;
import com.cbam.backend.calculation.repository.CalculationRepository;
import com.cbam.backend.common.exceptions.NotFoundException;
import com.cbam.backend.common.exceptions.UnauthorizedException;
import com.cbam.backend.common.service.AbstractLoggingService;
import com.cbam.backend.users.persistence.entity.User;
import com.cbam.backend.users.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CalculationService extends AbstractLoggingService {

    @Autowired
    private CalculationRepository calculationRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private ApplicationContext applicationContext;

    @Transactional
    public Calculation create(Calculation calculation) {
        logStart("CalculationService#create");

        if (calculation == null) {
            log.warn("Create calculation rejected: null payload");
            throw new IllegalArgumentException("Calculation is required");
        }
        if (calculation.getCompany() == null || calculation.getCompany().getId() == null) {
            log.warn("Create calculation rejected: missing company");
            throw new IllegalArgumentException("Company is required");
        }
        if (calculation.getCreatedByUser() == null || calculation.getCreatedByUser().getId() == null) {
            log.warn("Create calculation rejected: missing createdByUser");
            throw new IllegalArgumentException("CreatedByUser is required");
        }

        Calculation saved = calculationRepository.save(calculation);

        log.info("Calculation created: id={} companyId={} createdByUserId={} status={} step={}",
                saved.getId(),
                saved.getCompany().getId(),
                saved.getCreatedByUser().getId(),
                saved.getStatus(),
                saved.getCurrentStep());

        logEnd("CalculationService#create");
        return saved;
    }

    @Transactional(readOnly = true)
    public Page<Calculation> getAll(Pageable pageable) {
        logStart("CalculationService#getAll");
        Page<Calculation> page = calculationRepository.findAll(pageable);
        log.debug("Fetched calculations: count={}", page.getNumberOfElements());
        logEnd("CalculationService#getAll");
        return page;
    }

    @Transactional(readOnly = true)
    public Calculation getById(Long id) {
        logStart("CalculationService#getById");
        log.debug("Fetching calculation id={}", id);

        Calculation calculation = calculationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Calculation not found: " + id));

        logEnd("CalculationService#getById");
        return calculation;
    }

    /**
     * Returns a calculation by id only if it belongs to the current user's company (or current user is admin).
     * This allows users in the same company to view and open each other's calculations.
     */
    @Transactional(readOnly = true)
    public Calculation getByIdForCurrentUser(Long id) {
        logStart("CalculationService#getByIdForCurrentUser");
        Calculation calculation = calculationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Calculation not found: " + id));
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) {
            throw new UnauthorizedException("Not authenticated");
        }
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        if (!isAdmin) {
            User currentUser = (User) userService.getUserByUsername(auth.getName());
            Long calculationCompanyId = calculation.getCompany() != null ? calculation.getCompany().getId() : null;
            if (currentUser == null || currentUser.getCompanyId() == null || !currentUser.getCompanyId().equals(calculationCompanyId)) {
                log.warn("getByIdForCurrentUser: user {} attempted to access calculation id={} (companyId={})", auth.getName(), id, calculationCompanyId);
                throw new AccessDeniedException("Access denied: you can only access calculations for your company");
            }
        }
        logEnd("CalculationService#getByIdForCurrentUser");
        return calculation;
    }

    @Transactional(readOnly = true)
    public List<Calculation> getByCompanyId(Long companyId) {
        logStart("CalculationService#getByCompanyId");
        log.debug("Fetching calculations by companyId={}", companyId);

        List<Calculation> list = calculationRepository.findByCompany_Id(companyId);
        log.debug("Fetched calculations by companyId={}: count={}", companyId, list.size());

        logEnd("CalculationService#getByCompanyId");
        return list;
    }

    /**
     * Returns calculations for the given company only if the current user belongs to that company
     * or is an admin. Otherwise throws AccessDeniedException.
     */
    @Transactional(readOnly = true)
    public List<Calculation> getByCompanyIdForCurrentUser(Long companyId) {
        logStart("CalculationService#getByCompanyIdForCurrentUser");
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) {
            log.warn("getByCompanyIdForCurrentUser: not authenticated");
            throw new UnauthorizedException("Not authenticated");
        }
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        if (!isAdmin) {
            User currentUser = (User) userService.getUserByUsername(auth.getName());
            if (currentUser == null || currentUser.getCompanyId() == null || !companyId.equals(currentUser.getCompanyId())) {
                log.warn("getByCompanyIdForCurrentUser: user {} attempted to access calculations for companyId={}", auth.getName(), companyId);
                throw new AccessDeniedException("Access denied: you can only view calculations for your own company");
            }
        }
        List<Calculation> list = calculationRepository.findByCompany_Id(companyId);
        log.debug("Fetched calculations by companyId={}: count={}", companyId, list.size());
        logEnd("CalculationService#getByCompanyIdForCurrentUser");
        return list;
    }

    @Transactional(readOnly = true)
    public List<Calculation> getByCreatedByUserId(Long userId) {
        logStart("CalculationService#getByCreatedByUserId");
        log.debug("Fetching calculations by createdByUserId={}", userId);

        List<Calculation> list = calculationRepository.findByCreatedByUser_Id(userId);
        log.debug("Fetched calculations by createdByUserId={}: count={}", userId, list.size());

        logEnd("CalculationService#getByCreatedByUserId");
        return list;
    }

    /**
     * Returns calculations created by the given user, only if the current authenticated user
     * is that user or an admin. Otherwise throws AccessDeniedException or UnauthorizedException.
     */
    @Transactional(readOnly = true)
    public List<Calculation> getByCreatedByUserIdForCurrentUser(Long userId) {
        logStart("CalculationService#getByCreatedByUserIdForCurrentUser");
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) {
            log.warn("getByCreatedByUserIdForCurrentUser: not authenticated");
            throw new UnauthorizedException("Not authenticated");
        }
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        if (!isAdmin) {
            User currentUser = (User) userService.getUserByUsername(auth.getName());
            if (currentUser == null || !userId.equals(currentUser.getId())) {
                log.warn("getByCreatedByUserIdForCurrentUser: user {} attempted to access calculations for userId={}", auth.getName(), userId);
                throw new AccessDeniedException("You can only view your own calculations");
            }
        }
        List<Calculation> list = getByCreatedByUserId(userId);
        logEnd("CalculationService#getByCreatedByUserIdForCurrentUser");
        return list;
    }

    @Transactional(readOnly = true)
    public List<Calculation> getByStatus(Calculation.CalculationStatus status) {
        logStart("CalculationService#getByStatus");
        log.debug("Fetching calculations by status={}", status);

        List<Calculation> list = calculationRepository.findByStatus(status);
        log.debug("Fetched calculations by status={}: count={}", status, list.size());

        logEnd("CalculationService#getByStatus");
        return list;
    }

    @Transactional(readOnly = true)
    public List<Calculation> getByCompanyIdAndStatus(Long companyId, Calculation.CalculationStatus status) {
        logStart("CalculationService#getByCompanyIdAndStatus");
        log.debug("Fetching calculations by companyId={} status={}", companyId, status);

        List<Calculation> list = calculationRepository.findByCompany_IdAndStatus(companyId, status);
        log.debug("Fetched calculations by companyId={} status={}: count={}", companyId, status, list.size());

        logEnd("CalculationService#getByCompanyIdAndStatus");
        return list;
    }

    /**
     * Deletes a calculation by id, only if it belongs to the current user's company (or user is admin).
     * All related data (answers, results, products, step runs) is cascade-deleted by the database.
     */
    @Transactional
    public void deleteByIdForCurrentUser(Long id) {
        logStart("CalculationService#deleteByIdForCurrentUser");
        Calculation calculation = calculationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Calculation not found: " + id));
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) {
            throw new UnauthorizedException("Not authenticated");
        }
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        if (!isAdmin) {
            User currentUser = (User) userService.getUserByUsername(auth.getName());
            Long calculationCompanyId = calculation.getCompany() != null ? calculation.getCompany().getId() : null;
            if (currentUser == null || currentUser.getCompanyId() == null || !currentUser.getCompanyId().equals(calculationCompanyId)) {
                log.warn("deleteByIdForCurrentUser: user {} attempted to delete calculation id={} (companyId={})", auth.getName(), id, calculationCompanyId);
                throw new AccessDeniedException("Access denied: you can only delete calculations for your company");
            }
        }
        calculationRepository.deleteById(id);
        log.info("Calculation deleted: id={}", id);
        logEnd("CalculationService#deleteByIdForCurrentUser");
    }

    /**
     * Updates wizard state: currentStep, currentPassCode, and/or status.
     * Used after Next/Back or when marking calculation complete.
     * When status transitions to COMPLETED, triggers emission computation via CalculationResultService.
     */
    @Transactional
    public Calculation updateWizardState(Long id, String currentStep, String currentPassCode, Calculation.CalculationStatus status) {
        logStart("CalculationService#updateWizardState");
        Calculation calculation = getByIdForCurrentUser(id);
        if (currentStep != null && !currentStep.isBlank()) {
            calculation.setCurrentStep(currentStep.trim());
            if ("COMPLETE".equals(currentStep.trim()) && status == null) {
                status = Calculation.CalculationStatus.COMPLETED;
            }
        }
        if (currentPassCode != null) {
            calculation.setCurrentPassCode(currentPassCode.isBlank() ? null : currentPassCode.trim());
        }
        if (status != null) {
            calculation.setStatus(status);
        }
        Calculation saved = calculationRepository.save(calculation);
        log.info("Calculation wizard state updated: id={} currentStep={} currentPassCode={} status={}", saved.getId(), saved.getCurrentStep(), saved.getCurrentPassCode(), saved.getStatus());

        if (status == Calculation.CalculationStatus.COMPLETED) {
            try {
                var resultService = applicationContext.getBean(
                        com.cbam.backend.calculation_result.service.CalculationResultService.class);
                resultService.computeAndStore(saved.getId());
                log.info("Emission computation completed for calculationId={}", saved.getId());
            } catch (Exception e) {
                log.error("Emission computation FAILED for calculationId={}: {}", saved.getId(), e.getMessage(), e);
            }
        }

        logEnd("CalculationService#updateWizardState");
        return saved;
    }
}
