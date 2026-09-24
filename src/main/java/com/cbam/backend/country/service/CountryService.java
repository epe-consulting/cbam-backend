package com.cbam.backend.country.service;

import com.cbam.backend.country.persistence.entity.Country;
import com.cbam.backend.country.repository.CountryRepository;
import com.cbam.backend.common.service.AbstractLoggingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CountryService extends AbstractLoggingService {

    @Autowired
    private CountryRepository countryRepository;

    @Transactional(readOnly = true)
    public List<Country> getActiveOrdered() {
        logStart("CountryService#getActiveOrdered");
        List<Country> list = countryRepository.findByIsActiveTrueOrderBySortOrderAsc();
        log.debug("Fetched active countries: count={}", list.size());
        logEnd("CountryService#getActiveOrdered");
        return list;
    }
}
