package com.cbam.backend.cn_code.service;

import com.cbam.backend.cn_code.persistence.entity.CnCode;
import com.cbam.backend.cn_code.repository.CnCodeRepository;
import com.cbam.backend.common.exceptions.NotFoundException;
import com.cbam.backend.common.service.AbstractLoggingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CnCodeService extends AbstractLoggingService {

    @Autowired
    private CnCodeRepository cnCodeRepository;

    /** Sector used when the caller does not ask for one (keeps the pre-steel aluminium list). */
    public static final String DEFAULT_SECTOR = "ALUMINIUM";

    @Transactional(readOnly = true)
    public List<CnCode> getActiveOrdered() {
        return getActiveOrdered(DEFAULT_SECTOR);
    }

    /**
     * Active CN codes of one CBAM sector (ALUMINIUM, IRON_AND_STEEL), ordered by sort_order.
     */
    @Transactional(readOnly = true)
    public List<CnCode> getActiveOrdered(String sector) {
        logStart("CnCodeService#getActiveOrdered");
        String effectiveSector = sector == null || sector.isBlank() ? DEFAULT_SECTOR : sector.trim().toUpperCase();
        List<CnCode> list = cnCodeRepository.findBySectorAndIsActiveTrueOrderBySortOrderAsc(effectiveSector);
        log.debug("Fetched active CN codes: count={}", list.size());
        logEnd("CnCodeService#getActiveOrdered");
        return list;
    }

    @Transactional(readOnly = true)
    public CnCode getById(Long id) {
        logStart("CnCodeService#getById");
        CnCode cnCode = cnCodeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("CN code not found: " + id));
        logEnd("CnCodeService#getById");
        return cnCode;
    }
}
