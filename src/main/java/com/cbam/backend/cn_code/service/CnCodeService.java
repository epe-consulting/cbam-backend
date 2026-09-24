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

    @Transactional(readOnly = true)
    public List<CnCode> getActiveOrdered() {
        logStart("CnCodeService#getActiveOrdered");
        List<CnCode> list = cnCodeRepository.findByIsActiveTrueOrderBySortOrderAsc();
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
